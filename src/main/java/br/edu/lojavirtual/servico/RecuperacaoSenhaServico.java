package br.edu.lojavirtual.servico;

import br.edu.lojavirtual.modelo.dao.RecuperacaoSenhaDao;
import br.edu.lojavirtual.modelo.dao.UsuarioDao;
import jakarta.mail.MessagingException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.logging.Logger;
import org.mindrot.jbcrypt.BCrypt;

public class RecuperacaoSenhaServico {
    private static final Logger LOG = Logger.getLogger(RecuperacaoSenhaServico.class.getName());
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UsuarioDao usuarios;
    private final RecuperacaoSenhaDao tokens;
    private final EmailServico email;
    private final String baseUrl;
    private final Executor executor;
    private final Clock relogio;

    public RecuperacaoSenhaServico(UsuarioDao usuarios, RecuperacaoSenhaDao tokens, EmailServico email,
            String baseUrl, Executor executor, Clock relogio) {
        this.usuarios = usuarios;
        this.tokens = tokens;
        this.email = email;
        this.baseUrl = validarBaseUrl(baseUrl);
        this.executor = java.util.Objects.requireNonNull(executor);
        this.relogio = relogio;
    }

    /** A resposta HTTP nao aguarda consulta de conta ou SMTP, evitando revelar sua existencia. */
    public void solicitar(String endereco) {
        executor.execute(() -> enviar(endereco));
    }

    private void enviar(String endereco) {
        String hash = null;
        try {
            var usuario = usuarios.buscarPorEmail(endereco);
            if (usuario == null) return;
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            hash = hashToken(token);
            Instant agora = relogio.instant();
            tokens.criar(usuario.getId(), hash, agora, agora.plus(Duration.ofMinutes(30)));
            email.enviarRecuperacao(usuario.getEmail(), baseUrl + "/RedefinirSenha.jsp?token=" + token);
        } catch (SQLException | MessagingException | RuntimeException e) {
            // Nao registra endereco, link, token, senha ou detalhes internos do SMTP.
            LOG.warning("Falha ao processar a solicitação de recuperação de senha.");
            if (hash != null) {
                try { tokens.invalidar(hash, relogio.instant()); }
                catch (SQLException ex) { LOG.warning("Falha ao invalidar solicitação não enviada."); }
            }
        }
    }

    public boolean valido(String token) throws SQLException {
        return formatoValido(token) && tokens.valido(hashToken(token), relogio.instant());
    }

    public boolean redefinir(String token, String senha) throws SQLException {
        if (!PoliticaSenha.novaValida(senha)) throw new IllegalArgumentException("Senha inválida");
        if (!valido(token)) return false;
        String hash = BCrypt.hashpw(senha, BCrypt.gensalt());
        return tokens.redefinir(hashToken(token), hash, relogio.instant());
    }

    public static boolean formatoValido(String token) {
        return token != null && token.matches("[A-Za-z0-9_-]{43}");
    }

    public static String hashToken(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    public static String validarBaseUrl(String valor) {
        URI uri = URI.create(valor);
        if (uri.getHost() == null || uri.getRawUserInfo() != null || uri.getRawQuery() != null
                || uri.getRawFragment() != null || !("https".equals(uri.getScheme())
                || ("http".equals(uri.getScheme()) && Set.of("localhost", "127.0.0.1", "[::1]").contains(uri.getHost())))) {
            throw new IllegalArgumentException("LOJA_BASE_URL deve ser HTTPS, ou HTTP somente em localhost");
        }
        return valor.replaceAll("/+$", "");
    }
}
