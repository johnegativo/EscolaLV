<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Fornecedores - Loja Virtual</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}${URL_BASE}/css/Estilo.css">
    </head>
    <body>
        <c:set var="paginaAtual" value="fornecedores" />
        <jsp:include page="/Menu.jsp" />

        <div class="container main-container">
            <div class="bg-white rounded-3 shadow p-4 mb-4 text-center">
                <h1 class="fw-bold h3">Gerenciamento de Fornecedores</h1>
                <p class="text-muted mb-0">Cadastre e gerencie os Fornecedores</p>
            </div>

            <div class="bg-white rounded-3 shadow p-4 mb-4">
                <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/FornecedorControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idFornecedor" value="${idFornecedor}">

                    <div class="row g-3">
                        <div class="col-12 col-md-6">
                            <label class="form-label">Nome:</label>
                            <input type="text" class="form-control" name="nome" value="${nome}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label">CNPJ:</label>
                            <input type="text" class="form-control" name="cnpj" value="${cnpj}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label">Telefone:</label>
                            <input type="text" class="form-control" name="telefone" value="${telefone}"/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label">E-mail:</label>
                            <input type="email" class="form-control" name="email" value="${email}"/>
                        </div>
                        <div class="col-12">
                            <label class="form-label">Endereço:</label>
                            <input type="text" class="form-control" name="endereco" value="${endereco}"/>
                        </div>
                    </div>

                    <div class="mt-4 d-flex gap-2">
                        <button type="submit" class="btn btn-primary">Salvar</button>
                        <button type="submit" class="btn btn-outline-secondary"
                                formaction="${pageContext.request.contextPath}${URL_BASE}/FornecedorControlador?opcao=cancelar">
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
                        <c:if test="${not empty listaFornecedores}">
                            <thead class="table-dark">
                                <tr><th>ID</th><th>NOME</th><th>CNPJ</th><th>TELEFONE</th><th>EMAIL</th><th>ENDEREÇO</th><th>AÇÕES</th></tr>
                            </thead>
                        </c:if>
                        <tbody>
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
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>