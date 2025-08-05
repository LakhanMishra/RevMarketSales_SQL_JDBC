package com.revmarket.config;
import java.sql.*;
public final class Db {
    static { try { Class.forName("com.mysql.cj.jdbc.Driver"); } catch (ClassNotFoundException e) { throw new RuntimeException(e); } }
    public static Connection get() throws SQLException {
        Connection c = DriverManager.getConnection(Props.get("db.url"), Props.get("db.user"), Props.get("db.pass"));
        c.setAutoCommit(false);
        return c;
    }
}

