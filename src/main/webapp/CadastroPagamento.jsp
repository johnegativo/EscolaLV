<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Pagamentos - Loja Virtual</title>
        <%@ include file="/WEB-INF/jspf/Estilos.jspf" %>
    </head>
    <body>
        <!-- HEADER DE NAVEGAÇÃO -->
        <c:set var="paginaAtual" value="pagamentos" scope="request" />
        <jsp:include page="/Menu.jsp" />

        <!-- CONTAINER PRINCIPAL -->
        <main class="container main-container">

            <!-- CABEÇALHO DA PÁGINA -->
            <div class="page-header">
                <h1>Gerenciamento de Pagamentos</h1>
                <p>O valor do pagamento é calculado automaticamente a partir do total do pedido</p>
            </div>

            <div class="surface form-container">
                <form name="cadastro" method="get" action="${pageContext.request.contextPath}${URL_BASE}/PagamentoControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idPagamento" value="${idPagamento}">

                    <!-- Dropdown de Método -->
                    <div class="form-grid">
                        <div class="form-group">
                            <label class="form-label" for="metodo">Método de Pagamento:</label>
                            <select id="metodo" class="form-select" name="metodo" required>
                                <option value="">Selecione um método</option>
                                <option value="PIX" ${metodo == 'PIX' ? 'selected' : ''}>PIX</option>
                                <option value="Cartão de Crédito" ${metodo == 'Cartão de Crédito' ? 'selected' : ''}>Cartão de Crédito</option>
                                <option value="Boleto" ${metodo == 'Boleto' ? 'selected' : ''}>Boleto</option>
                                <option value="Transferência" ${metodo == 'Transferência' ? 'selected' : ''}>Transferência</option>
                            </select>
                        </div>

                        <!-- Dropdown de Status -->
                        <div class="form-group">
                            <label class="form-label" for="status">Status:</label>
                            <select id="status" class="form-select" name="status" required>
                                <option value="">Selecione um status</option>
                                <option value="Pendente" ${status == 'Pendente' ? 'selected' : ''}>Pendente</option>
                                <option value="Aprovado" ${status == 'Aprovado' ? 'selected' : ''}>Aprovado</option>
                                <option value="Cancelado" ${status == 'Cancelado' ? 'selected' : ''}>Cancelado</option>
                            </select>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="data">Data do Pagamento:</label>
                            <input id="data" class="form-control" type="date" name="data" value="${data}" required/>
                        </div>

                        <!-- Dropdown de Pedido -->
                        <div class="form-group">
                            <label class="form-label" for="pedidosIdPedidos">Pedido:</label>
                            <select id="pedidosIdPedidos" class="form-select" name="pedidosIdPedidos" required>
                                <option value="">Selecione um pedido</option>
                                <c:forEach var="pedido" items="${listaPedidos}">
                                    <option value="${pedido.idPedidos}"
                                            ${pedido.idPedidos == pedidosIdPedidos ? 'selected' : ''}>
                                        Pedido #${pedido.idPedidos} - ${pedido.nomeCliente} (R$ ${pedido.valorTotal})
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                    </div>
                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary" name="btnSalvar">Salvar</button>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}${URL_BASE}/PagamentoControlador?opcao=cancelar">Cancelar</a>
                    </div>
                </form>
            </div>

            <c:if test="${not empty mensagem}">
                <div class="alert ${fn:contains(mensagem, 'ERRO') ? 'alert-danger' : 'alert-info'} mensagem-feedback" role="status"><c:out value="${mensagem}" /></div>
            </c:if>

            <!-- Tabela com Lista de Pagamentos -->
            <section class="surface table-panel">
                <div class="table-heading"><h2>Registros cadastrados</h2></div>
                <div class="table-responsive" role="region" aria-label="Registros cadastrados" tabindex="0">
                    <table class="table table-striped table-hover align-middle mb-0">
                        <c:if test="${not empty listaPagamentos}">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>MÉTODO</th>
                                    <th>VALOR</th>
                                    <th>STATUS</th>
                                    <th>DATA</th>
                                    <th>CLIENTE</th>
                                    <th>ALTERAR</th>
                                    <th>EXCLUIR</th>
                                </tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:if test="${empty listaPagamentos}">
                                <tr><td colspan="8" class="empty-state">Nenhum registro cadastrado.</td></tr>
                            </c:if>
                            <c:forEach var="pagamento" items="${listaPagamentos}">
                                <tr>
                                    <td>${pagamento.idPagamento}</td>
                                    <td>${pagamento.metodo}</td>
                                    <td>R$ ${pagamento.valor}</td>
                                    <td>${pagamento.status}</td>
                                    <td>${pagamento.data}</td>
                                    <td>${pagamento.nomeClientePedido}</td>

                                    <!-- Botão Alterar -->
                                    <td>
                                        <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/PagamentoControlador">
                                            <input type="hidden" name="idPagamento" value="${pagamento.idPagamento}">
                                            <input type="hidden" name="metodo" value="${pagamento.metodo}">
                                            <input type="hidden" name="status" value="${pagamento.status}">
                                            <input type="hidden" name="data" value="${pagamento.data}">
                                            <input type="hidden" name="pedidosIdPedidos" value="${pagamento.pedidosIdPedidos}">
                                            <input type="hidden" name="opcao" value="enviarAlterar">
                                            <button type="submit" class="btn btn-warning btn-sm">Alterar</button>
                                        </form>
                                    </td>

                                    <!-- Botão Excluir -->
                                    <td>
                                        <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/PagamentoControlador">
                                            <input type="hidden" name="idPagamento" value="${pagamento.idPagamento}">
                                            <input type="hidden" name="metodo" value="${pagamento.metodo}">
                                            <input type="hidden" name="status" value="${pagamento.status}">
                                            <input type="hidden" name="data" value="${pagamento.data}">
                                            <input type="hidden" name="pedidosIdPedidos" value="${pagamento.pedidosIdPedidos}">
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