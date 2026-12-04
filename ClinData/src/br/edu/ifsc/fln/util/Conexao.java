package br.edu.ifsc.fln.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

//    private static final String HOST = "mysql.railway.internal";
//    private static final String PORT = "3306";
//    private static final String DBNAME = "railway";
    private static final String USER = "root";
    private static final String PASSWORD = "RgDzcrnouCPoMpcAUcnwTPFVnuzuTDxZ";
    private static final String URL = "jdbc:mysql://switchback.proxy.rlwy.net:27098/railway";
//    private static final String URL =
//            "jdbc:mysql://" +
//                    HOST + ":" +
//                    PORT + "/" +
//                    DBNAME;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}
