package dao;
import entity.*;
import exception.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
public interface PrivacyService {
    int registerPrincipal(DataPrincipal p) throws SQLException,PrivacySystemException;
    int registerPurpose(ProcessingPurpose p) throws SQLException,PrivacySystemException;
    int registerCategory(DataCategory c) throws SQLException,PrivacySystemException;
    void linkPurposeCategory(int purposeId,int categoryId) throws SQLException,PrivacySystemException;
    int captureConsent(int principalId,int purposeId,LocalDate expiry) throws SQLException,PrivacySystemException;
    void withdrawConsent(int principalId,int purposeId) throws SQLException,PrivacySystemException;
    boolean checkPermission(int principalId,int purposeId) throws SQLException,PrivacySystemException;
    int submitRequest(int principalId,String type) throws SQLException,PrivacySystemException;
    void updateRequest(int requestId,String status) throws SQLException,PrivacySystemException;
    List<String> reportConsentRate() throws SQLException;
    List<String> reportCompletedOnTime() throws SQLException;
    List<String> reportExpiredRetention() throws SQLException;
}
