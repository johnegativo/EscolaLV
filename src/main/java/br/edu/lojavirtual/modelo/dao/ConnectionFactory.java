package br.edu.lojavirtual.modelo.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class ConnectionFactory {

    private static String env(String nome, String padrao) {
        String v = System.getenv(nome);
        return (v == null || v.isEmpty()) ? padrao : v;
    }

    private static final String DB_URL = "jdbc:mysql://" + env("MYSQLHOST", "localhost") + ":" + env("MYSQLPORT", "3306")
            + "/" + env("MYSQLDATABASE", "projetolojavirtual") + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DB_USER = env("MYSQLUSER", "root");
    private static final String DB_PASSWORD = env("MYSQLPASSWORD", "1234");

    private static ConnectionFactory instance;

    private ConnectionFactory() {
        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver do banco de dados não encontrado", e);
        }
    }

    public static ConnectionFactory getInstance() {
        if (instance == null) {
            instance = new ConnectionFactory();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public PreparedStatement getPreparedStatement(String sql) throws SQLException {
        Connection con = getConnection();
        return con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
    }
}
