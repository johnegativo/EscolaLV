<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Produtos - Loja Virtual</title>

        <%@ include file="/WEB-INF/jspf/Estilos.jspf" %>
    </head>
    <body>

        <c:set var="paginaAtual" value="produtos" scope="request" />
        <jsp:include page="/Menu.jsp" />

        <div class="container main-container">

            <!-- CABEÇALHO DA PÁGINA -->
            <div class="page-header">
                <h1>Gerenciamento de Produtos</h1>
                <p class="text-muted mb-0">Cadastre e gerencie os Produtos</p>
            </div>

            <!-- FORMULÁRIO -->
            <div class="surface form-container">
                <form name="cadastro" method="get" action="${pageContext.request.contextPath}${URL_BASE}/ProdutoControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idProduto" value="${idProduto}">

                    <div class="row g-3">

                        <div class="col-12 col-md-6">
                            <label class="form-label" for="nome">Nome do Produto:</label>
                            <input id="nome" type="text" class="form-control" name="nome" value="${nome}" required/>
                        </div>

                        <div class="col-12 col-md-6">
                            <label class="form-label" for="preco">Preço (R$):</label>
                            <input id="preco" type="number" step="0.01" class="form-control" name="preco" value="${preco}" required/>
                        </div>

                        <div class="col-12">
                            <label class="form-label" for="descricao">Descrição:</label>
                            <textarea id="descricao" class="form-control" name="descricao" rows="3">${descricao}</textarea>
                        </div>

                        <div class="col-12 col-md-4">
                            <label class="form-label" for="estoque">Estoque (quantidade):</label>
                            <input id="estoque" type="number" class="form-control" name="estoque" value="${estoque}" required/>
                        </div>

                        <div class="col-12 col-md-4">
                            <label class="form-label" for="peso">Peso (kg):</label>
                            <input id="peso" type="number" step="0.01" class="form-control" name="peso" value="${peso}"/>
                        </div>

                        <div class="col-12 col-md-4">
                            <!-- espaço reservado, mantém o grid alinhado -->
                        </div>

                        <div class="col-12 col-md-6">
                            <label class="form-label" for="categoriasIdCategoria">Categoria:</label>
                            <select id="categoriasIdCategoria" class="form-select" name="categoriasIdCategoria" required>
                                <option value="">Selecione uma categoria</option>
                                <c:forEach var="categoria" items="${listaCategorias}">
                                    <option value="${categoria.idCategoria}"
                                            ${categoria.idCategoria == categoriasIdCategoria ? 'selected' : ''}>
                                        ${categoria.nome}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="col-12 col-md-6">
                            <label class="form-label" for="marcasIdMarca">Marca:</label>
                            <select id="marcasIdMarca" class="form-select" name="marcasIdMarca" required>
                                <option value="">Selecione uma marca</option>
                                <c:forEach var="marca" items="${listaMarcas}">
                                    <option value="${marca.idMarca}"
                                            ${marca.idMarca == marcasIdMarca ? 'selected' : ''}>
                                        ${marca.nome}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                    </div>

                    <div class="form-actions">
                        <button type="submit" name="btnSalvar" class="btn btn-primary">Salvar</button>
                        <a class="btn btn-outline-secondary"
                           href="${pageContext.request.contextPath}${URL_BASE}/ProdutoControlador?opcao=cancelar">
                            Cancelar
                        </a>
                    </div>

                </form>
            </div>

            <!-- MENSAGEM DE FEEDBACK -->
            <c:if test="${not empty mensagem}">
                <c:set var="tipoMensagem" value="${fn:contains(mensagem, 'ERRO') ? 'alert-danger' : 'alert-success'}" />
                <div class="alert ${tipoMensagem} mensagem-feedback">${mensagem}</div>
            </c:if>

            <!-- TABELA DE LISTAGEM -->
            <div class="surface table-panel">
                <div class="table-heading"><h2>Registros cadastrados</h2></div>
                <div class="table-responsive" role="region" aria-label="Registros cadastrados" tabindex="0">
                    <table class="table table-striped table-hover align-middle mb-0">
                        <c:if test="${not empty listaProdutos}">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>NOME</th>
                                    <th>PREÇO</th>
                                    <th>ESTOQUE</th>
                                    <th>CATEGORIA</th>
                                    <th>MARCA</th>
                                    <th>NOTA MÉDIA</th>
                                    <th>AÇÕES</th>
                                </tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:if test="${empty listaProdutos}">
                                <tr><td colspan="8" class="empty-state">Nenhum registro cadastrado.</td></tr>
                            </c:if>
                            <c:forEach var="produto" items="${listaProdutos}">
                                <tr>
                                    <td>${produto.idProduto}</td>
                                    <td>${produto.nome}</td>
                                    <td>R$ ${produto.preco}</td>
                                    <td>${produto.estoque}</td>
                                    <td>${produto.nomeCategoria}</td>
                                    <td>${produto.nomeMarca}</td>
                                    <td>${produto.notaMedia}</td>
                                    <td>
                                        <div class="d-flex gap-1">
                                            <!-- Botão Alterar -->
                                            <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/ProdutoControlador">
                                                <input type="hidden" name="idProduto" value="${produto.idProduto}">
                                                <input type="hidden" name="nome" value="${produto.nome}">
                                                <input type="hidden" name="descricao" value="${produto.descricao}">
                                                <input type="hidden" name="preco" value="${produto.preco}">
                                                <input type="hidden" name="estoque" value="${produto.estoque}">
                                                <input type="hidden" name="peso" value="${produto.peso}">
                                                <input type="hidden" name="categoriasIdCategoria" value="${produto.categoriasIdCategoria}">
                                                <input type="hidden" name="marcasIdMarca" value="${produto.marcasIdMarca}">
                                                <input type="hidden" name="opcao" value="enviarAlterar">
                                                <button type="submit" class="btn btn-warning btn-sm">Alterar</button>
                                            </form>

                                            <!-- Botão Excluir -->
                                            <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/ProdutoControlador">
                                                <input type="hidden" name="idProduto" value="${produto.idProduto}">
                                                <input type="hidden" name="nome" value="${produto.nome}">
                                                <input type="hidden" name="descricao" value="${produto.descricao}">
                                                <input type="hidden" name="preco" value="${produto.preco}">
                                                <input type="hidden" name="estoque" value="${produto.estoque}">
                                                <input type="hidden" name="peso" value="${produto.peso}">
                                                <input type="hidden" name="categoriasIdCategoria" value="${produto.categoriasIdCategoria}">
                                                <input type="hidden" name="marcasIdMarca" value="${produto.marcasIdMarca}">
                                                <input type="hidden" name="opcao" value="enviarExcluir">
                                                <button type="submit" class="btn btn-danger btn-sm">Excluir</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>

        </div>

        <script src="${pageContext.request.contextPath}${URL_BASE}/vendor/bootstrap/bootstrap.bundle.min.js"></script>
    </body>
</html>
