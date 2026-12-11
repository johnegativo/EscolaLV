<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Pedidos - Loja Virtual</title>
        <%@ include file="/WEB-INF/jspf/Estilos.jspf" %>
    </head>
    <body>
        <!-- HEADER DE NAVEGAÇÃO -->
        <c:set var="paginaAtual" value="pedidos" scope="request" />
        <jsp:include page="/Menu.jsp" />

        <!-- CONTAINER PRINCIPAL -->
        <main class="container main-container">

            <!-- CABEÇALHO DA PÁGINA -->
            <div class="page-header">
                <h1>Gerenciamento de Pedidos</h1>
                <p>Cadastre e gerencie os Pedidos</p>
            </div>

            <div class="surface form-container">
                <form name="cadastro" method="get" action="${pageContext.request.contextPath}${URL_BASE}/PedidoControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idPedidos" value="${idPedidos}">

                    <div class="form-grid">
                        <div class="form-group">
                            <label class="form-label" for="data">Data do Pedido:</label>
                            <input id="data" class="form-control" type="date" name="data" value="${data}" required/>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="valorTotal">Valor Total (R$):</label>
                            <input id="valorTotal" class="form-control" type="number" step="0.01" name="valorTotal" value="${valorTotal}"/>
                            <small>Será recalculado automaticamente ao adicionar itens ao pedido</small>
                        </div>

                        <!-- Dropdown de Status -->
                        <div class="form-group">
                            <label class="form-label" for="status">Status:</label>
                            <select id="status" class="form-select" name="status" required>
                                <option value="">Selecione um status</option>
                                <option value="Em processamento" ${status == 'Em processamento' ? 'selected' : ''}>Em processamento</option>
                                <option value="Aprovado" ${status == 'Aprovado' ? 'selected' : ''}>Aprovado</option>
                                <option value="Pago" ${status == 'Pago' ? 'selected' : ''}>Pago</option>
                                <option value="Pagamento pendente" ${status == 'Pagamento pendente' ? 'selected' : ''}>Pagamento pendente</option>
                                <option value="Enviado" ${status == 'Enviado' ? 'selected' : ''}>Enviado</option>
                                <option value="Entregue" ${status == 'Entregue' ? 'selected' : ''}>Entregue</option>
                                <option value="Cancelado" ${status == 'Cancelado' ? 'selected' : ''}>Cancelado</option>
                            </select>
                        </div>

                        <!-- Dropdown de Cliente -->
                        <div class="form-group">
                            <label class="form-label" for="clientesIdCliente">Cliente:</label>
                            <select id="clientesIdCliente" class="form-select" name="clientesIdCliente" required>
                                <option value="">Selecione um cliente</option>
                                <c:forEach var="cliente" items="${listaClientes}">
                                    <option value="${cliente.idCliente}"
                                            ${cliente.idCliente == clientesIdCliente ? 'selected' : ''}>
                                        ${cliente.nome}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <!-- Dropdown de Endereço -->
                        <div class="form-group">
                            <label class="form-label" for="enderecosIdEndereco">Endereço de Entrega:</label>
                            <select id="enderecosIdEndereco" class="form-select" name="enderecosIdEndereco" required>
                                <option value="">Selecione um endereço</option>
                                <c:forEach var="endereco" items="${listaEnderecos}">
                                    <option value="${endereco.idEndereco}"
                                            ${endereco.idEndereco == enderecosIdEndereco ? 'selected' : ''}>
                                        ${endereco.rua}, ${endereco.numero} - ${endereco.cidade}/${endereco.estado} (${endereco.nomeCliente})
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                    </div>
                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary" name="btnSalvar">Salvar</button>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}${URL_BASE}/PedidoControlador?opcao=cancelar">Cancelar</a>
                    </div>
                </form>
            </div>

            <c:if test="${not empty mensagem}">
                <div class="alert ${fn:contains(mensagem, 'ERRO') ? 'alert-danger' : 'alert-info'} mensagem-feedback" role="status"><c:out value="${mensagem}" /></div>
            </c:if>

            <!-- Tabela com Lista de Pedidos -->
            <section class="surface table-panel">
                <div class="table-heading"><h2>Registros cadastrados</h2></div>
                <div class="table-responsive" role="region" aria-label="Registros cadastrados" tabindex="0">
                    <table class="table table-striped table-hover align-middle mb-0">
                        <c:if test="${not empty listaPedidos}">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>DATA</th>
                                    <th>VALOR TOTAL</th>
                                    <th>STATUS</th>
                                    <th>CLIENTE</th>
                                    <th>ENDEREÇO DE ENTREGA</th>
                                    <th>ALTERAR</th>
                                    <th>EXCLUIR</th>
                                </tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:if test="${empty listaPedidos}">
                                <tr><td colspan="8" class="empty-state">Nenhum registro cadastrado.</td></tr>
                            </c:if>
                            <c:forEach var="pedido" items="${listaPedidos}">
                                <tr>
                                    <td>${pedido.idPedidos}</td>
                                    <td>${pedido.data}</td>
                                    <td>R$ ${pedido.valorTotal}</td>
                                    <td>${pedido.status}</td>
                                    <td>${pedido.nomeCliente}</td>
                                    <td>${pedido.enderecoResumo}</td>

                                    <!-- Botão Alterar -->
                                    <td>
                                        <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/PedidoControlador">
                                            <input type="hidden" name="idPedidos" value="${pedido.idPedidos}">
                                            <input type="hidden" name="data" value="${pedido.data}">
                                            <input type="hidden" name="valorTotal" value="${pedido.valorTotal}">
                                            <input type="hidden" name="status" value="${pedido.status}">
                                            <input type="hidden" name="clientesIdCliente" value="${pedido.clientesIdCliente}">
                                            <input type="hidden" name="enderecosIdEndereco" value="${pedido.enderecosIdEndereco}">
                                            <input type="hidden" name="opcao" value="enviarAlterar">
                                            <button type="submit" class="btn btn-warning btn-sm">Alterar</button>
                                        </form>
                                    </td>

                                    <!-- Botão Excluir -->
                                    <td>
                                        <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/PedidoControlador">
                                            <input type="hidden" name="idPedidos" value="${pedido.idPedidos}">
                                            <input type="hidden" name="data" value="${pedido.data}">
                                            <input type="hidden" name="valorTotal" value="${pedido.valorTotal}">
                                            <input type="hidden" name="status" value="${pedido.status}">
                                            <input type="hidden" name="clientesIdCliente" value="${pedido.clientesIdCliente}">
                                            <input type="hidden" name="enderecosIdEndereco" value="${pedido.enderecosIdEndereco}">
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