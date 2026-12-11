<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Itens de Pedido - Loja Virtual</title>
        <%@ include file="/WEB-INF/jspf/Estilos.jspf" %>
    </head>
    <body>
        <!-- HEADER DE NAVEGAÇÃO -->
        <c:set var="paginaAtual" value="itensPedido" scope="request" />
        <jsp:include page="/Menu.jsp" />

        <!-- CONTAINER PRINCIPAL -->
        <main class="container main-container">

            <!-- CABEÇALHO DA PÁGINA -->
            <div class="page-header">
                <h1>Gerenciamento de Itens de Pedido</h1>
                <p>Adicione produtos aos pedidos. Preço unitário e valor total são calculados automaticamente.</p>
            </div>

            <div class="surface form-container">
                <form name="cadastro" method="get" action="${pageContext.request.contextPath}${URL_BASE}/ItemPedidoControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idItensPedido" value="${idItensPedido}">

                    <div class="form-grid">
                        <div class="form-group">
                            <label class="form-label" for="quantidade">Quantidade:</label>
                            <input id="quantidade" class="form-control" type="number" min="1" name="quantidade" value="${quantidade}" required/>
                        </div>

                        <!-- Dropdown de Produto -->
                        <div class="form-group">
                            <label class="form-label" for="produtosIdProduto">Produto:</label>
                            <select id="produtosIdProduto" class="form-select" name="produtosIdProduto" required>
                                <option value="">Selecione um produto</option>
                                <c:forEach var="produto" items="${listaProdutos}">
                                    <option value="${produto.idProduto}"
                                            ${produto.idProduto == produtosIdProduto ? 'selected' : ''}>
                                        ${produto.nome} (R$ ${produto.preco} - Estoque: ${produto.estoque})
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <!-- Dropdown de Pedido -->
                        <div class="form-group">
                            <label class="form-label" for="pedidosIdPedidos">Pedido:</label>
                            <select id="pedidosIdPedidos" class="form-select" name="pedidosIdPedidos" required>
                                <option value="">Selecione um pedido</option>
                                <c:forEach var="pedido" items="${listaPedidos}">
                                    <option value="${pedido.idPedidos}"
                                            ${pedido.idPedidos == pedidosIdPedidos ? 'selected' : ''}>
                                        Pedido #${pedido.idPedidos} - ${pedido.nomeCliente} (${pedido.data})
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                    </div>
                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary" name="btnSalvar">Salvar</button>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}${URL_BASE}/ItemPedidoControlador?opcao=cancelar">Cancelar</a>
                    </div>
                </form>
            </div>

            <c:if test="${not empty mensagem}">
                <div class="alert ${fn:contains(mensagem, 'ERRO') ? 'alert-danger' : 'alert-info'} mensagem-feedback" role="status"><c:out value="${mensagem}" /></div>
            </c:if>

            <!-- Tabela com Lista de Itens de Pedido -->
            <section class="surface table-panel">
                <div class="table-heading"><h2>Registros cadastrados</h2></div>
                <div class="table-responsive" role="region" aria-label="Registros cadastrados" tabindex="0">
                    <table class="table table-striped table-hover align-middle mb-0">
                        <c:if test="${not empty listaItensPedido}">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>PRODUTO</th>
                                    <th>QUANTIDADE</th>
                                    <th>PREÇO UNITÁRIO</th>
                                    <th>SUBTOTAL</th>
                                    <th>PEDIDO</th>
                                    <th>ALTERAR</th>
                                    <th>EXCLUIR</th>
                                </tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:if test="${empty listaItensPedido}">
                                <tr><td colspan="8" class="empty-state">Nenhum registro cadastrado.</td></tr>
                            </c:if>
                            <c:forEach var="item" items="${listaItensPedido}">
                                <tr>
                                    <td>${item.idItensPedido}</td>
                                    <td>${item.nomeProduto}</td>
                                    <td>${item.quantidade}</td>
                                    <td>R$ ${item.precoUnitario}</td>
                                    <td>R$ ${item.subtotal}</td>
                                    <td>#${item.pedidosIdPedidos}</td>

                                    <!-- Botão Alterar -->
                                    <td>
                                        <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/ItemPedidoControlador">
                                            <input type="hidden" name="idItensPedido" value="${item.idItensPedido}">
                                            <input type="hidden" name="quantidade" value="${item.quantidade}">
                                            <input type="hidden" name="produtosIdProduto" value="${item.produtosIdProduto}">
                                            <input type="hidden" name="pedidosIdPedidos" value="${item.pedidosIdPedidos}">
                                            <input type="hidden" name="opcao" value="enviarAlterar">
                                            <button type="submit" class="btn btn-warning btn-sm">Alterar</button>
                                        </form>
                                    </td>

                                    <!-- Botão Excluir -->
                                    <td>
                                        <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/ItemPedidoControlador">
                                            <input type="hidden" name="idItensPedido" value="${item.idItensPedido}">
                                            <input type="hidden" name="quantidade" value="${item.quantidade}">
                                            <input type="hidden" name="produtosIdProduto" value="${item.produtosIdProduto}">
                                            <input type="hidden" name="pedidosIdPedidos" value="${item.pedidosIdPedidos}">
                                            <input type="hidden" name="opcao" value="enviarExcluir">
                                            <button type="submit" class="btn btn-danger btn-sm">Excluir</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </section>
        </main>
        <script src="${pageContext.request.contextPath}${URL_BASE}/vendor/bootstrap/bootstrap.bundle.min.js"></script>
    </body>
</html>