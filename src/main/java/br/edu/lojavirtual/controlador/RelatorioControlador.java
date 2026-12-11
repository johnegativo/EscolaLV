package br.edu.lojavirtual.controlador;

import br.edu.lojavirtual.relatorio.DefinicaoRelatorio;
import br.edu.lojavirtual.relatorio.ServicoRelatorio;
import br.edu.lojavirtual.servico.WebConstante;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(WebConstante.BASE_PATH + "/RelatorioControlador")
public class RelatorioControlador extends HttpServlet {
    private final ServicoRelatorio servico = new ServicoRelatorio();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String codigo = req.getParameter("relatorio"), formato = req.getParameter("formato");
        if (codigo == null || formato == null) { req.setAttribute("relatorios", DefinicaoRelatorio.values()); req.getRequestDispatcher("/Relatorios.jsp").forward(req, resp); return; }
        try {
            DefinicaoRelatorio relatorio = DefinicaoRelatorio.valueOf(codigo);
            String arquivo = relatorio.name().toLowerCase();
            if ("pdf".equals(formato)) { resp.setContentType("application/pdf"); resp.setHeader("Content-Disposition", "attachment; filename="+arquivo+".pdf"); servico.exportarPdf(relatorio, resp.getOutputStream()); }
            else if ("xlsx".equals(formato)) { resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"); resp.setHeader("Content-Disposition", "attachment; filename="+arquivo+".xlsx"); servico.exportarExcel(relatorio, resp.getOutputStream()); }
            else resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formato inválido.");
        } catch (IllegalArgumentException e) { resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Relatório inválido ou formato não suportado."); }
          catch (Exception e) { throw new ServletException("Não foi possível gerar o relatório.", e); }
    }
}
