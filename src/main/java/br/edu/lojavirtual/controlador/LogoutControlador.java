package br.edu.lojavirtual.controlador;

import br.edu.lojavirtual.servico.CsrfToken;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/LogoutControlador")
public class LogoutControlador extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!CsrfToken.valido(request)) {
            response.sendError(403, "O formulário expirou. Recarregue a página e tente novamente.");
            return;
        }
        request.getSession(false).invalidate();
        response.sendRedirect(request.getContextPath() + "/Login.jsp");
    }
}
