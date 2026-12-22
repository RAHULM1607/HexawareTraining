package util;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
public final class PropertyReader {
    private static final Properties P = new Properties();
    static {
        try (InputStream in = PropertyReader.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) throw new IllegalStateException("Copy db.properties.example to db.properties in src/main/resources.");
            P.load(in);
        } catch (IOException e) { throw new ExceptionInInitializerError(e); }
    }
    private PropertyReader() {}
    public static String get(String key) {
        String value=P.getProperty(key);
        if(value==null || value.isBlank()) throw new IllegalStateException("Missing setting: "+key);
        return value.trim();
    }
    public static String jdbcUrl() {
        return "jdbc:mysql://"+get("db.host")+":"+get("db.port")+"/"+get("db.name")+"?useSSL=false&serverTimezone=UTC";
    }
}
