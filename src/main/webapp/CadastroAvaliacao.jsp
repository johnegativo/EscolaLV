<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Avaliações - Loja Virtual</title>
        <%@ include file="/WEB-INF/jspf/Estilos.jspf" %>
    </head>
    <body>
        <!-- HEADER DE NAVEGAÇÃO -->
        <c:set var="paginaAtual" value="avaliacoes" scope="request" />
        <jsp:include page="/Menu.jsp" />

        <!-- CONTAINER PRINCIPAL -->
        <main class="container main-container">

            <!-- CABEÇALHO DA PÁGINA -->
            <div class="page-header">
                <h1>Gerenciamento de Avaliações</h1>
                <p>Avalie produtos. A nota média do produto é recalculada automaticamente a cada nova avaliação.</p>
            </div>

            <div class="surface form-container">
                <form name="cadastro" method="get" action="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idAvaliacao" value="${idAvaliacao}">

                    <!-- Dropdown de Nota (estrelas) -->
                    <div class="form-grid">
                        <div class="form-group">
                            <label class="form-label" for="nota">Nota:</label>
                            <select id="nota" class="form-select" name="nota" required>
                                <option value="">Selecione uma nota</option>
                                <option value="1" ${nota == 1 ? 'selected' : ''}>1 estrela</option>
                                <option value="2" ${nota == 2 ? 'selected' : ''}>2 estrelas</option>
                                <option value="3" ${nota == 3 ? 'selected' : ''}>3 estrelas</option>
                                <option value="4" ${nota == 4 ? 'selected' : ''}>4 estrelas</option>
                                <option value="5" ${nota == 5 ? 'selected' : ''}>5 estrelas</option>
                            </select>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="data">Data da Avaliação:</label>
                            <input id="data" class="form-control" type="date" name="data" value="${data}" required/>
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

                        <!-- Dropdown de Produto -->
                        <div class="form-group">
                            <label class="form-label" for="produtosIdProduto">Produto:</label>
                            <select id="produtosIdProduto" class="form-select" name="produtosIdProduto" required>
                                <option value="">Selecione um produto</option>
                                <c:forEach var="produto" items="${listaProdutos}">
                                    <option value="${produto.idProduto}"
                                            ${produto.idProduto == produtosIdProduto ? 'selected' : ''}>
                                        ${produto.nome}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="form-group form-group-wide">
                            <label class="form-label" for="comentario">Comentário:</label>
                            <textarea id="comentario" class="form-control" name="comentario" rows="3" maxlength="500"><c:out value="${comentario}" /></textarea>
                        </div>

                    </div>
                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary" name="btnSalvar">Salvar</button>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador?opcao=cancelar">Cancelar</a>
                    </div>
                </form>
            </div>

            <c:if test="${not empty mensagem}">
                <div class="alert ${fn:contains(mensagem, 'ERRO') ? 'alert-danger' : 'alert-info'} mensagem-feedback" role="status"><c:out value="${mensagem}" /></div>
            </c:if>

            <!-- Tabela com Lista de Avaliações -->
            <section class="surface table-panel">
                <div class="table-heading"><h2>Avaliações cadastradas</h2></div>
                <div class="table-responsive" role="region" aria-label="Registros cadastrados" tabindex="0">
                    <table class="table table-striped table-hover align-middle mb-0">
                        <c:if test="${not empty listaAvaliacoes}">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>NOTA</th>
                                    <th>COMENTÁRIO</th>
                                    <th>DATA</th>
                                    <th>CLIENTE</th>
                                    <th>PRODUTO</th>
                                    <th>ALTERAR</th>
                                    <th>EXCLUIR</th>
                                </tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:if test="${empty listaAvaliacoes}">
                                <tr><td colspan="8" class="empty-state">Nenhum registro cadastrado.</td></tr>
                            </c:if>
                            <c:forEach var="avaliacao" items="${listaAvaliacoes}">
                                <tr>
                                    <td>${avaliacao.idAvaliacao}</td>
                                    <td><span class="rating-badge" aria-label="${avaliacao.nota} de 5 estrelas">${avaliacao.nota} / 5</span></td>
                                    <td><c:out value="${avaliacao.comentario}" /></td>
                                    <td class="text-nowrap">${avaliacao.data}</td>
                                    <td><c:out value="${avaliacao.nomeCliente}" /></td>
                                    <td><c:out value="${avaliacao.nomeProduto}" /></td>

                                    <!-- Botão Alterar -->
                                    <td>
                                        <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador">
                                            <input type="hidden" name="idAvaliacao" value="${avaliacao.idAvaliacao}">
                                            <input type="hidden" name="nota" value="${avaliacao.nota}">
                                            <input type="hidden" name="comentario" value="${fn:escapeXml(avaliacao.comentario)}">
                                            <input type="hidden" name="data" value="${avaliacao.data}">
                                            <input type="hidden" name="clientesIdCliente" value="${avaliacao.clientesIdCliente}">
                                            <input type="hidden" name="produtosIdProduto" value="${avaliacao.produtosIdProduto}">
                                            <input type="hidden" name="opcao" value="enviarAlterar">
                                            <button type="submit" class="btn btn-warning btn-sm">Alterar</button>
                                        </form>
                                    </td>

                                    <!-- Botão Excluir -->
                                    <td>
                                        <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador">
                                            <input type="hidden" name="idAvaliacao" value="${avaliacao.idAvaliacao}">
                                            <input type="hidden" name="nota" value="${avaliacao.nota}">
                                            <input type="hidden" name="comentario" value="${fn:escapeXml(avaliacao.comentario)}">
                                            <input type="hidden" name="data" value="${avaliacao.data}">
                                            <input type="hidden" name="clientesIdCliente" value="${avaliacao.clientesIdCliente}">
                                            <input type="hidden" name="produtosIdProduto" value="${avaliacao.produtosIdProduto}">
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
