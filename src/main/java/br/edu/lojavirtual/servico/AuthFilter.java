package br.edu.lojavirtual.servico;

import br.edu.lojavirtual.modelo.dao.UsuarioDao;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;
import java.sql.SQLException;

/** Bloqueia por padrao inclusive acesso direto a JSPs e controladores. */
@WebFilter(urlPatterns = "/*")
public class AuthFilter implements Filter {
    private static final Set<String> PUBLICOS = Set.of(
            "/Login.jsp", "/CadastroUsuario.jsp", "/LoginControlador", "/LogoutControlador",
            "/EsqueciSenha.jsp", "/RedefinirSenha.jsp", "/RecuperacaoSenhaControlador");
    private final UsuarioDao usuarios;

    public AuthFilter() { this(new UsuarioDao()); }
    public AuthFilter(UsuarioDao usuarios) { this.usuarios = usuarios; }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
        boolean estatico = (path.startsWith("/css/") || path.startsWith("/vendor/"))
                && (path.endsWith(".css") || path.endsWith(".js"));
        resp.setHeader("X-Content-Type-Options", "nosniff");
        if (estatico && ("GET".equals(req.getMethod()) || "HEAD".equals(req.getMethod()))) {
            chain.doFilter(request, response);
            return;
        }
        resp.setHeader("Cache-Control", "no-store");
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("usuarioId") instanceof Integer id) {
            try {
                if (!(session.getAttribute("versaoSessao") instanceof Long versao)
                        || usuarios.buscarVersaoSessao(id) != versao) {
                    session.invalidate();
                    session = null;
                }
            } catch (SQLException e) {
                resp.sendError(503, "Não foi possível verificar a sessão. Tente novamente.");
                return;
            }
        }
        if (PUBLICOS.contains(path)) {
            chain.doFilter(request, response);
            return;
        }
        if (session == null || !(session.getAttribute("usuarioId") instanceof Integer id) || id <= 0) {
            resp.sendRedirect(req.getContextPath() + "/Login.jsp");
            return;
        }
        CsrfToken.obter(session);
        chain.doFilter(request, response);
    }
}
