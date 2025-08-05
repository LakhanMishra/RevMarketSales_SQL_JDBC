package com.revmarket.config;
import java.io.InputStream;
import java.util.Properties;
public final class Props {
    private static final Properties P = new Properties();
    static {
        try (InputStream in = Props.class.getResourceAsStream("/application.properties")) { P.load(in); }
        catch (Exception e) { throw new RuntimeException("Cannot load application.properties", e); }
    }
    public static String get(String k){ return P.getProperty(k); }
}

