package br.edu.lojavirtual.controlador;

import br.edu.lojavirtual.modelo.dao.RecuperacaoSenhaDao;
import br.edu.lojavirtual.modelo.dao.UsuarioDao;
import br.edu.lojavirtual.servico.*;
import jakarta.annotation.Resource;
import jakarta.enterprise.concurrent.ManagedExecutorService;
import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.Clock;
import java.util.Locale;
import java.util.concurrent.RejectedExecutionException;
import java.util.logging.Logger;

@WebServlet(urlPatterns = {"/EsqueciSenha.jsp", "/RedefinirSenha.jsp", "/RecuperacaoSenhaControlador"})
public class RecuperacaoSenhaControlador extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(RecuperacaoSenhaControlador.class.getName());
    private static final String GENERICA = "Se houver uma conta com esse e-mail, você receberá um link para redefinir sua senha.";
    private final LimiteRecuperacao limite;
    private volatile RecuperacaoSenhaServico servico;
    @Resource(lookup = "java:comp/DefaultManagedExecutorService")
    private ManagedExecutorService executor;

    public RecuperacaoSenhaControlador() { limite = new LimiteRecuperacao(); }
    public RecuperacaoSenhaControlador(RecuperacaoSenhaServico servico, LimiteRecuperacao limite) {
        this.servico = servico;
        this.limite = limite;
    }

    private synchronized RecuperacaoSenhaServico servico() throws MessagingException {
        if (servico == null) {
            if (executor == null) throw new IllegalStateException("Executor gerenciado indisponível");
            servico = new RecuperacaoSenhaServico(new UsuarioDao(), new RecuperacaoSenhaDao(),
                    EmailServico.doAmbiente(), EmailServico.obrigatorio("LOJA_BASE_URL"), executor, Clock.systemUTC());
        }
        return servico;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        boolean redefinir = "/RedefinirSenha.jsp".equals(req.getServletPath());
        String token = req.getParameter("token");
        if (redefinir) {
            try {
                // A verificacao nao depende de SMTP, permitindo usar links ja enviados.
                boolean valido = servico != null ? servico.valido(token)
                        : RecuperacaoSenhaServico.formatoValido(token)
                        && new RecuperacaoSenhaDao().valido(RecuperacaoSenhaServico.hashToken(token), java.time.Instant.now());
                req.setAttribute("tokenValido", valido);
                if (!valido) {
                    exibir(req, resp, true, 400, "Este link é inválido, expirou ou já foi utilizado. Solicite um novo link.");
                    return;
                }
                req.setAttribute("token", token);
            } catch (SQLException e) { indisponivel(req, resp, true); return; }
        }
        exibir(req, resp, redefinir, 200, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String opcao = req.getParameter("opcao");
        boolean redefinir = "redefinir".equals(opcao);
        if (!redefinir && !"solicitar".equals(opcao)) { resp.sendError(400); return; }
        String token = req.getParameter("token");
        if (RecuperacaoSenhaServico.formatoValido(token)) req.setAttribute("token", token);
        req.setAttribute("tokenValido", redefinir && RecuperacaoSenhaServico.formatoValido(token));
        if (!CsrfToken.valido(req)) {
            exibir(req, resp, redefinir, 403, "O formulário expirou. Recarregue a página e tente novamente.");
            return;
        }
        try {
            if (!redefinir) {
                String email = req.getParameter("email");
                email = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
                if (email.length() > 255 || !email.matches("[^\\s@<>]+@[^\\s@<>]+\\.[^\\s@<>]+")) {
                    exibir(req, resp, false, 400, "Informe um e-mail válido."); return;
                }
                if (!limite.permitir(req.getRemoteAddr(), email)) {
                    resp.setHeader("Retry-After", "600");
                    exibir(req, resp, false, 429, "Muitas solicitações. Aguarde alguns minutos antes de tentar novamente."); return;
                }
                servico().solicitar(email);
                req.setAttribute("sucesso", GENERICA);
                exibir(req, resp, false, 202, null);
            } else {
                String senha = req.getParameter("senha");
                if (!PoliticaSenha.novaValida(senha)) {
                    exibir(req, resp, true, 400, "Use de 8 a 72 caracteres; acentos e emojis podem reduzir o limite máximo."); return;
                }
                if (!senha.equals(req.getParameter("confirmacaoSenha"))) {
                    exibir(req, resp, true, 400, "A confirmação da senha não confere."); return;
                }
                boolean alterou;
                if (servico != null) {
                    alterou = servico.redefinir(token, senha);
                } else {
                    alterou = RecuperacaoSenhaServico.formatoValido(token)
                            && new RecuperacaoSenhaDao().redefinir(RecuperacaoSenhaServico.hashToken(token),
                            org.mindrot.jbcrypt.BCrypt.hashpw(senha, org.mindrot.jbcrypt.BCrypt.gensalt()), java.time.Instant.now());
                }
                if (!alterou) {
                    req.setAttribute("tokenValido", false);
                    exibir(req, resp, true, 400, "Este link é inválido, expirou ou já foi utilizado. Solicite um novo link."); return;
                }
                req.getSession().invalidate();
                req.getSession(true).setAttribute("cadastroSucesso", "Senha alterada com sucesso. Entre com sua nova senha.");
                resp.sendRedirect(req.getContextPath() + "/Login.jsp");
            }
        } catch (SQLException | MessagingException | IllegalArgumentException | IllegalStateException | RejectedExecutionException e) {
            LOG.warning("Recuperação indisponível. Confira banco, executor gerenciado e configuração SMTP do servidor.");
            indisponivel(req, resp, redefinir);
        }
    }

    private void indisponivel(HttpServletRequest req, HttpServletResponse resp, boolean redefinir)
            throws ServletException, IOException {
        exibir(req, resp, redefinir, 503, "Não foi possível concluir a operação. Tente novamente mais tarde.");
    }

    private void exibir(HttpServletRequest req, HttpServletResponse resp, boolean redefinir, int status, String mensagem)
            throws ServletException, IOException {
        resp.setStatus(status);
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("Referrer-Policy", "no-referrer");
        req.setAttribute("csrfToken", CsrfToken.obter(req.getSession()));
        req.setAttribute("mensagem", mensagem);
        req.getRequestDispatcher(redefinir ? "/WEB-INF/usuario/RedefinirSenha.jsp"
                : "/WEB-INF/usuario/EsqueciSenha.jsp").forward(req, resp);
    }
}
