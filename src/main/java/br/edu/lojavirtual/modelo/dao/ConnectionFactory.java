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

    private static final String DB_URL = montarUrl();
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DB_USER = env("DB_USER", env("MYSQLUSER", "root"));
    private static final String DB_PASSWORD = env("DB_PASSWORD", env("MYSQLPASSWORD", "1234"));

    private static String montarUrl() {
        String url = env("DB_URL", "");
        if (url.startsWith("jdbc:")) {
            return url;
        }
        if (url.startsWith("mysql://")) {
            // formato mysql://[usuario:senha@]host:porta/banco
            String resto = url.substring("mysql://".length());
            int arroba = resto.lastIndexOf('@');
            if (arroba >= 0) {
                resto = resto.substring(arroba + 1);
            }
            return "jdbc:mysql://" + resto + (resto.contains("?") ? "&" : "?")
                    + "useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        }
        return "jdbc:mysql://" + env("MYSQLHOST", "localhost") + ":" + env("MYSQLPORT", "3306")
                + "/" + env("MYSQLDATABASE", "projetolojavirtual")
                + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    }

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
        try {
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (SQLException e) {
            // Diagnostico: host/porta/banco (sem usuario e senha) e a causa raiz da falha de conexao.
            Throwable causa = e;
            while (causa.getCause() != null) {
                causa = causa.getCause();
            }
            java.util.logging.Logger.getLogger(ConnectionFactory.class.getName()).log(
                    java.util.logging.Level.SEVERE, "Falha ao conectar em {0}: {1}: {2}",
                    new Object[]{DB_URL, causa.getClass().getName(), causa.getMessage()});
            throw e;
        }
    }

    public PreparedStatement getPreparedStatement(String sql) throws SQLException {
        Connection con = getConnection();
        return con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
    }
}
