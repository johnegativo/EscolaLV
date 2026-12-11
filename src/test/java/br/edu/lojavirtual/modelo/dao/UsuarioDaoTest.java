package br.edu.lojavirtual.modelo.dao;

import br.edu.lojavirtual.modelo.entidade.Usuario;
import com.mysql.cj.jdbc.MysqlDataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import javax.sql.DataSource;
import org.h2.jdbcx.JdbcConnectionPool;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Executa por padrao em H2. LOJA_TEST_MYSQL=1 executa os mesmos contratos no MySQL,
 * criando e removendo apenas bancos exclusivos deste teste, com nomes aleatorios.
 */
class UsuarioDaoTest {
    private DataSource dataSource;
    private JdbcConnectionPool pool;
    private MysqlDataSource servidorMySql;
    private String bancoTemporario;
    private UsuarioDao dao;
    private String migracao;

    @BeforeEach
    void prepararBancoIsolado() throws Exception {
        migracao = Files.readString(Path.of("database", "001_autenticacao.sql"));
        if ("1".equals(System.getenv("LOJA_TEST_MYSQL"))) {
            servidorMySql = novaFonteMySql();
            String nome = "loja_auth_test_" + UUID.randomUUID().toString().replace("-", "");
            try (Connection con = servidorMySql.getConnection(); Statement stmt = con.createStatement()) {
                stmt.execute("CREATE DATABASE " + nome);
            }
            // So autoriza a limpeza depois de a criacao exclusiva ter sido bem-sucedida.
            bancoTemporario = nome;
            MysqlDataSource isolado = novaFonteMySql();
            isolado.setDatabaseName(bancoTemporario);
            dataSource = isolado;
        } else {
            pool = JdbcConnectionPool.create("jdbc:h2:mem:" + UUID.randomUUID()
                    + ";MODE=MySQL;IGNORECASE=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
            dataSource = pool;
            // H2 nao reproduz engine/charset/collation do MySQL; o restante e o mesmo SQL.
            migracao = migracao.replace(" ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci", "");
        }
        executarScript(migracao);
        dao = new UsuarioDao(dataSource);
    }

    @AfterEach
    void limparApenasBancoDeTeste() throws Exception {
        if (pool != null) {
            try {
                assertEquals(0, pool.getActiveConnections(), "O DAO deve devolver todas as conexoes");
                executarScript("SHUTDOWN");
            } finally {
                pool.dispose();
            }
        }
        if (bancoTemporario != null && bancoTemporario.matches("loja_auth_test_[a-f0-9]{32}")) {
            try (Connection con = servidorMySql.getConnection(); Statement stmt = con.createStatement()) {
                stmt.execute("DROP DATABASE " + bancoTemporario);
            }
        }
    }

    @Test
    void cadastraHashEBuscaUsuarioCompletoPorNomeEEmail() throws Exception {
        String senha = "Senha de teste 123!";
        String hash = BCrypt.hashpw(senha, BCrypt.gensalt());
        Usuario usuario = new Usuario(null, "ana", hash, "ana@example.test");

        int id = dao.cadastrar(usuario);

        assertTrue(id > 0);
        assertEquals(id, usuario.getId());
        Usuario porNome = dao.buscarPorNomeUsuario("ana");
        Usuario porEmail = dao.buscarPorEmail("ana@example.test");
        assertEquals(id, porNome.getId());
        assertEquals("ana", porNome.getNomeUsuario());
        assertEquals("ana@example.test", porNome.getEmail());
        assertEquals(hash, porNome.getSenhaHash());
        assertNotEquals(senha, porNome.getSenhaHash());
        assertEquals(60, porNome.getSenhaHash().length());
        assertTrue(BCrypt.checkpw(senha, porEmail.getSenhaHash()));
        assertFalse(BCrypt.checkpw("senha errada", porEmail.getSenhaHash()));
    }

    @Test
    void retornaNullParaUsuarioInexistente() throws Exception {
        assertNull(dao.buscarPorNomeUsuario("inexistente"));
        assertNull(dao.buscarPorEmail("inexistente@example.test"));
    }

    @Test
    void rejeitaNomeDuplicadoMesmoComDiferencaDeCaixa() throws Exception {
        Usuario original = novoUsuario("ana", "ana@example.test");
        dao.cadastrar(original);
        Usuario duplicado = novoUsuario("ANA", "outra@example.test");

        assertThrows(SQLException.class, () -> dao.cadastrar(duplicado));
        assertNull(duplicado.getId());
        assertEquals(original.getId(), dao.buscarPorNomeUsuario("ana").getId());
        assertNull(dao.buscarPorEmail("outra@example.test"));
    }

    @Test
    void rejeitaEmailDuplicado() throws Exception {
        dao.cadastrar(novoUsuario("ana", "ana@example.test"));
        assertThrows(SQLException.class,
                () -> dao.cadastrar(novoUsuario("bia", "ANA@example.test")));
        assertNull(dao.buscarPorNomeUsuario("bia"));
    }

    @Test
    void exigeNomeEEmailNoBanco() {
        assertThrows(SQLException.class, () -> dao.cadastrar(novoUsuario(null, "ana@example.test")));
        assertThrows(SQLException.class, () -> dao.cadastrar(novoUsuario("ana", null)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"senha em texto puro", "$2a$99$invalid", "$2a$10$curto"})
    void rejeitaSenhaOriginalOuHashMalformado(String valor) throws Exception {
        assertThrows(IllegalArgumentException.class,
                () -> dao.cadastrar(new Usuario(null, "ana", valor, "ana@example.test")));
        assertThrows(IllegalArgumentException.class, () -> dao.atualizarSenhaHash(1, valor));
        assertNull(dao.buscarPorNomeUsuario("ana"));
    }

    @Test
    void atualizaSomenteSenhaDoUsuarioEscolhido() throws Exception {
        Usuario ana = novoUsuario("ana", "ana@example.test");
        Usuario bia = novoUsuario("bia", "bia@example.test");
        dao.cadastrar(ana);
        dao.cadastrar(bia);
        String novoHash = BCrypt.hashpw("Nova senha 456!", BCrypt.gensalt());

        assertTrue(dao.atualizarSenhaHash(ana.getId(), novoHash));

        Usuario atualizado = dao.buscarPorEmail("ana@example.test");
        assertTrue(BCrypt.checkpw("Nova senha 456!", atualizado.getSenhaHash()));
        assertFalse(BCrypt.checkpw("Senha de teste 123!", atualizado.getSenhaHash()));
        assertEquals("ana", atualizado.getNomeUsuario());
        assertEquals(bia.getSenhaHash(), dao.buscarPorNomeUsuario("bia").getSenhaHash());
    }

    @Test
    void informaQuandoAtualizacaoNaoEncontraUsuario() throws Exception {
        assertFalse(dao.atualizarSenhaHash(999, novoUsuario("ana", "ana@example.test").getSenhaHash()));
    }

    @Test
    void respeitaRollbackDaTransacaoDoChamador() throws Exception {
        Usuario ana = novoUsuario("ana", "ana@example.test");
        dao.cadastrar(ana);
        String novoHash = BCrypt.hashpw("Nova senha", BCrypt.gensalt());
        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);
            assertTrue(dao.atualizarSenhaHash(con, ana.getId(), novoHash));
            assertFalse(con.isClosed());
            con.rollback();
        }
        assertEquals(ana.getSenhaHash(), dao.buscarPorNomeUsuario("ana").getSenhaHash());
    }

