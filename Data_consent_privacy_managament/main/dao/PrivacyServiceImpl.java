package dao;
import entity.*;
import exception.*;
import util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class PrivacyServiceImpl implements PrivacyService {
    private void text(String v,String field) throws InvalidRequestException {
        if(v==null || v.isBlank()) throw new InvalidRequestException(field+" cannot be empty.");
    }
    private void exists(Connection c,String table,String col,int id) throws SQLException,RecordNotFoundException {
        try(PreparedStatement p=c.prepareStatement("SELECT 1 FROM "+table+" WHERE "+col+"=?")) {
            p.setInt(1,id); try(ResultSet r=p.executeQuery()){if(!r.next()) throw new RecordNotFoundException(table+" ID "+id+" not found.");}
        }
    }
    private int insert(String sql,String a,String b) throws SQLException,PrivacySystemException {
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1,a); p.setString(2,b); p.executeUpdate();
            try(ResultSet r=p.getGeneratedKeys()){r.next();return r.getInt(1);}
        } catch(SQLIntegrityConstraintViolationException e){throw new DuplicateRecordException("This value already exists.");}
    }
    public int registerPrincipal(DataPrincipal p) throws SQLException,PrivacySystemException {
        text(p.getFullName(),"Name"); text(p.getEmail(),"Email");
        try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement("INSERT INTO data_principal(full_name,email,phone) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
            s.setString(1,p.getFullName());s.setString(2,p.getEmail());s.setString(3,p.getPhone());s.executeUpdate();
            try(ResultSet r=s.getGeneratedKeys()){r.next();return r.getInt(1);}
        }catch(SQLIntegrityConstraintViolationException e){throw new DuplicateRecordException("Email already registered.");}
    }
    public int registerPurpose(ProcessingPurpose p)throws SQLException,PrivacySystemException{
        text(p.getPurposeName(),"Purpose"); return insert("INSERT INTO processing_purpose(purpose_name,description) VALUES(?,?)",p.getPurposeName(),p.getDescription());
    }
    public int registerCategory(DataCategory c)throws SQLException,PrivacySystemException{
        text(c.getCategoryName(),"Category"); return insert("INSERT INTO data_category(category_name,description) VALUES(?,?)",c.getCategoryName(),c.getDescription());
    }
    public void linkPurposeCategory(int pid,int cid)throws SQLException,PrivacySystemException{
        try(Connection c=DBConnection.getConnection()){exists(c,"processing_purpose","purpose_id",pid);exists(c,"data_category","category_id",cid);
            try(PreparedStatement p=c.prepareStatement("INSERT INTO purpose_data_category VALUES(?,?)")){p.setInt(1,pid);p.setInt(2,cid);p.executeUpdate();}
        }catch(SQLIntegrityConstraintViolationException e){throw new DuplicateRecordException("Link already exists.");}
    }
    public int captureConsent(int pid,int purpose,LocalDate expiry)throws SQLException,PrivacySystemException{
        if(expiry!=null && expiry.isBefore(LocalDate.now()))throw new InvalidRequestException("Expiry cannot be in the past.");
        try(Connection c=DBConnection.getConnection()){
            exists(c,"data_principal","principal_id",pid);exists(c,"processing_purpose","purpose_id",purpose);
            String sql="INSERT INTO consent_record(principal_id,purpose_id,consent_status,consent_date,expiry_date) VALUES(?,?,'ACTIVE',NOW(),?) ON DUPLICATE KEY UPDATE consent_status='ACTIVE',consent_date=NOW(),expiry_date=VALUES(expiry_date)";
            try(PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
                p.setInt(1,pid);p.setInt(2,purpose);
                if(expiry==null)p.setNull(3,Types.TIMESTAMP);else p.setTimestamp(3,Timestamp.valueOf(expiry.atStartOfDay()));
                p.executeUpdate();
            }
            try(PreparedStatement p=c.prepareStatement("SELECT consent_id FROM consent_record WHERE principal_id=? AND purpose_id=?")){
                p.setInt(1,pid);p.setInt(2,purpose);try(ResultSet r=p.executeQuery()){r.next();return r.getInt(1);}
            }
        }
    }
    public void withdrawConsent(int pid,int purpose)throws SQLException,PrivacySystemException{
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE consent_record SET consent_status='WITHDRAWN' WHERE principal_id=? AND purpose_id=?")){
            p.setInt(1,pid);p.setInt(2,purpose);if(p.executeUpdate()==0)throw new RecordNotFoundException("Consent not found.");
        }
    }
    public boolean checkPermission(int pid,int purpose)throws SQLException,PrivacySystemException{
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT 1 FROM consent_record WHERE principal_id=? AND purpose_id=? AND consent_status='ACTIVE' AND (expiry_date IS NULL OR expiry_date>=NOW())")){
            p.setInt(1,pid);p.setInt(2,purpose);try(ResultSet r=p.executeQuery()){if(!r.next())throw new ConsentNotActiveException("Processing denied: consent is withdrawn or expired.");return true;}
        }
    }
    public int submitRequest(int pid,String type)throws SQLException,PrivacySystemException{
        String t=type==null?"":type.toUpperCase();
        if(!List.of("ACCESS","ERASURE").contains(t))throw new InvalidRequestException("Type must be ACCESS or ERASURE.");
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                exists(c,"data_principal","principal_id",pid);
                String status="RECEIVED",reason=null;
                if(t.equals("ERASURE")){
                    String q="SELECT 1 FROM consent_record c JOIN purpose_data_category x ON x.purpose_id=c.purpose_id JOIN retention_policy r ON r.category_id=x.category_id WHERE c.principal_id=? AND r.legal_hold=TRUE LIMIT 1";
                    try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,pid);try(ResultSet r=p.executeQuery()){if(r.next()){status="REJECTED";reason="Erasure refused because a linked data category is under legal retention.";}}}
                }
                String q="INSERT INTO rights_request(principal_id,request_type,request_status,request_date,due_date,rejection_reason) VALUES(?,?,?,CURRENT_DATE,DATE_ADD(CURRENT_DATE,INTERVAL 30 DAY),?)";
                int id;try(PreparedStatement p=c.prepareStatement(q,Statement.RETURN_GENERATED_KEYS)){p.setInt(1,pid);p.setString(2,t);p.setString(3,status);p.setString(4,reason);p.executeUpdate();try(ResultSet r=p.getGeneratedKeys()){r.next();id=r.getInt(1);}}
                c.commit();return id;
            }catch(Exception e){c.rollback();if(e instanceof SQLException x)throw x;if(e instanceof PrivacySystemException x)throw x;throw new SQLException(e);}
            finally{c.setAutoCommit(true);}
        }
    }
    public void updateRequest(int id,String status)throws SQLException,PrivacySystemException{
        String s=status==null?"":status.toUpperCase();
        if(!List.of("RECEIVED","IN_PROGRESS","COMPLETED","REJECTED","ESCALATED").contains(s))throw new InvalidRequestException("Invalid request status.");
        String q="UPDATE rights_request SET request_status=CASE WHEN CURRENT_DATE>due_date AND ?<>'REJECTED' THEN 'ESCALATED' ELSE ? END, completed_date=CASE WHEN ?='COMPLETED' AND CURRENT_DATE<=due_date THEN CURRENT_DATE ELSE completed_date END WHERE request_id=?";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(q)){p.setString(1,s);p.setString(2,s);p.setString(3,s);p.setInt(4,id);if(p.executeUpdate()==0)throw new RecordNotFoundException("Request not found.");}
    }
    private List<String> report(String sql)throws SQLException{
        List<String> out=new ArrayList<>();try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){while(r.next())out.add(r.getString(1));}return out;
    }
    public List<String> reportConsentRate()throws SQLException{return report("SELECT CONCAT(p.purpose_name,' | consents=',COUNT(c.consent_id),' | active=',COALESCE(SUM(c.consent_status='ACTIVE' AND (c.expiry_date IS NULL OR c.expiry_date>=NOW())),0),' | rate=',ROUND(100*COALESCE(SUM(c.consent_status='ACTIVE' AND (c.expiry_date IS NULL OR c.expiry_date>=NOW())),0)/NULLIF(COUNT(c.consent_id),0),2),'%') FROM processing_purpose p LEFT JOIN consent_record c ON c.purpose_id=p.purpose_id GROUP BY p.purpose_id,p.purpose_name");}
    public List<String> reportCompletedOnTime()throws SQLException{return report("SELECT CONCAT('Request ',request_id,' | ',request_type,' | ',IF(completed_date<=due_date,'Within deadline','Late')) FROM rights_request WHERE request_status='COMPLETED'");}
    public List<String> reportExpiredRetention()throws SQLException{return report("SELECT CONCAT('Consent ',c.consent_id,' | ',dp.full_name,' | ',dc.category_name,' | ended ',DATE_ADD(c.consent_date,INTERVAL rp.retention_days DAY)) FROM consent_record c JOIN data_principal dp ON dp.principal_id=c.principal_id JOIN purpose_data_category pc ON pc.purpose_id=c.purpose_id JOIN data_category dc ON dc.category_id=pc.category_id JOIN retention_policy rp ON rp.category_id=dc.category_id WHERE DATE_ADD(c.consent_date,INTERVAL rp.retention_days DAY)<CURRENT_DATE AND rp.legal_hold=FALSE");}
}
