package br.edu.lojavirtual.modelo.dao;

import br.edu.lojavirtual.modelo.entidade.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;
import java.util.regex.Pattern;
import javax.sql.DataSource;

/**
 * Persistencia de usuarios com conexoes locais a cada operacao.
 * Erros SQL sao propagados para que o chamador nao informe sucesso indevidamente.
 */
public class UsuarioDao {
    // Formato produzido pelo jBCrypt 0.4. O hash deve ser gerado antes da gravacao.
    private static final Pattern HASH_BCRYPT = Pattern.compile(
            "\\$2a\\$(0[4-9]|[12][0-9]|30)\\$[./A-Za-z0-9]{53}");
    private final FornecedorConexao conexoes;

    public UsuarioDao() {
        conexoes = () -> ConnectionFactory.getInstance().getConnection();
    }

    /** Permite usar uma fonte de conexoes isolada nos testes ou um pool no servidor. */
    public UsuarioDao(DataSource dataSource) {
        Objects.requireNonNull(dataSource, "Fonte de conexoes obrigatoria");
        conexoes = dataSource::getConnection;
    }

    /** Salva um hash ja gerado e devolve o ID atribuido pelo banco. */
    public int cadastrar(Usuario usuario) throws SQLException {
        Objects.requireNonNull(usuario, "Usuario obrigatorio");
        validarHash(usuario.getSenhaHash());
        String sql = "INSERT INTO usuario (nomeusuario, senhahash, email) VALUES (?, ?, ?)";
        try (Connection con = conexoes.abrir();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, usuario.getNomeUsuario());
            stmt.setString(2, usuario.getSenhaHash());
            stmt.setString(3, usuario.getEmail());
            if (stmt.executeUpdate() != 1) {
                throw new SQLException("O cadastro nao inseriu um usuario");
            }
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("O banco nao retornou o ID do usuario");
                }
                int id = keys.getInt(1);
                usuario.setId(id);
                return id;
            }
        }
    }

    /** Retorna null apenas quando nenhum usuario for encontrado. */
    public Usuario buscarPorNomeUsuario(String nomeUsuario) throws SQLException {
        return buscar("SELECT id, nomeusuario, senhahash, email, versao_sessao FROM usuario WHERE nomeusuario = ?",
                nomeUsuario);
    }

    /** Retorna null apenas quando nenhum usuario for encontrado. */
    public Usuario buscarPorEmail(String email) throws SQLException {
        return buscar("SELECT id, nomeusuario, senhahash, email, versao_sessao FROM usuario WHERE email = ?", email);
    }

    private Usuario buscar(String sql, String valor) throws SQLException {
        try (Connection con = conexoes.abrir();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, valor);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Usuario usuario = new Usuario(rs.getInt("id"), rs.getString("nomeusuario"),
                        rs.getString("senhahash"), rs.getString("email"));
                usuario.setVersaoSessao(rs.getLong("versao_sessao"));
                return usuario;
            }
        }
    }

    /** A versao muda na recuperacao de senha, revogando sessoes anteriores. */
    public long buscarVersaoSessao(int usuarioId) throws SQLException {
        try (Connection con = conexoes.abrir();
             PreparedStatement stmt = con.prepareStatement("SELECT versao_sessao FROM usuario WHERE id = ?")) {
            stmt.setInt(1, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getLong(1) : -1;
            }
        }
    }

    /** Retorna false se o ID nao existir; falhas de banco geram SQLException. */
    public boolean atualizarSenhaHash(int usuarioId, String senhaHash) throws SQLException {
        validarHash(senhaHash);
        try (Connection con = conexoes.abrir()) {
            return atualizarSenhaHash(con, usuarioId, senhaHash);
        }
    }

    /**
     * Usa a conexao do chamador sem fecha-la ou confirmar a transacao.
     * Permite futuramente trocar a senha e consumir o token na mesma transacao.
     */
    public boolean atualizarSenhaHash(Connection con, int usuarioId, String senhaHash)
            throws SQLException {
        validarHash(senhaHash);
        String sql = "UPDATE usuario SET senhahash = ? WHERE id = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, senhaHash);
            stmt.setInt(2, usuarioId);
            return stmt.executeUpdate() == 1;
        }
    }

    private static void validarHash(String senhaHash) {
        if (senhaHash == null || !HASH_BCRYPT.matcher(senhaHash).matches()) {
            throw new IllegalArgumentException("Informe um hash BCrypt valido, nunca a senha original");
        }
    }

    @FunctionalInterface
    private interface FornecedorConexao {
        Connection abrir() throws SQLException;
    }
}
