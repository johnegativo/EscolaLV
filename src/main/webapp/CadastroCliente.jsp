<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Clientes - Loja Virtual</title>
        <%@ include file="/WEB-INF/jspf/Estilos.jspf" %>
    </head>
    <body>
        <c:set var="paginaAtual" value="clientes" scope="request" />
        <jsp:include page="/Menu.jsp" />

        <div class="container main-container">
            <div class="page-header">
                <h1>Gerenciamento de Clientes</h1>
                <p class="text-muted mb-0">Cadastre e gerencie os Clientes</p>
            </div>

            <div class="surface form-container">
                <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/ClienteControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idCliente" value="${idCliente}">

                    <div class="row g-3">
                        <div class="col-12 col-md-6">
                            <label class="form-label" for="nome">Nome:</label>
                            <input id="nome" type="text" class="form-control" name="nome" value="${nome}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label" for="email">E-mail:</label>
                            <input id="email" type="email" class="form-control" name="email" value="${email}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label" for="senha">Senha:</label>
                            <input id="senha" type="password" class="form-control" name="senha" value="${senha}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label" for="cpfCnpj">CPF/CNPJ:</label>
                            <input id="cpfCnpj" type="text" class="form-control" name="cpfCnpj" value="${cpfCnpj}" required/>
                        </div>
                        <div class="col-12 col-md-6">
                            <label class="form-label" for="telefone">Telefone:</label>
                            <input id="telefone" type="text" class="form-control" name="telefone" value="${telefone}"/>
                        </div>
                        <div class="col-12 col-md-3">
                            <label class="form-label" for="dataCadastro">Data de Cadastro:</label>
                            <input id="dataCadastro" type="date" class="form-control" name="dataCadastro" value="${dataCadastro}"/>
                        </div>
                        <div class="col-12 col-md-3">
                            <label class="form-label" for="dataNascimento">Data de Nascimento:</label>
                            <input id="dataNascimento" type="date" class="form-control" name="dataNascimento" value="${dataNascimento}"/>
                        </div>
                    </div>

                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary">Salvar</button>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}${URL_BASE}/ClienteControlador?opcao=cancelar">Cancelar</a>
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
                        <c:if test="${not empty listaClientes}">
                            <thead>
                                <tr><th>ID</th><th>NOME</th><th>EMAIL</th><th>CPF/CNPJ</th><th>TELEFONE</th><th>NASCIMENTO</th><th>AÇÕES</th></tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:if test="${empty listaClientes}">
                                <tr><td colspan="7" class="empty-state">Nenhum registro cadastrado.</td></tr>
                            </c:if>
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
        <script src="${pageContext.request.contextPath}${URL_BASE}/vendor/bootstrap/bootstrap.bundle.min.js"></script>
    </body>
</html>