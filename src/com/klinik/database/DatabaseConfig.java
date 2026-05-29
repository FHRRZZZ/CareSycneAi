/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.klinik.database.DatabaseConfig
 */
package com.klinik.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String URL = "jdbc:mysql://localhost:3306/db_klinik?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        }
        catch (ClassNotFoundException classNotFoundException) {
            System.err.println("MySQL JDBC Driver tidak ditemukan!");
            classNotFoundException.printStackTrace();
        }
    }
}

