package br.edu.lojavirtual.controlador;

import br.edu.lojavirtual.modelo.dao.AvaliacaoDao;
import br.edu.lojavirtual.modelo.dao.ClienteDao;
import br.edu.lojavirtual.modelo.dao.ProdutoDao;
import br.edu.lojavirtual.modelo.entidade.Avaliacao;
import br.edu.lojavirtual.modelo.entidade.Cliente;
import br.edu.lojavirtual.modelo.entidade.Produto;
import br.edu.lojavirtual.servico.WebConstante;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(WebConstante.BASE_PATH + "/AvaliacaoControlador")
public class AvaliacaoControlador extends HttpServlet {

    private Avaliacao objAvaliacao = new Avaliacao();
    private AvaliacaoDao objAvaliacaoDao = new AvaliacaoDao();

    // DAOs auxiliares - usados só para alimentar os dropdowns
    private ClienteDao objClienteDao = new ClienteDao();
    private ProdutoDao objProdutoDao = new ProdutoDao();

    private String idAvaliacao = "";
    private String nota = "";
    private String comentario = "";
    private String data = "";
    private String clientesIdCliente = "";
    private String produtosIdProduto = "";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String opcao = request.getParameter("opcao");

            if (opcao == null || opcao.isEmpty()) {
                opcao = "cadastrar";
                encaminharParaPagina(request, response);
                return;
            }

            idAvaliacao = request.getParameter("idAvaliacao");
            nota = request.getParameter("nota");
            comentario = request.getParameter("comentario");
            data = request.getParameter("data");
            clientesIdCliente = request.getParameter("clientesIdCliente");
            produtosIdProduto = request.getParameter("produtosIdProduto");

            switch (opcao) {
                case "cadastrar":
                    cadastrar(request, response);
                    break;
                case "enviarAlterar":
                    enviarAlterar(request, response);
                    break;
                case "confirmarAlterar":
                    confirmarAlterar(request, response);
                    break;
                case "enviarExcluir":
                    enviarExcluir(request, response);
                    break;
                case "confirmarExcluir":
                    confirmarExcluir(request, response);
                    break;
                case "cancelar":
                    cancelar(request, response);
                    break;
                default:
                    encaminharParaPagina(request, response);
            }

        } catch (NumberFormatException e) {
            response.getWriter().println("Erro: Parâmetro inválido - " + e.getMessage());
        } catch (IllegalArgumentException e) {
            response.getWriter().println("Erro: " + e.getMessage());
        }
    }

    /**
     * CADASTRAR - Insere nova avaliação
     * ATENÇÃO: após salvar, a nota_media do produto é recalculada
     * automaticamente pela trigger tri_nota_media_produto
     */
    protected void cadastrar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            objAvaliacao.setNota(Integer.valueOf(nota));
            objAvaliacao.setComentario(comentario);
            objAvaliacao.setData(data);
            objAvaliacao.setClientesIdCliente(Integer.valueOf(clientesIdCliente));
            objAvaliacao.setProdutosIdProduto(Integer.valueOf(produtosIdProduto));

            objAvaliacaoDao.salvar(objAvaliacao);

            request.setAttribute("mensagem", "Avaliação cadastrada com sucesso! A nota média do produto foi atualizada automaticamente.");

        } catch (RuntimeException e) {
            System.err.println("Erro ao cadastrar avaliacao: " + e.getMessage());
            request.setAttribute("mensagem", "ERRO: Não foi possível cadastrar a avaliação.");
        }

        encaminharParaPagina(request, response);
    }

    protected void enviarAlterar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("idAvaliacao", idAvaliacao);
        request.setAttribute("nota", nota);
        request.setAttribute("comentario", comentario);
        request.setAttribute("data", data);
        request.setAttribute("clientesIdCliente", clientesIdCliente);
        request.setAttribute("produtosIdProduto", produtosIdProduto);
        request.setAttribute("opcao", "confirmarAlterar");
        request.setAttribute("mensagem", "Edite os dados e clique em Salvar");

        encaminharParaPagina(request, response);
    }

    /**
     * CONFIRMAR ALTERAR
     * ATENÇÃO: a nota_media do produto NÃO é recalculada neste caso
     * (a trigger só existe para INSERT, não para UPDATE)
     */
    protected void confirmarAlterar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        objAvaliacao.setIdAvaliacao(Integer.valueOf(idAvaliacao));
        objAvaliacao.setNota(Integer.valueOf(nota));
        objAvaliacao.setComentario(comentario);
        objAvaliacao.setData(data);
        objAvaliacao.setClientesIdCliente(Integer.valueOf(clientesIdCliente));
        objAvaliacao.setProdutosIdProduto(Integer.valueOf(produtosIdProduto));

        objAvaliacaoDao.alterar(objAvaliacao);

        request.setAttribute("mensagem", "Avaliação alterada com sucesso! (nota média do produto não é recalculada automaticamente em alterações)");
        cancelar(request, response);
    }

    protected void enviarExcluir(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("idAvaliacao", idAvaliacao);
        request.setAttribute("nota", nota);
        request.setAttribute("comentario", comentario);
        request.setAttribute("data", data);
        request.setAttribute("clientesIdCliente", clientesIdCliente);
        request.setAttribute("produtosIdProduto", produtosIdProduto);
        request.setAttribute("opcao", "confirmarExcluir");
        request.setAttribute("mensagem", "Confirme os dados e clique em Salvar para excluir");

        encaminharParaPagina(request, response);
    }

    protected void confirmarExcluir(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            objAvaliacao.setIdAvaliacao(Integer.valueOf(idAvaliacao));

            boolean excluido = objAvaliacaoDao.excluir(objAvaliacao);

            if (excluido) {
                request.setAttribute("mensagem", "Avaliação excluída com sucesso!");
            } else {
                request.setAttribute("mensagem", "ERRO: Não foi possível excluir esta avaliação.");
            }

        } catch (Exception e) {
            System.err.println("Erro ao excluir avaliacao: " + e.getMessage());
            request.setAttribute("mensagem", "ERRO: Esta avaliação não pode ser excluída.");
        }

        request.setAttribute("idAvaliacao", 0);
        request.setAttribute("opcao", "cadastrar");
        request.setAttribute("nota", "");
        request.setAttribute("comentario", "");
        request.setAttribute("data", "");
        request.setAttribute("clientesIdCliente", "");
        request.setAttribute("produtosIdProduto", "");

        encaminharParaPagina(request, response);
    }

    protected void cancelar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("idAvaliacao", 0);
        request.setAttribute("opcao", "cadastrar");
        request.setAttribute("nota", "");
        request.setAttribute("comentario", "");
        request.setAttribute("data", "");
        request.setAttribute("clientesIdCliente", "");
        request.setAttribute("produtosIdProduto", "");
        request.setAttribute("mensagem", "");

        encaminharParaPagina(request, response);
    }

    protected void encaminharParaPagina(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Avaliacao> listaAvaliacoes = objAvaliacaoDao.buscarTodasAvaliacoes();
        request.setAttribute("listaAvaliacoes", listaAvaliacoes);

        List<Cliente> listaClientes = objClienteDao.buscarTodosClientes();
        request.setAttribute("listaClientes", listaClientes);

        List<Produto> listaProdutos = objProdutoDao.buscarTodosProdutos();
        request.setAttribute("listaProdutos", listaProdutos);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/CadastroAvaliacao.jsp");
        dispatcher.forward(request, response);
    }
}