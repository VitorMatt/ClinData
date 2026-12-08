package br.edu.ifsc.fln.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String USER = "root";
    private static final String PASSWORD = "RgDzcrnouCPoMpcAUcnwTPFVnuzuTDxZ";
    private static final String URL = "jdbc:mysql://switchback.proxy.rlwy.net:27098/railway";

    public static Connection getConnection() throws SQLException {

        try {

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
        } catch (SQLException e) {

            return connection();
        }
    }

    public static Connection connection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}