    @Test
    void trataEntradaSqlComoValorLiteral() throws Exception {
        dao.cadastrar(novoUsuario("ana", "ana@example.test"));
        assertNull(dao.buscarPorNomeUsuario("' OR 1=1 -- "));
        assertNull(dao.buscarPorEmail("' OR 1=1 -- "));
        String nome = "d'angelo";
        dao.cadastrar(novoUsuario(nome, "dangelo@example.test"));
        assertEquals(nome, dao.buscarPorNomeUsuario(nome).getNomeUsuario());
    }

    @Test
    void propagaFalhasDeBancoNasBuscasECadastroEAtualizacao() throws Exception {
        executarScript("DROP TABLE recuperacao_senha; DROP TABLE usuario;");
        assertThrows(SQLException.class, () -> dao.buscarPorNomeUsuario("ana"));
        assertThrows(SQLException.class, () -> dao.buscarPorEmail("ana@example.test"));
        Usuario usuario = novoUsuario("ana", "ana@example.test");
        assertThrows(SQLException.class, () -> dao.cadastrar(usuario));
        assertThrows(SQLException.class, () -> dao.atualizarSenhaHash(1, usuario.getSenhaHash()));
    }

    @Test
    void reaplicarMigracaoPreservaRegistros() throws Exception {
        Usuario ana = novoUsuario("ana", "ana@example.test");
        dao.cadastrar(ana);
        executarScript(migracao);
        assertEquals(ana.getId(), dao.buscarPorNomeUsuario("ana").getId());
        assertEquals(ana.getSenhaHash(), dao.buscarPorNomeUsuario("ana").getSenhaHash());
    }

