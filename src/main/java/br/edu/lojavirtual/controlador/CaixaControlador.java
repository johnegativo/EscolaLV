package br.edu.lojavirtual.controlador;

import br.edu.lojavirtual.modelo.dao.ClienteDao;
import br.edu.lojavirtual.modelo.dao.EnderecoDao;
import br.edu.lojavirtual.modelo.dao.ItemPedidoDao;
import br.edu.lojavirtual.modelo.dao.PedidoDao;
import br.edu.lojavirtual.modelo.dao.ProdutoDao;
import br.edu.lojavirtual.modelo.entidade.Endereco;
import br.edu.lojavirtual.modelo.entidade.ItemPedido;
import br.edu.lojavirtual.modelo.entidade.Pedido;
import br.edu.lojavirtual.servico.WebConstante;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Controla o fluxo da venda rápida. Uma venda permanece em processamento
 * enquanto o operador adiciona ou remove itens e só é aprovada ao clicar em
 * "Finalizar venda".
 */
@WebServlet(WebConstante.BASE_PATH + "/CaixaControlador")
public class CaixaControlador extends HttpServlet {

    private static final String STATUS_EM_PROCESSAMENTO = "Em processamento";
    private static final String STATUS_APROVADO = "Aprovado";
    private static final String STATUS_CANCELADO = "Cancelado";

    private final PedidoDao pedidoDao = new PedidoDao();
    private final ItemPedidoDao itemPedidoDao = new ItemPedidoDao();
    private final ProdutoDao produtoDao = new ProdutoDao();
    private final ClienteDao clienteDao = new ClienteDao();
    private final EnderecoDao enderecoDao = new EnderecoDao();

    /** Exibe somente telas; operações de escrita são recebidas por POST. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String opcao = request.getParameter("opcao");
        if (opcao == null || opcao.isBlank() || "novaVenda".equals(opcao)) {
            abrirTelaInicial(request, response);
            return;
        }

        request.setAttribute("mensagem", "ERRO: Use os botões do caixa para realizar esta operação.");
        abrirTelaInicial(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String opcao = request.getParameter("opcao");

        if (opcao == null || opcao.isBlank()) {
            request.setAttribute("mensagem", "ERRO: Não foi possível identificar a operação do caixa.");
            abrirTelaInicial(request, response);
            return;
        }

        switch (opcao) {
            case "abrirCaixa":
                abrirCaixa(request, response);
                break;
            case "adicionarItem":
            case "vender": // Mantém compatibilidade com o nome usado na tela anterior.
                adicionarItem(request, response);
                break;
            case "removerItem":
                removerItem(request, response);
                break;
            case "finalizarVenda":
                finalizarVenda(request, response);
                break;
            case "cancelarVenda":
                cancelarVenda(request, response);
                break;
            default:
                request.setAttribute("mensagem", "ERRO: Operação de caixa inválida.");
                abrirTelaInicial(request, response);
        }
    }

    /** Estado inicial: selecionar cliente e data. */
    private void abrirTelaInicial(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("estadoCaixa", "abrir");
        request.setAttribute("listaClientes", clienteDao.buscarTodosClientes());
        forwardParaPagina(request, response);
    }

