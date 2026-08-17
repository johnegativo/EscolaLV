<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Produtos - Loja Virtual</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}${URL_BASE}/css/Estilo.css">
    </head>
    <body>

        <c:set var="paginaAtual" value="produtos" />
        <jsp:include page="/Menu.jsp" />

        <div class="container main-container">

            <!-- CABEÇALHO DA PÁGINA -->
            <div class="bg-white rounded-3 shadow p-4 mb-4 text-center">
                <h1 class="fw-bold h3">Gerenciamento de Produtos</h1>
                <p class="text-muted mb-0">Cadastre e gerencie os Produtos</p>
            </div>

            <!-- FORMULÁRIO -->
            <div class="bg-white rounded-3 shadow p-4 mb-4">
                <form name="cadastro" method="get" action="${pageContext.request.contextPath}${URL_BASE}/ProdutoControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idProduto" value="${idProduto}">

                    <div class="row g-3">

                        <div class="col-12 col-md-6">
                            <label class="form-label">Nome do Produto:</label>
                            <input type="text" class="form-control" name="nome" value="${nome}" required/>
                        </div>

                        <div class="col-12 col-md-6">
                            <label class="form-label">Preço (R$):</label>
                            <input type="number" step="0.01" class="form-control" name="preco" value="${preco}" required/>
                        </div>

                        <div class="col-12">
                            <label class="form-label">Descrição:</label>
                            <textarea class="form-control" name="descricao" rows="3">${descricao}</textarea>
                        </div>

                        <div class="col-12 col-md-4">
                            <label class="form-label">Estoque (quantidade):</label>
                            <input type="number" class="form-control" name="estoque" value="${estoque}" required/>
                        </div>

                        <div class="col-12 col-md-4">
                            <label class="form-label">Peso (kg):</label>
                            <input type="number" step="0.01" class="form-control" name="peso" value="${peso}"/>
                        </div>

                        <div class="col-12 col-md-4">
                            <!-- espaço reservado, mantém o grid alinhado -->
                        </div>

                        <div class="col-12 col-md-6">
                            <label class="form-label">Categoria:</label>
                            <select class="form-select" name="categoriasIdCategoria" required>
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
                            <label class="form-label">Marca:</label>
                            <select class="form-select" name="marcasIdMarca" required>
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

                    <div class="mt-4 d-flex gap-2">
                        <button type="submit" name="btnSalvar" class="btn btn-primary">Salvar</button>
                        <button type="submit" name="btnCancelar" class="btn btn-outline-secondary"
                                formaction="${pageContext.request.contextPath}${URL_BASE}/ProdutoControlador?opcao=cancelar">
                            Cancelar
                        </button>
                    </div>

                </form>
            </div>

            <!-- MENSAGEM DE FEEDBACK -->
            <c:if test="${not empty mensagem}">
                <c:set var="tipoMensagem" value="${fn:contains(mensagem, 'ERRO') ? 'alert-danger' : 'alert-success'}" />
                <div class="alert ${tipoMensagem} mensagem-feedback">${mensagem}</div>
            </c:if>

            <!-- TABELA DE LISTAGEM -->
            <div class="bg-white rounded-3 shadow p-3">
                <div class="table-responsive">
                    <table class="table table-striped table-hover align-middle mb-0">
                        <c:if test="${not empty listaProdutos}">
                            <thead class="table-dark">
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

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>