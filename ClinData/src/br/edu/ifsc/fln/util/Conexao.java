package br.edu.ifsc.fln.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String USER = "root";
    private static final String PASSWORD = "RgDzcrnouCPoMpcAUcnwTPFVnuzuTDxZ";
    private static final String URL = "jdbc:mysql://switchback.proxy.rlwy.net:27098/railway";

    private static Connection conexao;
    private static long ultimoUso = 0;

    private Conexao() {
    }

    public static Connection getConnection() throws SQLException {

        boolean ficouParada = System.currentTimeMillis() - ultimoUso > 60_000;

        if (conexao == null
                || conexao.isClosed()
                || (ficouParada && !conexao.isValid(3))) {
            conexao = abrirConexao();
        }

        ultimoUso = System.currentTimeMillis();
        return conexao;
    }

    private static Connection abrirConexao() throws SQLException {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException primeiraFalha) {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        }
    }

    public static void fechar() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
            }
        } catch (SQLException e) {
            System.out.println("Erro ao fechar a conexão: " + e.getMessage());
        }
    }
}
