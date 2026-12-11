package br.edu.lojavirtual.modelo.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import javax.sql.DataSource;

/** Serializa as operacoes por usuario; senha, tokens e versao mudam atomicamente. */
public class RecuperacaoSenhaDao {
    private final Conexoes conexoes;

    public RecuperacaoSenhaDao() {
        conexoes = () -> ConnectionFactory.getInstance().getConnection();
    }

    public RecuperacaoSenhaDao(DataSource fonte) {
        Objects.requireNonNull(fonte);
        conexoes = fonte::getConnection;
    }

    public void criar(int usuarioId, String hash, Instant agora, Instant expira) throws SQLException {
        try (Connection con = conexoes.abrir()) {
            con.setAutoCommit(false);
            try {
                if (!bloquearUsuario(con, usuarioId)) throw new SQLException("Usuario inexistente");
                invalidarTodos(con, usuarioId, agora);
                try (var stmt = con.prepareStatement(
                        "INSERT INTO recuperacao_senha (usuario_id, token_hash, expira_em) VALUES (?, ?, ?)")) {
                    stmt.setInt(1, usuarioId);
                    stmt.setString(2, hash);
                    stmt.setObject(3, utc(expira));
                    stmt.executeUpdate();
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean valido(String hash, Instant agora) throws SQLException {
        try (Connection con = conexoes.abrir(); var stmt = con.prepareStatement(
                "SELECT id FROM recuperacao_senha WHERE token_hash = ? AND utilizado_em IS NULL AND expira_em > ?")) {
            stmt.setString(1, hash);
            stmt.setObject(2, utc(agora));
            try (var rs = stmt.executeQuery()) { return rs.next(); }
        }
    }

    public void invalidar(String hash, Instant agora) throws SQLException {
        try (Connection con = conexoes.abrir(); var stmt = con.prepareStatement(
                "UPDATE recuperacao_senha SET utilizado_em = ? WHERE token_hash = ? AND utilizado_em IS NULL")) {
            stmt.setObject(1, utc(agora));
            stmt.setString(2, hash);
            stmt.executeUpdate();
        }
    }

    public boolean redefinir(String hash, String novoHashSenha, Instant agora) throws SQLException {
        try (Connection con = conexoes.abrir()) {
            con.setAutoCommit(false);
            try {
                Integer usuarioId = null;
                try (var stmt = con.prepareStatement("SELECT usuario_id FROM recuperacao_senha WHERE token_hash = ?")) {
                    stmt.setString(1, hash);
                    try (var rs = stmt.executeQuery()) { if (rs.next()) usuarioId = rs.getInt(1); }
                }
                if (usuarioId == null || !bloquearUsuario(con, usuarioId)) {
                    con.rollback();
                    return false;
                }
                // Leitura com bloqueio enxerga o estado atual mesmo no REPEATABLE READ do MySQL.
                try (var stmt = con.prepareStatement("SELECT id FROM recuperacao_senha WHERE token_hash = ?"
                        + " AND utilizado_em IS NULL AND expira_em > ? FOR UPDATE")) {
                    stmt.setString(1, hash);
                    stmt.setObject(2, utc(agora));
                    try (var rs = stmt.executeQuery()) {
                        if (!rs.next()) { con.rollback(); return false; }
                    }
                }
                new UsuarioDao().atualizarSenhaHash(con, usuarioId, novoHashSenha);
                try (var stmt = con.prepareStatement("UPDATE usuario SET versao_sessao = versao_sessao + 1 WHERE id = ?")) {
                    stmt.setInt(1, usuarioId);
                    stmt.executeUpdate();
                }
                invalidarTodos(con, usuarioId, agora);
                con.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private boolean bloquearUsuario(Connection con, int id) throws SQLException {
        try (var stmt = con.prepareStatement("SELECT id FROM usuario WHERE id = ? FOR UPDATE")) {
            stmt.setInt(1, id);
            try (var rs = stmt.executeQuery()) { return rs.next(); }
        }
    }

    private void invalidarTodos(Connection con, int id, Instant agora) throws SQLException {
        try (var stmt = con.prepareStatement(
                "UPDATE recuperacao_senha SET utilizado_em = ? WHERE usuario_id = ? AND utilizado_em IS NULL")) {
            stmt.setObject(1, utc(agora));
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }

    private static LocalDateTime utc(Instant instante) {
        return LocalDateTime.ofInstant(instante, ZoneOffset.UTC);
    }

    @FunctionalInterface
    private interface Conexoes { Connection abrir() throws SQLException; }
}
