package br.edu.lojavirtual.controlador;

import br.edu.lojavirtual.modelo.dao.UsuarioDao;
import br.edu.lojavirtual.modelo.entidade.Usuario;
import br.edu.lojavirtual.servico.AuthFilter;
import br.edu.lojavirtual.servico.EmailServico;
import br.edu.lojavirtual.servico.RecuperacaoSenhaServico;
import br.edu.lojavirtual.servico.LimiteRecuperacao;
import br.edu.lojavirtual.modelo.dao.RecuperacaoSenhaDao;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import org.h2.jdbcx.JdbcConnectionPool;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.*;

/** Requisicoes HTTP reais com cookies, JSPs, servlet, filtro e banco isolado. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AutenticacaoHttpTest {
    private Tomcat tomcat;
    private JdbcConnectionPool pool;
    private UsuarioDao dao;
    private URI base;
    private Navegador navegador;
    private volatile boolean bancoIndisponivel;
    private volatile boolean falhaEmail;
    private GreenMail smtp;
    private java.util.concurrent.ExecutorService executorEmail;
    private RecuperacaoSenhaServico recuperacao;

    @BeforeAll
    void iniciar() throws Exception {
        pool = JdbcConnectionPool.create("jdbc:h2:mem:http_" + UUID.randomUUID()
                + ";MODE=MySQL;IGNORECASE=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        String sql = Files.readString(Path.of("database/001_autenticacao.sql"))
                .replace(" ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci", "")
                .replaceAll("(?m)^--[^\\r\\n]*", "");
        try (var con = pool.getConnection(); var stmt = con.createStatement()) {
            for (String comando : sql.split(";")) {
                if (!comando.isBlank()) stmt.execute(comando);
            }
        }
        dao = new UsuarioDao(pool) {
            @Override
            public int cadastrar(Usuario usuario) throws SQLException {
                if (bancoIndisponivel) throw new SQLException("detalhe privado do banco", "08001");
                return super.cadastrar(usuario);
            }

            @Override
            public Usuario buscarPorNomeUsuario(String nome) throws SQLException {
                if (bancoIndisponivel) throw new SQLException("detalhe privado do banco", "08001");
                return super.buscarPorNomeUsuario(nome);
            }
        };
        tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory(Path.of("target"), "auth-http-").toString());
        tomcat.setPort(0);
        tomcat.getConnector().setProperty("address", "127.0.0.1");
        tomcat.init();
        base = URI.create("http://127.0.0.1:" + tomcat.getConnector().getLocalPort() + "/loja-teste");
        smtp = new GreenMail(new ServerSetup(0, "127.0.0.1", "smtp"));
        smtp.setUser("ana@example.test", "ana", "senha-teste");
        smtp.start();
        executorEmail = java.util.concurrent.Executors.newSingleThreadExecutor();
        EmailServico emails = new EmailServico("127.0.0.1", smtp.getSmtp().getPort(), null, null,
                "loja@example.test", "nenhuma") {
            @Override public void enviarRecuperacao(String destinatario, String link) throws jakarta.mail.MessagingException {
                if (falhaEmail) throw new jakarta.mail.MessagingException("falha SMTP de teste");
                super.enviarRecuperacao(destinatario, link);
            }
        };
        recuperacao = new RecuperacaoSenhaServico(dao, new RecuperacaoSenhaDao(pool), emails,
                base.toString(), executorEmail, java.time.Clock.systemUTC());
        Context ctx = tomcat.addWebapp("/loja-teste", Path.of("src/main/webapp").toAbsolutePath().toString());
        ctx.setParentClassLoader(getClass().getClassLoader());
        ctx.setUseHttpOnly(true);
        Tomcat.addServlet(ctx, "login", new LoginControlador(dao));
        for (String rota : LoginControlador.class.getAnnotation(WebServlet.class).urlPatterns()) {
            ctx.addServletMappingDecoded(rota, "login");
        }
        Tomcat.addServlet(ctx, "logout", new LogoutControlador());
        ctx.addServletMappingDecoded("/LogoutControlador", "logout");
        Tomcat.addServlet(ctx, "recuperacao", new RecuperacaoSenhaControlador(recuperacao,
                new LimiteRecuperacao(java.time.Clock.systemUTC(), 1000, 1000)));
        for (String rota : RecuperacaoSenhaControlador.class.getAnnotation(WebServlet.class).urlPatterns()) {
            ctx.addServletMappingDecoded(rota, "recuperacao");
        }
        // Endpoint de teste para inspecionar a sessao e simular sua expiracao.
        Tomcat.addServlet(ctx, "sessaoTeste", new HttpServlet() {
            @Override
            protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                if ("1".equals(req.getParameter("expirar"))) {
                    req.getSession(false).invalidate();
                    return;
                }
                resp.getWriter().print(req.getSession(false).getAttribute("usuarioId") + ":"
                        + req.getSession(false).getAttribute("usuarioNome"));
                var atributos = req.getSession(false).getAttributeNames();
                while (atributos.hasMoreElements()) {
                    assertFalse(atributos.nextElement().toLowerCase().contains("senha"));
                }
            }
        });
        ctx.addServletMappingDecoded("/PedidoControlador", "sessaoTeste");
        FilterDef filtro = new FilterDef();
        filtro.setFilterName("auth");
        filtro.setFilter(new AuthFilter(dao));
        ctx.addFilterDef(filtro);
        FilterMap mapa = new FilterMap();
        mapa.setFilterName("auth");
        mapa.addURLPattern("/*");
        ctx.addFilterMap(mapa);
        tomcat.start();
        base = URI.create("http://127.0.0.1:" + tomcat.getConnector().getLocalPort() + "/loja-teste");
    }

    @BeforeEach
    void preparar() throws Exception {
        bancoIndisponivel = false;
        executorEmail.submit(() -> {}).get(10, java.util.concurrent.TimeUnit.SECONDS);
        smtp.purgeEmailFromAllMailboxes();
        falhaEmail = false;
        navegador = new Navegador();
        try (var con = pool.getConnection(); var stmt = con.createStatement()) {
            stmt.executeUpdate("DELETE FROM recuperacao_senha");
            stmt.executeUpdate("DELETE FROM usuario");
        }
    }

    @AfterAll
    void encerrar() throws Exception {
        if (executorEmail != null) executorEmail.close();
        if (smtp != null) smtp.stop();
        if (tomcat != null) {
            tomcat.stop();
            tomcat.destroy();
        }
        if (pool != null) {
            assertEquals(0, pool.getActiveConnections());
            try (var con = pool.getConnection(); var stmt = con.createStatement()) {
                stmt.execute("SHUTDOWN");
            }
            pool.dispose();
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/Index.jsp", "/Menu.jsp", "/CadastroCliente.jsp", "/PedidoControlador",
            "/ProdutoControlador", "/Login.jsp/outro", "/css/falso.jsp"})
    void bloqueiaAcessoDiretoSemCriarSessao(String rota) throws Exception {
        var resposta = navegador.get(rota);
        assertEquals(302, resposta.statusCode(), rota);
        assertEquals("/loja-teste/Login.jsp", resposta.headers().firstValue("Location").orElseThrow());
        assertEquals("no-store", resposta.headers().firstValue("Cache-Control").orElseThrow());
        assertTrue(navegador.cookies.getCookieStore().getCookies().isEmpty());
    }

    @Test
    void containerNaoExpoeJspInterno() throws Exception {
        assertEquals(404, navegador.get("/WEB-INF/usuario/Login.jsp").statusCode());
        assertTrue(navegador.cookies.getCookieStore().getCookies().isEmpty());
    }

    @Test
    void bloqueiaPostDiretoMesmoComIdForjado() throws Exception {
        var resposta = navegador.client.send(HttpRequest.newBuilder(URI.create(base + "/PedidoControlador"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("usuarioId=1&usuarioNome=admin")).build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(302, resposta.statusCode());
        assertEquals("/loja-teste/Login.jsp", resposta.headers().firstValue("Location").orElseThrow());
        assertTrue(navegador.cookies.getCookieStore().getCookies().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/Login.jsp", "/CadastroUsuario.jsp", "/LoginControlador", "/css/Estilo.css",
            "/css/Autenticacao.css", "/vendor/bootstrap/bootstrap.min.css", "/vendor/bootstrap/bootstrap.bundle.min.js", "/EsqueciSenha.jsp"})
    void liberaFormulariosERecursosPublicos(String rota) throws Exception {
        var resposta = navegador.get(rota);
        assertEquals(200, resposta.statusCode(), resposta.body());
        if (rota.endsWith(".jsp")) {
            assertTrue(resposta.body().contains("name=\"csrfToken\""));
            assertFalse(resposta.body().contains("<%@"));
        }
    }

    @Test
    void cadastraFazLoginRenovaSessaoEProtegeAposExpirar() throws Exception {
        var cadastro = navegador.post(formularioCadastro("ana"));
        assertEquals(302, cadastro.statusCode(), cadastro.body());
        assertEquals("/loja-teste/Login.jsp", cadastro.headers().firstValue("Location").orElseThrow());
        Usuario usuario = dao.buscarPorNomeUsuario("ana");
        assertTrue(BCrypt.checkpw("Senha de teste 123!", usuario.getSenhaHash()));
        assertEquals(302, navegador.get("/PedidoControlador").statusCode(), "Cadastro nao autentica");
        assertTrue(navegador.get("/Login.jsp").body().contains("Conta criada com sucesso"));
        assertFalse(navegador.get("/Login.jsp").body().contains("Conta criada com sucesso"));
        String cookieAnterior = navegador.sessao();
        var login = navegador.post(formularioLogin(navegador, "ana", "Senha de teste 123!"));
        assertEquals(302, login.statusCode());
        assertEquals("/loja-teste/Index.jsp", login.headers().firstValue("Location").orElseThrow());
        assertNotEquals(cookieAnterior, navegador.sessao());
        assertEquals(usuario.getId() + ":ana", navegador.get("/PedidoControlador").body());
        var painel = navegador.get("/Index.jsp");
        assertEquals(200, painel.statusCode(), painel.body());
        assertTrue(painel.body().contains("Visão geral"));
        assertEquals(200, navegador.get("/").statusCode());
        Navegador antigo = new Navegador();
        var semSessao = antigo.client.send(HttpRequest.newBuilder(URI.create(base + "/PedidoControlador"))
                .header("Cookie", "JSESSIONID=" + cookieAnterior).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(302, semSessao.statusCode());
        assertEquals(302, navegador.get("/Login.jsp").statusCode());
        navegador.get("/PedidoControlador?expirar=1");
        assertEquals(302, navegador.get("/Index.jsp").statusCode());
    }

    @Test
    void senhaIncorretaOuUsuarioInexistenteNaoAutentica() throws Exception {
        dao.cadastrar(new Usuario(null, "ana", BCrypt.hashpw("Senha correta", BCrypt.gensalt()), "ana@example.test"));
        for (String nome : List.of("ana", "inexistente")) {
            var resposta = navegador.post(formularioLogin(navegador, nome, "Senha errada"));
            assertEquals(401, resposta.statusCode());
            assertTrue(resposta.body().contains("Usuário ou senha inválidos."));
            assertFalse(resposta.body().contains("Senha errada"));
            assertEquals(302, navegador.get("/PedidoControlador").statusCode());
        }
    }

    @Test
    void rejeitaNomeOuEmailDuplicadoSemAnunciarSucesso() throws Exception {
        assertEquals(302, navegador.post(formularioCadastro("ana")).statusCode());
        var mesmoNome = formularioCadastro("ANA");
        mesmoNome.put("email", "outra@example.test");
        assertEquals(409, navegador.post(mesmoNome).statusCode());
        var mesmoEmail = formularioCadastro("bia");
        mesmoEmail.put("email", "ANA@example.test");
        var resposta = navegador.post(mesmoEmail);
        assertEquals(409, resposta.statusCode());
        assertTrue(resposta.body().contains("já cadastrado"));
        assertFalse(resposta.body().contains("Conta criada com sucesso"));
        assertNull(dao.buscarPorNomeUsuario("bia"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"nomeUsuario", "email", "senha", "confirmacaoSenha", "senhaLonga", "senhaUnicode", "nomeInjetado"})
    void validaCadastroNoServidor(String campo) throws Exception {
        var formulario = formularioCadastro("ana");
        switch (campo) {
            case "senhaLonga" -> formulario.put("senha", "x".repeat(73));
            case "senhaUnicode" -> formulario.put("senha", "á".repeat(37));
            case "nomeInjetado" -> formulario.put("nomeUsuario", "\"><script>alert(1)</script>");
            default -> formulario.remove(campo);
        }
        var resposta = navegador.post(formulario);
        assertEquals(400, resposta.statusCode(), resposta.body());
        assertNull(dao.buscarPorNomeUsuario("ana"));
        assertFalse(resposta.body().contains("<script>alert(1)</script>"));
        assertFalse(resposta.body().contains("Senha de teste 123!"));
    }

    @Test
    void rejeitaConfirmacaoDiferenteESenhaCurta() throws Exception {
        var formulario = formularioCadastro("ana");
        formulario.put("confirmacaoSenha", "outra senha");
        assertEquals(400, navegador.post(formulario).statusCode());
        formulario.put("senha", "1234567");
        formulario.put("confirmacaoSenha", "1234567");
        assertEquals(400, navegador.post(formulario).statusCode());
        assertNull(dao.buscarPorNomeUsuario("ana"));
    }

    @Test
    void rejeitaPostSemTokenOuComTokenDeOutraSessao() throws Exception {
        var formulario = formularioCadastro("ana");
        formulario.remove("csrfToken");
        assertEquals(403, navegador.post(formulario).statusCode());
        Navegador outro = new Navegador();
        formulario.put("csrfToken", outro.token("/CadastroUsuario.jsp"));
        assertEquals(403, navegador.post(formulario).statusCode());
        assertNull(dao.buscarPorNomeUsuario("ana"));
        var login = formularioLogin(navegador, "ana", "senha");
        login.remove("csrfToken");
        assertEquals(403, navegador.post(login).statusCode());
    }

    @Test
    void falhaNoBancoNaoViraSucessoNemCredenciaisInvalidas() throws Exception {
        var formulario = formularioCadastro("ana");
        bancoIndisponivel = true;
        var cadastro = navegador.post(formulario);
        assertEquals(503, cadastro.statusCode());
        assertFalse(cadastro.body().contains("detalhe privado"));
        var login = navegador.post(formularioLogin(navegador, "ana", "Senha de teste 123!"));
        assertEquals(503, login.statusCode());
        assertEquals(302, navegador.get("/PedidoControlador").statusCode());
    }

    @Test
    void rejeitaOperacaoAusenteOuDesconhecida() throws Exception {
        assertEquals(400, navegador.post(Map.of()).statusCode());
        assertEquals(400, navegador.post(Map.of("opcao", "desconhecida")).statusCode());
    }

    @Test
    void loginsConcorrentesMantemUsuariosSeparados() throws Exception {
        List<Navegador> navegadores = new ArrayList<>();
        List<CompletableFuture<HttpResponse<String>>> pendentes = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            String nome = "pessoa" + i;
            dao.cadastrar(new Usuario(null, nome, BCrypt.hashpw("Senha " + i, BCrypt.gensalt()), nome + "@example.test"));
            Navegador cliente = new Navegador();
            navegadores.add(cliente);
            var formulario = formularioLogin(cliente, nome, "Senha " + i);
            pendentes.add(cliente.client.sendAsync(cliente.postRequest(formulario), HttpResponse.BodyHandlers.ofString()));
        }
        for (int i = 0; i < 4; i++) {
            assertEquals(302, pendentes.get(i).join().statusCode());
            assertTrue(navegadores.get(i).get("/PedidoControlador").body().endsWith(":pessoa" + i));
        }
    }

    private Map<String, String> formularioCadastro(String nome) throws Exception {
        return new HashMap<>(Map.of("opcao", "cadastrar", "nomeUsuario", nome,
                "email", nome + "@example.test", "senha", "Senha de teste 123!",
                "confirmacaoSenha", "Senha de teste 123!", "csrfToken", navegador.token("/CadastroUsuario.jsp")));
    }

    @Test
    void logoutExigePostETokenEEncerraSessao() throws Exception {
        navegador.post(formularioCadastro("ana"));
        navegador.post(formularioLogin(navegador, "ana", "Senha de teste 123!"));
        var painel = navegador.get("/Index.jsp");
        assertTrue(painel.body().contains("Olá, ana"));
        assertTrue(painel.body().contains("Sair"));
        assertEquals(405, navegador.get("/LogoutControlador").statusCode());
        assertEquals(403, navegador.postEm("/LogoutControlador", Map.of()).statusCode());
        assertEquals(200, navegador.get("/PedidoControlador").statusCode());
        String csrf = navegador.token("/Index.jsp");
        assertEquals(302, navegador.postEm("/LogoutControlador", Map.of("csrfToken", csrf)).statusCode());
        assertEquals(302, navegador.get("/Index.jsp").statusCode());
    }

    @Test
    void recuperaPorEmailTrocaSenhaRevogaSessoesEImpedeReutilizacao() throws Exception {
        navegador.post(formularioCadastro("ana"));
        navegador.post(formularioLogin(navegador, "ana", "Senha de teste 123!"));
        Navegador outro = new Navegador();
        var formulario = Map.of("opcao", "solicitar", "email", "ana@example.test",
                "csrfToken", outro.token("/EsqueciSenha.jsp"));
        var resposta = outro.postEm("/RecuperacaoSenhaControlador", formulario);
        assertEquals(202, resposta.statusCode(), resposta.body());
        executorEmail.submit(() -> {}).get(10, java.util.concurrent.TimeUnit.SECONDS);
        var mensagens = smtp.getReceivedMessages();
        assertEquals(1, mensagens.length);
        assertEquals("ana@example.test", mensagens[0].getAllRecipients()[0].toString());
        String corpo = (String) mensagens[0].getContent();
        assertTrue(corpo.contains("30 minutos"));
        var matcher = Pattern.compile("http://[^\\s]+/RedefinirSenha.jsp\\?token=([A-Za-z0-9_-]{43})").matcher(corpo);
        assertTrue(matcher.find(), corpo);
        String token = matcher.group(1);
        assertTrue(matcher.group().startsWith(base.toString()));
        try (var con = pool.getConnection(); var stmt = con.createStatement();
             var rs = stmt.executeQuery("SELECT token_hash FROM recuperacao_senha")) {
            assertTrue(rs.next());
            assertEquals(RecuperacaoSenhaServico.hashToken(token), rs.getString(1));
            assertNotEquals(token, rs.getString(1));
        }
        String rota = "/RedefinirSenha.jsp?token=" + token;
        assertEquals("no-referrer", outro.get(rota).headers().firstValue("Referrer-Policy").orElseThrow());
        var redefinir = new HashMap<>(Map.of("opcao", "redefinir", "token", token,
                "senha", "Nova senha 456!", "confirmacaoSenha", "Nova senha 456!", "csrfToken", outro.token(rota)));
        assertEquals(302, outro.postEm("/RecuperacaoSenhaControlador", redefinir).statusCode());
        assertEquals(302, navegador.get("/Index.jsp").statusCode(), "Sessao antiga deve ser revogada");
        assertEquals(302, outro.get("/Index.jsp").statusCode(), "Nao autenticar automaticamente");
        assertEquals(400, outro.get(rota).statusCode());
        redefinir.put("csrfToken", outro.token("/EsqueciSenha.jsp"));
        assertEquals(400, outro.postEm("/RecuperacaoSenhaControlador", redefinir).statusCode());
        assertEquals(401, outro.post(formularioLogin(outro, "ana", "Senha de teste 123!")).statusCode());
        assertEquals(302, outro.post(formularioLogin(outro, "ana", "Nova senha 456!")).statusCode());
    }

    @Test
    void solicitacaoNaoRevelaContaEValidaEmailECsrf() throws Exception {
        dao.cadastrar(new Usuario(null, "ana", BCrypt.hashpw("Senha de teste 123!", BCrypt.gensalt()), "ana@example.test"));
        for (String endereco : List.of("ana@example.test", "ausente@example.test")) {
            var resposta = navegador.postEm("/RecuperacaoSenhaControlador", Map.of("opcao", "solicitar",
                    "email", endereco, "csrfToken", navegador.token("/EsqueciSenha.jsp")));
            assertEquals(202, resposta.statusCode());
            assertTrue(resposta.body().contains("Se houver uma conta com esse e-mail"));
            assertFalse(resposta.body().contains("token="));
        }
        executorEmail.submit(() -> {}).get(10, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(1, smtp.getReceivedMessages().length);
        assertEquals(403, navegador.postEm("/RecuperacaoSenhaControlador", Map.of("opcao", "solicitar", "email", "ana@example.test")).statusCode());
        assertEquals(400, navegador.postEm("/RecuperacaoSenhaControlador", Map.of("opcao", "solicitar",
                "email", "email-invalido", "csrfToken", navegador.token("/EsqueciSenha.jsp"))).statusCode());
    }

    @Test
    void falhaSmtpInvalidaTokenSemAlterarSenha() throws Exception {
        Usuario ana = new Usuario(null, "ana", BCrypt.hashpw("Senha de teste 123!", BCrypt.gensalt()), "ana@example.test");
        dao.cadastrar(ana);
        falhaEmail = true;
        assertEquals(202, navegador.postEm("/RecuperacaoSenhaControlador", Map.of("opcao", "solicitar",
                "email", "ana@example.test", "csrfToken", navegador.token("/EsqueciSenha.jsp"))).statusCode());
        executorEmail.submit(() -> {}).get(10, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(0, smtp.getReceivedMessages().length);
        assertEquals(ana.getSenhaHash(), dao.buscarPorNomeUsuario("ana").getSenhaHash());
        try (var con = pool.getConnection(); var stmt = con.createStatement();
             var rs = stmt.executeQuery("SELECT COUNT(*) FROM recuperacao_senha WHERE utilizado_em IS NULL")) {
            assertTrue(rs.next());
            assertEquals(0, rs.getInt(1));
        }
    }

    @Test
    void redefinicaoValidaTokenSenhaConfirmacaoECsrf() throws Exception {
        int id = dao.cadastrar(new Usuario(null, "ana", BCrypt.hashpw("Senha antiga", BCrypt.gensalt()), "ana@example.test"));
        String token = "a".repeat(43);
        var agora = java.time.Instant.now();
        new RecuperacaoSenhaDao(pool).criar(id, RecuperacaoSenhaServico.hashToken(token), agora, agora.plusSeconds(1800));
        String rota = "/RedefinirSenha.jsp?token=" + token;
        var form = new HashMap<>(Map.of("opcao", "redefinir", "token", token, "senha", "Nova senha 456!",
                "confirmacaoSenha", "diferente", "csrfToken", navegador.token(rota)));
        assertEquals(400, navegador.postEm("/RecuperacaoSenhaControlador", form).statusCode());
        form.put("senha", "curta");
        form.put("confirmacaoSenha", "curta");
        assertEquals(400, navegador.postEm("/RecuperacaoSenhaControlador", form).statusCode());
        form.put("senha", "á".repeat(37));
        form.put("confirmacaoSenha", "á".repeat(37));
        assertEquals(400, navegador.postEm("/RecuperacaoSenhaControlador", form).statusCode());
        form.remove("csrfToken");
        assertEquals(403, navegador.postEm("/RecuperacaoSenhaControlador", form).statusCode());
        assertTrue(recuperacao.valido(token));
        for (String invalido : List.of("", "invalido", "%22%3E%3Cscript%3E", "b".repeat(43))) {
            var resposta = navegador.get("/RedefinirSenha.jsp?token=" + invalido);
            assertEquals(400, resposta.statusCode());
            assertFalse(resposta.body().contains("<script>"));
        }
    }

    private Map<String, String> formularioLogin(Navegador cliente, String nome, String senha) throws Exception {
        return new HashMap<>(Map.of("opcao", "login", "nomeUsuario", nome, "senha", senha,
                "csrfToken", cliente.token("/Login.jsp")));
    }

    private class Navegador {
        private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        private final HttpClient client = HttpClient.newBuilder().cookieHandler(cookies)
                .followRedirects(HttpClient.Redirect.NEVER).build();

        HttpResponse<String> get(String rota) throws Exception {
            return client.send(HttpRequest.newBuilder(URI.create(base + rota)).GET().build(), HttpResponse.BodyHandlers.ofString());
        }

        HttpRequest postRequest(Map<String, String> formulario) {
            return postRequest("/LoginControlador", formulario);
        }

        HttpRequest postRequest(String rota, Map<String, String> formulario) {
            String corpo = formulario.entrySet().stream().map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)
                    + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8)).collect(java.util.stream.Collectors.joining("&"));
            return HttpRequest.newBuilder(URI.create(base + rota))
                    .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(corpo)).build();
        }

        HttpResponse<String> postEm(String rota, Map<String, String> formulario) throws Exception {
            return client.send(postRequest(rota, formulario), HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> post(Map<String, String> formulario) throws Exception {
            return client.send(postRequest(formulario), HttpResponse.BodyHandlers.ofString());
        }

        String token(String rota) throws Exception {
            var resposta = get(rota);
            assertEquals(200, resposta.statusCode(), resposta.body());
            var matcher = Pattern.compile("name=\"csrfToken\" value=\"([^\"]+)\"").matcher(resposta.body());
            assertTrue(matcher.find(), resposta.body());
            return matcher.group(1);
        }

        String sessao() {
            return cookies.getCookieStore().getCookies().stream().filter(c -> c.getName().equals("JSESSIONID"))
                    .findFirst().orElseThrow().getValue();
        }
    }
}