    @Test
    void estruturaDeRecuperacaoExigeUsuarioTokenUnicoEValidade() throws Exception {
        int id = dao.cadastrar(novoUsuario("ana", "ana@example.test"));
        String sql = "INSERT INTO recuperacao_senha (usuario_id, token_hash, expira_em) VALUES (?, ?, ?)";
        try (Connection con = dataSource.getConnection(); var stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setString(2, "a".repeat(64));
            stmt.setTimestamp(3, java.sql.Timestamp.valueOf("2030-01-01 12:00:00"));
            assertEquals(1, stmt.executeUpdate());
            assertThrows(SQLException.class, stmt::executeUpdate);
            stmt.setInt(1, id + 10000);
            stmt.setString(2, "b".repeat(64));
            assertThrows(SQLException.class, stmt::executeUpdate);
            stmt.setInt(1, id);
            stmt.setNull(3, java.sql.Types.TIMESTAMP);
            assertThrows(SQLException.class, stmt::executeUpdate);
        }
        try (Connection con = dataSource.getConnection(); var stmt = con.createStatement();
             var rs = stmt.executeQuery("SELECT utilizado_em FROM recuperacao_senha")) {
            assertTrue(rs.next());
            assertNull(rs.getTimestamp(1));
            assertFalse(rs.next());
        }
    }

    private Usuario novoUsuario(String nome, String email) {
        return new Usuario(null, nome, BCrypt.hashpw("Senha de teste 123!", BCrypt.gensalt()), email);
    }

    @Test
    void tokenTemPrazoUsoUnicoERevogaSessoes() throws Exception {
        var tokens = new RecuperacaoSenhaDao(dataSource);
        var agora = java.time.Instant.parse("2026-10-27T00:00:00Z");
        Usuario ana = novoUsuario("ana", "ana@example.test");
        dao.cadastrar(ana);
        String token = "a".repeat(64);
        tokens.criar(ana.getId(), token, agora, agora.plusSeconds(1800));
        assertTrue(tokens.valido(token, agora));
        assertFalse(tokens.valido(token, agora.plusSeconds(1800)));
        String novoHash = BCrypt.hashpw("Nova senha 456!", BCrypt.gensalt());
        assertFalse(tokens.redefinir(token, novoHash, agora.plusSeconds(1800)));
        assertEquals(ana.getSenhaHash(), dao.buscarPorNomeUsuario("ana").getSenhaHash());
        assertTrue(tokens.redefinir(token, novoHash, agora.plusSeconds(1)));
        assertFalse(tokens.valido(token, agora.plusSeconds(2)));
        assertFalse(tokens.redefinir(token, ana.getSenhaHash(), agora.plusSeconds(2)));
        assertEquals(1, dao.buscarVersaoSessao(ana.getId()));
        assertEquals(novoHash, dao.buscarPorNomeUsuario("ana").getSenhaHash());
    }

