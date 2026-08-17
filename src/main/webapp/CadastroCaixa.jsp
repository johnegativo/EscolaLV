<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Caixa - Loja Virtual</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}${URL_BASE}/css/Estilo.css">
    </head>
    <body>

        <c:set var="paginaAtual" value="caixa" />
        <jsp:include page="/Menu.jsp" />

        <div class="container main-container">

            <div class="bg-white rounded-3 shadow p-4 mb-4 text-center">
                <h1 class="fw-bold h3">Caixa - Venda Rápida</h1>
                <c:if test="${estadoCaixa == 'vendendo'}">
                    <p class="text-muted mb-0">Venda #${pedidoAtual.idPedidos} - Total atual: R$ ${pedidoAtual.valorTotal}</p>
                </c:if>
            </div>

            <c:if test="${not empty mensagem}">
                <c:set var="tipoMensagem" value="${fn:contains(mensagem, 'ERRO') ? 'alert-danger' : 'alert-success'}" />
                <div class="alert ${tipoMensagem} mensagem-feedback" role="alert">${mensagem}</div>
            </c:if>

            <!-- Estado 1: abrir uma nova venda. -->
            <c:if test="${estadoCaixa == 'abrir'}">
                <div class="bg-white rounded-3 shadow p-4">
                    <form method="post" action="${pageContext.request.contextPath}${URL_BASE}/CaixaControlador">
                        <input type="hidden" name="opcao" value="abrirCaixa">

                        <div class="row g-3">
                            <div class="col-12 col-md-6">
                                <label class="form-label" for="cliente">Cliente:</label>
                                <select id="cliente" class="form-select" name="clientesIdCliente" required>
                                    <option value="">Selecione um cliente</option>
                                    <c:forEach var="cliente" items="${listaClientes}">
                                        <option value="${cliente.idCliente}">${cliente.nome}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-12 col-md-6">
                                <label class="form-label" for="data">Data:</label>
                                <input id="data" type="date" class="form-control" name="data" required/>
                            </div>
                        </div>

                        <div class="mt-4">
                            <button type="submit" class="btn btn-primary">Abrir caixa</button>
                        </div>
                    </form>
                </div>
            </c:if>

            <!-- Estado 2: incluir e revisar itens antes da finalização. -->
            <c:if test="${estadoCaixa == 'vendendo'}">
                <div class="bg-white rounded-3 shadow p-4">
                    <div class="row g-3">
                        <div class="col-12 col-md-4">
                            <label class="form-label">Cliente:</label>
                            <input type="text" class="form-control" value="${pedidoAtual.nomeCliente}" disabled/>
                        </div>
                        <div class="col-12 col-md-4">
                            <label class="form-label">Data:</label>
                            <input type="text" class="form-control" value="${pedidoAtual.data}" disabled/>
                        </div>
                        <div class="col-12 col-md-4">
                            <label class="form-label">Total da venda:</label>
                            <input type="text" class="form-control fw-bold" value="R$ ${pedidoAtual.valorTotal}" disabled/>
                        </div>
                    </div>

                    <div class="row g-4 mt-2">
                        <div class="col-12 col-lg-5">
                            <!-- Este formulário só pode adicionar um item. -->
                            <form method="post" action="${pageContext.request.contextPath}${URL_BASE}/CaixaControlador">
                                <input type="hidden" name="opcao" value="adicionarItem">
                                <input type="hidden" name="idPedidos" value="${pedidoAtual.idPedidos}">

                                <label class="form-label fw-bold" for="produto">Produtos disponíveis:</label>
                                <select id="produto" class="form-select" name="produtosIdProduto" size="8" required>
                                    <option value="" selected disabled>Selecione um produto</option>
                                    <c:forEach var="produto" items="${listaProdutos}">
                                        <option value="${produto.idProduto}">${produto.nome} — R$ ${produto.preco} (Estoque: ${produto.estoque})</option>
                                    </c:forEach>
                                </select>

                                <div class="row g-2 mt-2 align-items-end">
                                    <div class="col-4">
                                        <label class="form-label" for="quantidade">Quant.</label>
                                        <input id="quantidade" type="number" class="form-control" name="quantidade" value="1" min="1" required/>
                                    </div>
                                    <div class="col-8">
                                        <button type="submit" class="btn btn-primary w-100">Adicionar à venda</button>
                                    </div>
                                </div>
                            </form>
                        </div>

                        <div class="col-12 col-lg-7">
                            <label class="form-label fw-bold">Itens da venda:</label>
                            <div class="table-responsive border rounded">
                                <table class="table table-sm table-hover align-middle mb-0">
                                    <thead class="table-light">
                                        <tr>
                                            <th>Produto</th>
                                            <th class="text-center">Qtd.</th>
                                            <th class="text-end">Unitário</th>
                                            <th class="text-end">Subtotal</th>
                                            <th aria-label="Ação"></th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:choose>
                                            <c:when test="${empty listaItensVendidos}">
                                                <tr>
                                                    <td colspan="5" class="text-center text-muted py-4">Nenhum item adicionado ainda.</td>
                                                </tr>
                                            </c:when>
                                            <c:otherwise>
                                                <c:forEach var="item" items="${listaItensVendidos}">
                                                    <tr>
                                                        <td>${item.nomeProduto}</td>
                                                        <td class="text-center">${item.quantidade}</td>
                                                        <td class="text-end">R$ ${item.precoUnitario}</td>
                                                        <td class="text-end">R$ ${item.subtotal}</td>
                                                        <td class="text-end">
                                                            <!-- Este formulário remove somente a linha correspondente. -->
                                                            <form method="post" action="${pageContext.request.contextPath}${URL_BASE}/CaixaControlador" class="d-inline">
                                                                <input type="hidden" name="opcao" value="removerItem">
                                                                <input type="hidden" name="idPedidos" value="${pedidoAtual.idPedidos}">
                                                                <input type="hidden" name="idItensPedido" value="${item.idItensPedido}">
                                                                <button type="submit" class="btn btn-sm btn-outline-danger">Remover</button>
                                                            </form>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </c:otherwise>
                                        </c:choose>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>

                    <div class="mt-4 d-flex gap-2">
                        <!-- Finalizar e cancelar têm formulários próprios, sem os campos de produto. -->
                        <form method="post" action="${pageContext.request.contextPath}${URL_BASE}/CaixaControlador">
                            <input type="hidden" name="opcao" value="finalizarVenda">
                            <input type="hidden" name="idPedidos" value="${pedidoAtual.idPedidos}">
                            <button type="submit" class="btn btn-success" <c:if test="${empty listaItensVendidos}">disabled</c:if>>Finalizar venda</button>
                        </form>
                        <form method="post" action="${pageContext.request.contextPath}${URL_BASE}/CaixaControlador">
                            <input type="hidden" name="opcao" value="cancelarVenda">
                            <input type="hidden" name="idPedidos" value="${pedidoAtual.idPedidos}">
                            <button type="submit" class="btn btn-outline-secondary">Cancelar venda</button>
                        </form>
                    </div>
                </div>
            </c:if>

            <!-- Estado 3: a venda só chega aqui depois de Finalizar venda. -->
            <c:if test="${estadoCaixa == 'finalizada'}">
                <div class="bg-white rounded-3 shadow p-4">
                    <h4 class="fw-bold">Resumo da venda</h4>
                    <p class="mb-1"><strong>Pedido:</strong> #${pedidoFinal.idPedidos}</p>
                    <p class="mb-1"><strong>Cliente:</strong> ${pedidoFinal.nomeCliente}</p>
                    <p class="mb-1"><strong>Data:</strong> ${pedidoFinal.data}</p>
                    <p class="mb-3"><strong>Total:</strong> R$ ${pedidoFinal.valorTotal}</p>

                    <a href="${pageContext.request.contextPath}${URL_BASE}/CaixaControlador?opcao=novaVenda" class="btn btn-primary">Nova venda</a>
                </div>
            </c:if>

        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>
