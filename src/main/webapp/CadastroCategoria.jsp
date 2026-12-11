<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Categorias - Loja Virtual</title>
        <%@ include file="/WEB-INF/jspf/Estilos.jspf" %>
    </head>
    <body>
        <c:set var="paginaAtual" value="categorias" scope="request" />
        <jsp:include page="/Menu.jsp" />

        <div class="container main-container">
            <div class="page-header">
                <h1>Gerenciamento de Categorias</h1>
                <p class="text-muted mb-0">Cadastre e gerencie as Categorias</p>
            </div>

            <div class="surface form-container">
                <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/CategoriaControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idCategoria" value="${idCategoria}">

                    <div class="row g-3">
                        <div class="col-12">
                            <label class="form-label" for="nome">Nome da Categoria:</label>
                            <input id="nome" type="text" class="form-control" name="nome" value="${nome}" required/>
                        </div>
                        <div class="col-12">
                            <label class="form-label" for="descricao">Descrição:</label>
                            <textarea id="descricao" class="form-control" name="descricao" rows="3">${descricao}</textarea>
                        </div>
                    </div>

                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary">Salvar</button>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}${URL_BASE}/CategoriaControlador?opcao=cancelar">Cancelar</a>
                    </div>
                </form>
            </div>

            <c:if test="${not empty mensagem}">
                <c:set var="tipoMensagem" value="${fn:contains(mensagem, 'ERRO') ? 'alert-danger' : 'alert-success'}" />
                <div class="alert ${tipoMensagem} mensagem-feedback">${mensagem}</div>
            </c:if>

            <div class="surface table-panel">
                <div class="table-heading"><h2>Registros cadastrados</h2></div>
                <div class="table-responsive" role="region" aria-label="Registros cadastrados" tabindex="0">
                    <table class="table table-striped table-hover align-middle mb-0">
                        <c:if test="${not empty listaCategorias}">
                            <thead>
                                <tr><th>ID</th><th>NOME</th><th>DESCRIÇÃO</th><th>AÇÕES</th></tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:if test="${empty listaCategorias}">
                                <tr><td colspan="4" class="empty-state">Nenhum registro cadastrado.</td></tr>
                            </c:if>
                            <c:forEach var="categoria" items="${listaCategorias}">
                                <tr>
                                    <td>${categoria.idCategoria}</td>
                                    <td>${categoria.nome}</td>
                                    <td>${categoria.descricao}</td>
                                    <td>
                                        <div class="d-flex gap-1">
                                            <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/CategoriaControlador">
                                                <input type="hidden" name="idCategoria" value="${categoria.idCategoria}">
                                                <input type="hidden" name="nome" value="${categoria.nome}">
                                                <input type="hidden" name="descricao" value="${categoria.descricao}">
                                                <input type="hidden" name="opcao" value="enviarAlterar">
                                                <button type="submit" class="btn btn-warning btn-sm">Alterar</button>
                                            </form>
                                            <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/CategoriaControlador">
                                                <input type="hidden" name="idCategoria" value="${categoria.idCategoria}">
                                                <input type="hidden" name="nome" value="${categoria.nome}">
                                                <input type="hidden" name="descricao" value="${categoria.descricao}">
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