<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Clientes - Loja Virtual</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}${URL_BASE}/css/Estilo.css">
    </head>
    <body>
        <c:set var="paginaAtual" value="clientes" />
        <jsp:include page="/Menu.jsp" />

        <div class="container main-container">
            <div class="bg-white rounded-3 shadow p-4 mb-4 text-center">
                <h1 class="fw-bold h3">Gerenciamento de Clientes</h1>
                <p class="text-muted mb-0">Cadastre e gerencie os Clientes</p>
            </div>

            <div class="bg-white rounded-3 shadow p-4 mb-4">
                <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/ClienteControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idCliente" value="${idCliente}">

                    <div class="row g-3">
                        <div class="col-12 col-md-6">
                            <label class="form-label">Nome:</label>
                            <input type="text" class="form-control" name="nome" value="${nome}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label">E-mail:</label>
                            <input type="email" class="form-control" name="email" value="${email}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label">Senha:</label>
                            <input type="password" class="form-control" name="senha" value="${senha}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label">CPF/CNPJ:</label>
                            <input type="text" class="form-control" name="cpfCnpj" value="${cpfCnpj}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label">Telefone:</label>
                            <input type="text" class="form-control" name="telefone" value="${telefone}"/>
                        </div>
                        <div class="col-12 col-md-3">
                            <label class="form-label">Data de Cadastro:</label>
                            <input type="date" class="form-control" name="dataCadastro" value="${dataCadastro}"/>
                        </div>
                        <div class="col-12 col-md-3">
                            <label class="form-label">Data de Nascimento:</label>
                            <input type="date" class="form-control" name="dataNascimento" value="${dataNascimento}"/>
                        </div>
                    </div>

                    <div class="mt-4 d-flex gap-2">
                        <button type="submit" class="btn btn-primary">Salvar</button>
                        <button type="submit" class="btn btn-outline-secondary"
                                formaction="${pageContext.request.contextPath}${URL_BASE}/ClienteControlador?opcao=cancelar">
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
                        <c:if test="${not empty listaClientes}">
                            <thead class="table-dark">
                                <tr><th>ID</th><th>NOME</th><th>EMAIL</th><th>CPF/CNPJ</th><th>TELEFONE</th><th>NASCIMENTO</th><th>AÇÕES</th></tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:forEach var="cliente" items="${listaClientes}">
                                <tr>
                                    <td>${cliente.idCliente}</td>
                                    <td>${cliente.nome}</td>
                                    <td>${cliente.email}</td>
                                    <td>${cliente.cpfCnpj}</td>
                                    <td>${cliente.telefone}</td>
                                    <td>${cliente.dataNascimento}</td>
                                    <td>
                                        <div class="d-flex gap-1">
                                            <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/ClienteControlador">
                                                <input type="hidden" name="idCliente" value="${cliente.idCliente}">
                                                <input type="hidden" name="nome" value="${cliente.nome}">
                                                <input type="hidden" name="email" value="${cliente.email}">
                                                <input type="hidden" name="senha" value="${cliente.senha}">
                                                <input type="hidden" name="cpfCnpj" value="${cliente.cpfCnpj}">
                                                <input type="hidden" name="telefone" value="${cliente.telefone}">
                                                <input type="hidden" name="dataCadastro" value="${cliente.dataCadastro}">
                                                <input type="hidden" name="dataNascimento" value="${cliente.dataNascimento}">
                                                <input type="hidden" name="opcao" value="enviarAlterar">
                                                <button type="submit" class="btn btn-warning btn-sm">Alterar</button>
                                            </form>
                                            <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/ClienteControlador">
                                                <input type="hidden" name="idCliente" value="${cliente.idCliente}">
                                                <input type="hidden" name="nome" value="${cliente.nome}">
                                                <input type="hidden" name="email" value="${cliente.email}">
                                                <input type="hidden" name="senha" value="${cliente.senha}">
                                                <input type="hidden" name="cpfCnpj" value="${cliente.cpfCnpj}">
                                                <input type="hidden" name="telefone" value="${cliente.telefone}">
                                                <input type="hidden" name="dataCadastro" value="${cliente.dataCadastro}">
                                                <input type="hidden" name="dataNascimento" value="${cliente.dataNascimento}">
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