    @Test
    void novaSolicitacaoRevogaLinksAnterioresSemTrocarSenha() throws Exception {
        var tokens = new RecuperacaoSenhaDao(dataSource);
        var agora = java.time.Instant.now();
        Usuario ana = novoUsuario("ana", "ana@example.test");
        dao.cadastrar(ana);
        tokens.criar(ana.getId(), "a".repeat(64), agora, agora.plusSeconds(1800));
        tokens.criar(ana.getId(), "b".repeat(64), agora, agora.plusSeconds(1800));
        assertFalse(tokens.valido("a".repeat(64), agora));
        assertTrue(tokens.valido("b".repeat(64), agora));
        assertEquals(ana.getSenhaHash(), dao.buscarPorNomeUsuario("ana").getSenhaHash());
        assertEquals(0, dao.buscarVersaoSessao(ana.getId()));
        tokens.invalidar("b".repeat(64), agora);
        assertFalse(tokens.valido("b".repeat(64), agora));
    }

    @Test
    void redefinicoesSimultaneasConsomemTokenUmaUnicaVez() throws Exception {
        var tokens = new RecuperacaoSenhaDao(dataSource);
        var agora = java.time.Instant.now();
        Usuario ana = novoUsuario("ana", "ana@example.test");
        dao.cadastrar(ana);
        String token = "c".repeat(64);
        tokens.criar(ana.getId(), token, agora, agora.plusSeconds(1800));
        String novoHash = BCrypt.hashpw("Nova senha 456!", BCrypt.gensalt());
        try (var executor = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var inicio = new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.Callable<Boolean> tentar = () -> {
                inicio.await();
                return tokens.redefinir(token, novoHash, agora);
            };
            var primeiro = executor.submit(tentar);
            var segundo = executor.submit(tentar);
            inicio.countDown();
            assertNotEquals(primeiro.get(10, java.util.concurrent.TimeUnit.SECONDS),
                    segundo.get(10, java.util.concurrent.TimeUnit.SECONDS));
        }
        assertEquals(1, dao.buscarVersaoSessao(ana.getId()));
    }

    @Test
    void falhaAposUpdateDaSenhaDesfazTodaTransacao() throws Exception {
        var tokens = new RecuperacaoSenhaDao(dataSource);
        var agora = java.time.Instant.now();
        Usuario ana = novoUsuario("ana", "ana@example.test");
        dao.cadastrar(ana);
        String token = "d".repeat(64);
        tokens.criar(ana.getId(), token, agora, agora.plusSeconds(1800));
        executarScript("ALTER TABLE usuario ADD CONSTRAINT teste_falha_versao CHECK (versao_sessao = 0)");
        assertThrows(SQLException.class, () -> tokens.redefinir(token,
                BCrypt.hashpw("Nova senha 456!", BCrypt.gensalt()), agora));
        assertEquals(ana.getSenhaHash(), dao.buscarPorNomeUsuario("ana").getSenhaHash());
        assertEquals(0, dao.buscarVersaoSessao(ana.getId()));
        assertTrue(tokens.valido(token, agora));
    }

    private void executarScript(String script) throws SQLException {
        String semComentarios = script.replaceAll("(?m)^--[^\\r\\n]*", "");
        try (Connection con = dataSource.getConnection(); Statement stmt = con.createStatement()) {
            for (String comando : semComentarios.split(";")) {
                if (!comando.isBlank()) {
                    stmt.execute(comando);
                }
            }
        }
    }

    private MysqlDataSource novaFonteMySql() throws SQLException {
        MysqlDataSource fonte = new MysqlDataSource();
        fonte.setServerName(System.getenv().getOrDefault("LOJA_TEST_MYSQL_HOST", "127.0.0.1"));
        fonte.setPort(Integer.parseInt(System.getenv().getOrDefault("LOJA_TEST_MYSQL_PORT", "3306")));
        fonte.setUser(System.getenv("LOJA_TEST_MYSQL_USER"));
        fonte.setPassword(System.getenv("LOJA_TEST_MYSQL_PASSWORD"));
        fonte.setUseSSL(false);
        fonte.setAllowPublicKeyRetrieval(true);
        fonte.setServerTimezone("UTC");
        return fonte;
    }
}
