package br.edu.lojavirtual.controlador;

import br.edu.lojavirtual.modelo.dao.UsuarioDao;
import br.edu.lojavirtual.modelo.entidade.Usuario;
import br.edu.lojavirtual.servico.CsrfToken;
import br.edu.lojavirtual.servico.PoliticaSenha;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet(urlPatterns = {"/LoginControlador", "/Login.jsp", "/CadastroUsuario.jsp"})
public class LoginControlador extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(LoginControlador.class.getName());
    private static final Pattern NOME = Pattern.compile("[\\p{L}\\p{N}_.-]{3,255}");
    private static final Pattern EMAIL = Pattern.compile("[^\\s@<>]+@[^\\s@<>]+\\.[^\\s@<>]+");
    private static final String HASH_FICTICIO = BCrypt.hashpw("conta-inexistente", BCrypt.gensalt());
    private final UsuarioDao usuarioDao;

    public LoginControlador() {
        this(new UsuarioDao());
    }

    public LoginControlador(UsuarioDao usuarioDao) {
        this.usuarioDao = Objects.requireNonNull(usuarioDao);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (autenticado(request)) {
            response.sendRedirect(request.getContextPath() + "/Index.jsp");
            return;
        }
        boolean cadastro = "/CadastroUsuario.jsp".equals(request.getServletPath());
        HttpSession session = request.getSession();
        if (!cadastro) {
            synchronized (session) {
                request.setAttribute("sucesso", session.getAttribute("cadastroSucesso"));
                session.removeAttribute("cadastroSucesso");
            }
        }
        exibir(request, response, cadastro, HttpServletResponse.SC_OK, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        if (autenticado(request)) {
            response.sendRedirect(request.getContextPath() + "/Index.jsp");
            return;
        }
        String opcao = request.getParameter("opcao");
        if (!"cadastrar".equals(opcao) && !"login".equals(opcao)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Operação inválida.");
            return;
        }
        boolean cadastro = "cadastrar".equals(opcao);
        if (!CsrfToken.valido(request)) {
            exibir(request, response, cadastro, HttpServletResponse.SC_FORBIDDEN,
                    "O formulário expirou. Tente novamente.");
            return;
        }
        try {
            if (cadastro) {
                cadastrar(request, response);
            } else {
                login(request, response);
            }
        } catch (SQLException e) {
            // Nao inclui parametros ou mensagens SQL, que podem conter dados do formulario.
            LOG.log(Level.WARNING, "Falha na autenticação: SQLState={0}, código={1}",
                    new Object[]{e.getSQLState(), e.getErrorCode()});
            boolean duplicado = cadastro && (e.getErrorCode() == 1062 || "23505".equals(e.getSQLState()));
            exibir(request, response, cadastro,
                    duplicado ? HttpServletResponse.SC_CONFLICT : HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    duplicado ? "Nome de usuário ou e-mail já cadastrado."
                            : "Não foi possível concluir a operação. Tente novamente mais tarde.");
        }
    }

    private void cadastrar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String nome = texto(request, "nomeUsuario");
        String email = texto(request, "email").toLowerCase(Locale.ROOT);
        String senha = request.getParameter("senha");
        String confirmacao = request.getParameter("confirmacaoSenha");
        request.setAttribute("nomeUsuario", nome);
        request.setAttribute("email", email);

        String erro = null;
        if (!NOME.matcher(nome).matches()) {
            erro = "Use de 3 a 255 letras, números, pontos, hífens ou sublinhados no nome de usuário.";
        } else if (email.length() > 255 || !EMAIL.matcher(email).matches()) {
            erro = "Informe um e-mail válido com até 255 caracteres.";
        } else if (!PoliticaSenha.novaValida(senha)) {
            erro = "Use uma senha com pelo menos 8 caracteres e até 72 caracteres simples; acentos e emojis podem reduzir o limite.";
        } else if (!senha.equals(confirmacao)) {
            erro = "A confirmação da senha não confere.";
        }
        if (erro != null) {
            exibir(request, response, true, HttpServletResponse.SC_BAD_REQUEST, erro);
            return;
        }

        Usuario usuario = new Usuario(null, nome, BCrypt.hashpw(senha, BCrypt.gensalt()), email);
        usuarioDao.cadastrar(usuario);
        request.getSession().setAttribute("cadastroSucesso", "Conta criada com sucesso. Entre para continuar.");
        response.sendRedirect(request.getContextPath() + "/Login.jsp");
    }

    private void login(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String nome = texto(request, "nomeUsuario");
        String senha = request.getParameter("senha");
        request.setAttribute("nomeUsuario", nome);
        if (nome.isEmpty() || nome.length() > 255 || !PoliticaSenha.compativel(senha)) {
            exibir(request, response, false, HttpServletResponse.SC_UNAUTHORIZED, "Usuário ou senha inválidos.");
            return;
        }
        Usuario usuario = usuarioDao.buscarPorNomeUsuario(nome);
        boolean confere;
        try {
            confere = BCrypt.checkpw(senha, usuario == null ? HASH_FICTICIO : usuario.getSenhaHash());
        } catch (IllegalArgumentException e) {
            LOG.warning("Hash de senha inválido no banco de dados.");
            confere = false;
        }
        if (usuario == null || !confere) {
            exibir(request, response, false, HttpServletResponse.SC_UNAUTHORIZED, "Usuário ou senha inválidos.");
            return;
        }
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute("usuarioId", usuario.getId());
        session.setAttribute("usuarioNome", usuario.getNomeUsuario());
        session.setAttribute("versaoSessao", usuario.getVersaoSessao());
        CsrfToken.renovar(session);
        response.sendRedirect(request.getContextPath() + "/Index.jsp");
    }

    private static String texto(HttpServletRequest request, String parametro) {
        String valor = request.getParameter(parametro);
        return valor == null ? "" : valor.strip();
    }

    private static boolean autenticado(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("usuarioId") instanceof Integer id && id > 0;
    }

    private void exibir(HttpServletRequest request, HttpServletResponse response, boolean cadastro,
            int status, String mensagem) throws ServletException, IOException {
        response.setStatus(status);
        response.setHeader("Cache-Control", "no-store");
        request.setAttribute("csrfToken", CsrfToken.obter(request.getSession()));
        request.setAttribute("mensagem", mensagem);
        request.getRequestDispatcher(cadastro ? "/WEB-INF/usuario/CadastroUsuario.jsp"
                : "/WEB-INF/usuario/Login.jsp").forward(request, response);
    }
}
