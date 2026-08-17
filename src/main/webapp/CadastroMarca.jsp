<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Marcas - Loja Virtual</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}${URL_BASE}/css/Estilo.css">
    </head>
    <body>
        <c:set var="paginaAtual" value="marcas" />
        <jsp:include page="/Menu.jsp" />

        <div class="container main-container">
            <div class="bg-white rounded-3 shadow p-4 mb-4 text-center">
                <h1 class="fw-bold h3">Gerenciamento de Marcas</h1>
                <p class="text-muted mb-0">Cadastre e gerencie as Marcas</p>
            </div>

            <div class="bg-white rounded-3 shadow p-4 mb-4">
                <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/MarcaControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idMarca" value="${idMarca}">

                    <div class="row g-3">
                        <div class="col-12 col-md-6">
                            <label class="form-label">Nome da Marca:</label>
                            <input type="text" class="form-control" name="nome" value="${nome}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label">País de Origem:</label>
                            <input type="text" class="form-control" name="paisOrigem" value="${paisOrigem}"/>
                        </div>
                        <div class="col-12">
                            <label class="form-label">Descrição:</label>
                            <textarea class="form-control" name="descricao" rows="3">${descricao}</textarea>
                        </div>
                    </div>

                    <div class="mt-4 d-flex gap-2">
                        <button type="submit" class="btn btn-primary">Salvar</button>
                        <button type="submit" class="btn btn-outline-secondary"
                                formaction="${pageContext.request.contextPath}${URL_BASE}/MarcaControlador?opcao=cancelar">
                            Cancelar
                        </button>
                    </div>
                </form>
            </div>

            <c:if test="${not empty mensagem}">
                <c:set var="tipoMensagem" value="${fn:contains(mensagem, 'ERRO') ? 'alert-danger' : 'alert-success'}" />
                <div class="alert ${tipoMensagem} mensagem-feedback">${mensagem}</div>
            </c:if>

            <div class="bg-white rounded-3 shadow p-3">
                <div class="table-responsive">
                    <table class="table table-striped table-hover align-middle mb-0">
                        <c:if test="${not empty listaMarcas}">
                            <thead class="table-dark">
                                <tr><th>ID</th><th>NOME</th><th>PAÍS</th><th>DESCRIÇÃO</th><th>AÇÕES</th></tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:forEach var="marca" items="${listaMarcas}">
                                <tr>
                                    <td>${marca.idMarca}</td>
                                    <td>${marca.nome}</td>
                                    <td>${marca.paisOrigem}</td>
                                    <td>${marca.descricao}</td>
                                    <td>
                                        <div class="d-flex gap-1">
                                            <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/MarcaControlador">
                                                <input type="hidden" name="idMarca" value="${marca.idMarca}">
                                                <input type="hidden" name="nome" value="${marca.nome}">
                                                <input type="hidden" name="paisOrigem" value="${marca.paisOrigem}">
                                                <input type="hidden" name="descricao" value="${marca.descricao}">
                                                <input type="hidden" name="opcao" value="enviarAlterar">
                                                <button type="submit" class="btn btn-warning btn-sm">Alterar</button>
                                            </form>
                                            <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/MarcaControlador">
                                                <input type="hidden" name="idMarca" value="${marca.idMarca}">
                                                <input type="hidden" name="nome" value="${marca.nome}">
                                                <input type="hidden" name="paisOrigem" value="${marca.paisOrigem}">
                                                <input type="hidden" name="descricao" value="${marca.descricao}">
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