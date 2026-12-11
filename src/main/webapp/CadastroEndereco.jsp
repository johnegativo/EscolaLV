<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Endereços - Loja Virtual</title>
        <%@ include file="/WEB-INF/jspf/Estilos.jspf" %>
    </head>
    <body>
        <!-- HEADER DE NAVEGAÇÃO -->
        <c:set var="paginaAtual" value="enderecos" scope="request" />
        <jsp:include page="/Menu.jsp" />

        <!-- CONTAINER PRINCIPAL -->
        <main class="container main-container">

            <!-- CABEÇALHO DA PÁGINA -->
            <div class="page-header">
                <h1>Gerenciamento de Endereços</h1>
                <p>Cadastre e gerencie os Endereços dos Clientes</p>
            </div>

            <div class="surface form-container">
                <form name="cadastro" method="get" action="${pageContext.request.contextPath}${URL_BASE}/EnderecoControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idEndereco" value="${idEndereco}">

                    <div class="form-grid">
                        <div class="form-group">
                            <label class="form-label" for="cep">CEP:</label>
                            <input id="cep" class="form-control" type="text" name="cep" value="${cep}" required/>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="rua">Rua:</label>
                            <input id="rua" class="form-control" type="text" name="rua" value="${rua}" required/>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="numero">Número:</label>
                            <input id="numero" class="form-control" type="text" name="numero" value="${numero}" required/>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="bairro">Bairro:</label>
                            <input id="bairro" class="form-control" type="text" name="bairro" value="${bairro}" required/>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="cidade">Cidade:</label>
                            <input id="cidade" class="form-control" type="text" name="cidade" value="${cidade}" required/>
                        </div>

                        <div class="form-group">
                            <label class="form-label" for="estado">Estado (UF):</label>
                            <input id="estado" class="form-control" type="text" name="estado" value="${estado}" maxlength="2" required/>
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

                    </div>
                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary" name="btnSalvar">Salvar</button>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}${URL_BASE}/EnderecoControlador?opcao=cancelar">Cancelar</a>
                    </div>
                </form>
            </div>

            <c:if test="${not empty mensagem}">
                <div class="alert ${fn:contains(mensagem, 'ERRO') ? 'alert-danger' : 'alert-info'} mensagem-feedback" role="status"><c:out value="${mensagem}" /></div>
            </c:if>

            <!-- Tabela com Lista de Endereços -->
            <section class="surface table-panel">
                <div class="table-heading"><h2>Registros cadastrados</h2></div>
                <div class="table-responsive" role="region" aria-label="Registros cadastrados" tabindex="0">
                    <table class="table table-striped table-hover align-middle mb-0">
                        <c:if test="${not empty listaEnderecos}">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>CEP</th>
                                    <th>RUA</th>
                                    <th>NÚMERO</th>
                                    <th>BAIRRO</th>
                                    <th>CIDADE</th>
                                    <th>UF</th>
                                    <th>CLIENTE</th>
                                    <th>ALTERAR</th>
                                    <th>EXCLUIR</th>
                                </tr>
                            </thead>
                        </c:if>
                        <tbody>
                            <c:if test="${empty listaEnderecos}">
                                <tr><td colspan="10" class="empty-state">Nenhum registro cadastrado.</td></tr>
                            </c:if>
                            <c:forEach var="endereco" items="${listaEnderecos}">
                                <tr>
                                    <td>${endereco.idEndereco}</td>
                                    <td>${endereco.cep}</td>
                                    <td>${endereco.rua}</td>
                                    <td>${endereco.numero}</td>
                                    <td>${endereco.bairro}</td>
                                    <td>${endereco.cidade}</td>
                                    <td>${endereco.estado}</td>
                                    <td>${endereco.nomeCliente}</td>

                                    <!-- Botão Alterar -->
                                    <td>
                                        <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/EnderecoControlador">
                                            <input type="hidden" name="idEndereco" value="${endereco.idEndereco}">
                                            <input type="hidden" name="cep" value="${endereco.cep}">
                                            <input type="hidden" name="rua" value="${endereco.rua}">
                                            <input type="hidden" name="numero" value="${endereco.numero}">
                                            <input type="hidden" name="bairro" value="${endereco.bairro}">
                                            <input type="hidden" name="cidade" value="${endereco.cidade}">
                                            <input type="hidden" name="estado" value="${endereco.estado}">
                                            <input type="hidden" name="clientesIdCliente" value="${endereco.clientesIdCliente}">
                                            <input type="hidden" name="opcao" value="enviarAlterar">
                                            <button type="submit" class="btn btn-warning btn-sm">Alterar</button>
                                        </form>
                                    </td>

                                    <!-- Botão Excluir -->
                                    <td>
                                        <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/EnderecoControlador">
                                            <input type="hidden" name="idEndereco" value="${endereco.idEndereco}">
                                            <input type="hidden" name="cep" value="${endereco.cep}">
                                            <input type="hidden" name="rua" value="${endereco.rua}">
                                            <input type="hidden" name="numero" value="${endereco.numero}">
                                            <input type="hidden" name="bairro" value="${endereco.bairro}">
                                            <input type="hidden" name="cidade" value="${endereco.cidade}">
                                            <input type="hidden" name="estado" value="${endereco.estado}">
                                            <input type="hidden" name="clientesIdCliente" value="${endereco.clientesIdCliente}">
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