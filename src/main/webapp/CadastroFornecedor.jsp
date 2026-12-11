<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Fornecedores - Loja Virtual</title>
        <%@ include file="/WEB-INF/jspf/Estilos.jspf" %>
    </head>
    <body>
        <c:set var="paginaAtual" value="fornecedores" scope="request" />
        <jsp:include page="/Menu.jsp" />

        <div class="container main-container">
            <div class="page-header">
                <h1>Gerenciamento de Fornecedores</h1>
                <p class="text-muted mb-0">Cadastre e gerencie os Fornecedores</p>
            </div>

            <div class="surface form-container">
                <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/FornecedorControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idFornecedor" value="${idFornecedor}">

                    <div class="row g-3">
                        <div class="col-12 col-md-6">
                            <label class="form-label" for="nome">Nome:</label>
                            <input id="nome" type="text" class="form-control" name="nome" value="${nome}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label" for="cnpj">CNPJ:</label>
                            <input id="cnpj" type="text" class="form-control" name="cnpj" value="${cnpj}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label" for="telefone">Telefone:</label>
                            <input id="telefone" type="text" class="form-control" name="telefone" value="${telefone}"/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label" for="email">E-mail:</label>
                            <input id="email" type="email" class="form-control" name="email" value="${email}"/>
                        </div>
                        <div class="col-12">
                            <label class="form-label" for="endereco">Endereço:</label>
                            <input id="endereco" type="text" class="form-control" name="endereco" value="${endereco}"/>
                        </div>
                    </div>

                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary">Salvar</button>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}${URL_BASE}/FornecedorControlador?opcao=cancelar">Cancelar</a>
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
                        <c:if test="${not empty listaFornecedores}">
                            <thead>
                                <tr><th>ID</th><th>NOME</th><th>CNPJ</th><th>TELEFONE</th><th>EMAIL</th><th>ENDEREÇO</th><th>AÇÕES</th></tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:if test="${empty listaFornecedores}">
                                <tr><td colspan="7" class="empty-state">Nenhum registro cadastrado.</td></tr>
                            </c:if>
                            <c:forEach var="fornecedor" items="${listaFornecedores}">
                                <tr>
                                    <td>${fornecedor.idFornecedor}</td>
                                    <td>${fornecedor.nome}</td>
                                    <td>${fornecedor.cnpj}</td>
                                    <td>${fornecedor.telefone}</td>
                                    <td>${fornecedor.email}</td>
                                    <td>${fornecedor.endereco}</td>
                                    <td>
                                        <div class="d-flex gap-1">
                                            <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/FornecedorControlador">
                                                <input type="hidden" name="idFornecedor" value="${fornecedor.idFornecedor}">
                                                <input type="hidden" name="nome" value="${fornecedor.nome}">
                                                <input type="hidden" name="cnpj" value="${fornecedor.cnpj}">
                                                <input type="hidden" name="telefone" value="${fornecedor.telefone}">
                                                <input type="hidden" name="email" value="${fornecedor.email}">
                                                <input type="hidden" name="endereco" value="${fornecedor.endereco}">
                                                <input type="hidden" name="opcao" value="enviarAlterar">
                                                <button type="submit" class="btn btn-warning btn-sm">Alterar</button>
                                            </form>
                                            <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/FornecedorControlador">
                                                <input type="hidden" name="idFornecedor" value="${fornecedor.idFornecedor}">
                                                <input type="hidden" name="nome" value="${fornecedor.nome}">
                                                <input type="hidden" name="cnpj" value="${fornecedor.cnpj}">
                                                <input type="hidden" name="telefone" value="${fornecedor.telefone}">
                                                <input type="hidden" name="email" value="${fornecedor.email}">
                                                <input type="hidden" name="endereco" value="${fornecedor.endereco}">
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