    /** Cria o pedido que receberá os itens da venda. */
    private void abrirCaixa(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int idCliente = lerInteiroObrigatorio(request, "clientesIdCliente", "Selecione um cliente.");
            String data = lerDataObrigatoria(request);
            Endereco endereco = enderecoDao.buscarPrimeiroEnderecoPorCliente(idCliente);

            if (endereco == null) {
                throw new IllegalArgumentException("Este cliente não possui endereço cadastrado.");
            }

            Pedido pedido = new Pedido();
            pedido.setData(data);
            pedido.setValorTotal(0.0);
            pedido.setStatus(STATUS_EM_PROCESSAMENTO);
            pedido.setClientesIdCliente(idCliente);
            pedido.setEnderecosIdEndereco(endereco.getIdEndereco());
            int idPedidoCriado = pedidoDao.salvarERetornarId(pedido);
            Pedido pedidoCriado = pedidoDao.buscarPedidoPorId(idPedidoCriado);
            if (pedidoCriado == null) {
                throw new RuntimeException("O pedido criado não pôde ser recuperado.");
            }

            exibirTelaVendendo(request, response, pedidoCriado,
                    "Caixa aberto. Adicione os itens desejados à venda.");
        } catch (IllegalArgumentException e) {
            request.setAttribute("mensagem", "ERRO: " + e.getMessage());
            abrirTelaInicial(request, response);
        } catch (RuntimeException e) {
            System.err.println("Erro ao abrir caixa: " + e.getMessage());
            request.setAttribute("mensagem", "ERRO: Não foi possível abrir o caixa.");
            abrirTelaInicial(request, response);
        }
    }

    /** Inclui somente um item e permanece no estado de venda em andamento. */
    private void adicionarItem(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer idPedido = null;
        try {
            idPedido = lerIdPedido(request);
            buscarPedidoEmProcessamento(idPedido);
            int idProduto = lerInteiroObrigatorio(request, "produtosIdProduto", "Selecione um produto.");
            int quantidade = lerInteiroObrigatorio(request, "quantidade", "Informe uma quantidade válida.");

            if (quantidade <= 0) {
                throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
            }
            if (produtoDao.buscarProdutoPorId(idProduto) == null) {
                throw new IllegalArgumentException("O produto selecionado não existe mais.");
            }

            ItemPedido item = new ItemPedido();
            item.setQuantidade(quantidade);
            item.setProdutosIdProduto(idProduto);
            item.setPedidosIdPedidos(idPedido);
            itemPedidoDao.salvar(item);

            Pedido pedidoAtual = pedidoDao.buscarPedidoPorId(idPedido);
            exibirTelaVendendo(request, response, pedidoAtual, "Item adicionado à venda com sucesso.");
        } catch (IllegalArgumentException e) {
            exibirErroDaVenda(request, response, idPedido, e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Erro ao adicionar item: " + e.getMessage());
            exibirErroDaVenda(request, response, idPedido,
                    "Não foi possível adicionar o item. Verifique o estoque disponível.");
        }
    }

    /** Remove apenas o item que pertence à venda em andamento. */
    private void removerItem(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer idPedido = null;
        try {
            idPedido = lerIdPedido(request);
            buscarPedidoEmProcessamento(idPedido);
            int idItem = lerInteiroObrigatorio(request, "idItensPedido", "Selecione o item que deseja remover.");
            ItemPedido item = itemPedidoDao.buscarItemPedidoPorId(idItem);

            if (item == null || !idPedido.equals(item.getPedidosIdPedidos())) {
                throw new IllegalArgumentException("O item selecionado não pertence a esta venda.");
            }
            if (!itemPedidoDao.excluir(item)) {
                throw new RuntimeException("O item não pôde ser removido.");
            }

            Pedido pedidoAtual = pedidoDao.buscarPedidoPorId(idPedido);
            exibirTelaVendendo(request, response, pedidoAtual, "Item removido da venda.");
        } catch (IllegalArgumentException e) {
            exibirErroDaVenda(request, response, idPedido, e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Erro ao remover item: " + e.getMessage());
            exibirErroDaVenda(request, response, idPedido, "Não foi possível remover o item.");
        }
    }

    /** Aprova a venda somente quando ela já tem pelo menos um item. */
    private void finalizarVenda(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer idPedido = null;
        try {
            idPedido = lerIdPedido(request);
            Pedido pedido = buscarPedidoEmProcessamento(idPedido);
            List<ItemPedido> itens = itemPedidoDao.buscarItensPorPedido(idPedido);

            if (itens.isEmpty()) {
                throw new IllegalArgumentException("Adicione pelo menos um item antes de finalizar a venda.");
            }

            pedido.setStatus(STATUS_APROVADO);
            pedidoDao.alterar(pedido);

            request.setAttribute("estadoCaixa", "finalizada");
            request.setAttribute("mensagem", "Venda finalizada com sucesso.");
            request.setAttribute("pedidoFinal", pedido);
            forwardParaPagina(request, response);
        } catch (IllegalArgumentException e) {
            exibirErroDaVenda(request, response, idPedido, e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Erro ao finalizar venda: " + e.getMessage());
            exibirErroDaVenda(request, response, idPedido, "Não foi possível finalizar a venda.");
        }
    }

    /** Cancela a venda aberta e devolve o operador à tela inicial. */
    private void cancelarVenda(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer idPedido = null;
        try {
            idPedido = lerIdPedido(request);
            Pedido pedido = buscarPedidoEmProcessamento(idPedido);
            List<ItemPedido> itens = itemPedidoDao.buscarItensPorPedido(idPedido);

            if (itens.isEmpty()) {
                if (!pedidoDao.excluir(pedido)) {
                    throw new RuntimeException("A venda vazia não pôde ser cancelada.");
                }
            } else {
                pedido.setStatus(STATUS_CANCELADO);
                pedidoDao.alterar(pedido);
            }

            request.setAttribute("mensagem", "Venda cancelada.");
            abrirTelaInicial(request, response);
        } catch (IllegalArgumentException e) {
            exibirErroDaVenda(request, response, idPedido, e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Erro ao cancelar venda: " + e.getMessage());
            exibirErroDaVenda(request, response, idPedido, "Não foi possível cancelar a venda.");
        }
    }

    private void exibirTelaVendendo(HttpServletRequest request, HttpServletResponse response,
            Pedido pedido, String mensagem) throws ServletException, IOException {

        if (pedido == null) {
            request.setAttribute("mensagem", "ERRO: A venda não foi encontrada.");
            abrirTelaInicial(request, response);
            return;
        }

        request.setAttribute("estadoCaixa", "vendendo");
        request.setAttribute("mensagem", mensagem);
        request.setAttribute("pedidoAtual", pedido);
        request.setAttribute("listaProdutos", produtoDao.buscarTodosProdutos());
        request.setAttribute("listaItensVendidos", itemPedidoDao.buscarItensPorPedido(pedido.getIdPedidos()));
        forwardParaPagina(request, response);
    }

    private int lerIdPedido(HttpServletRequest request) {
        return lerInteiroObrigatorio(request, "idPedidos", "A venda não foi identificada.");
    }

    private int lerInteiroObrigatorio(HttpServletRequest request, String parametro, String mensagemErro) {
        String valor = request.getParameter(parametro);
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensagemErro);
        }

        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensagemErro);
        }
    }

    private String lerDataObrigatoria(HttpServletRequest request) {
        String data = request.getParameter("data");
        if (data == null || data.isBlank()) {
            throw new IllegalArgumentException("Informe a data da venda.");
        }

        try {
            return LocalDate.parse(data).toString();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Informe uma data válida.");
        }
    }

    private Pedido buscarPedidoEmProcessamento(int idPedido) {
        Pedido pedido = pedidoDao.buscarPedidoPorId(idPedido);
        if (pedido == null) {
            throw new IllegalArgumentException("A venda não foi encontrada.");
        }
        if (!STATUS_EM_PROCESSAMENTO.equals(pedido.getStatus())) {
            throw new IllegalArgumentException("Esta venda já foi encerrada e não pode ser alterada.");
        }
        return pedido;
    }

    private void exibirErroDaVenda(HttpServletRequest request, HttpServletResponse response,
            Integer idPedido, String mensagem) throws ServletException, IOException {

        if (idPedido != null) {
            Pedido pedido = pedidoDao.buscarPedidoPorId(idPedido);
            if (pedido != null && STATUS_EM_PROCESSAMENTO.equals(pedido.getStatus())) {
                exibirTelaVendendo(request, response, pedido, "ERRO: " + mensagem);
                return;
            }
        }

        request.setAttribute("mensagem", "ERRO: " + mensagem);
        abrirTelaInicial(request, response);
    }

    private void forwardParaPagina(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        RequestDispatcher dispatcher = request.getRequestDispatcher("/CadastroCaixa.jsp");
        dispatcher.forward(request, response);
    }
}
