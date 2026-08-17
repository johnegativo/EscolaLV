<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Avaliações - Loja Virtual</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}${URL_BASE}/css/Estilo.css">
    </head>
    <body>
        <!-- HEADER DE NAVEGAÇÃO -->
        <nav class="navbar">
            <div class="navbar-container">
                <a href="${pageContext.request.contextPath}${URL_BASE}/" class="navbar-brand">
                    🏪 Loja Virtual
                </a>
                <ul class="navbar-menu">
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/Index.jsp">Início</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/MarcaControlador">Marcas</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/CategoriaControlador">Categorias</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/TransportadoraControlador">Transportadoras</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/FornecedorControlador">Fornecedores</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/ClienteControlador">Clientes</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/ProdutoControlador">Produtos</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/EnderecoControlador">Endereços</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/PedidoControlador">Pedidos</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/ItemPedidoControlador">Itens de Pedido</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/PagamentoControlador">Pagamentos</a></li>
                    <li><a href="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador" class="active">Avaliações</a></li>
                </ul>
            </div>
        </nav>

        <!-- CONTAINER PRINCIPAL -->
        <div class="main-container">

            <!-- CABEÇALHO DA PÁGINA -->
            <div class="page-header">
                <h1>Gerenciamento de Avaliações</h1>
                <p>Avalie produtos. A nota média do produto é recalculada automaticamente a cada nova avaliação.</p>
            </div>

            <div class="form-container">
                <form name="cadastro" method="get" action="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador">
                    <input type="hidden" name="opcao" value="${empty opcao ? 'cadastrar' : opcao}">
                    <input type="hidden" name="idAvaliacao" value="${idAvaliacao}">

                    <!-- Dropdown de Nota (estrelas) -->
                    <div class="form-group">
                        <label>Nota:</label>
                        <select name="nota" required>
                            <option value="">Selecione uma nota</option>
                            <option value="1" ${nota == 1 ? 'selected' : ''}>1 estrela</option>
                            <option value="2" ${nota == 2 ? 'selected' : ''}>2 estrelas</option>
                            <option value="3" ${nota == 3 ? 'selected' : ''}>3 estrelas</option>
                            <option value="4" ${nota == 4 ? 'selected' : ''}>4 estrelas</option>
                            <option value="5" ${nota == 5 ? 'selected' : ''}>5 estrelas</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label>Comentário:</label>
                        <textarea name="comentario" rows="3" maxlength="500">${comentario}</textarea>
                    </div>

                    <div class="form-group">
                        <label>Data da Avaliação:</label>
                        <input type="date" name="data" value="${data}" required/>
                    </div>

                    <!-- Dropdown de Cliente -->
                    <div class="form-group">
                        <label>Cliente:</label>
                        <select name="clientesIdCliente" required>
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
                        <label>Produto:</label>
                        <select name="produtosIdProduto" required>
                            <option value="">Selecione um produto</option>
                            <c:forEach var="produto" items="${listaProdutos}">
                                <option value="${produto.idProduto}"
                                        ${produto.idProduto == produtosIdProduto ? 'selected' : ''}>
                                    ${produto.nome}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <input type="submit" value="Salvar" name="btnSalvar"/>
                </form>

                <form name="cancelar" method="get" action="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador" style="display: inline;">
                    <input type="hidden" name="opcao" value="cancelar">
                    <input type="submit" value="Cancelar" name="btnCancelar"/>
                </form>
            </div>

            <c:if test="${not empty mensagem}">
                <div class="mensagem">${mensagem}</div>
            </c:if>

            <!-- Tabela com Lista de Avaliações -->
            <table>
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
                    <c:forEach var="avaliacao" items="${listaAvaliacoes}">
                        <tr>
                            <td>${avaliacao.idAvaliacao}</td>
                            <td>${avaliacao.nota} estrela(s)</td>
                            <td>${avaliacao.comentario}</td>
                            <td>${avaliacao.data}</td>
                            <td>${avaliacao.nomeCliente}</td>
                            <td>${avaliacao.nomeProduto}</td>

                            <!-- Botão Alterar -->
                            <td>
                                <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador">
                                    <input type="hidden" name="idAvaliacao" value="${avaliacao.idAvaliacao}">
                                    <input type="hidden" name="nota" value="${avaliacao.nota}">
                                    <input type="hidden" name="comentario" value="${avaliacao.comentario}">
                                    <input type="hidden" name="data" value="${avaliacao.data}">
                                    <input type="hidden" name="clientesIdCliente" value="${avaliacao.clientesIdCliente}">
                                    <input type="hidden" name="produtosIdProduto" value="${avaliacao.produtosIdProduto}">
                                    <input type="hidden" name="opcao" value="enviarAlterar">
                                    <button type="submit">ALTERAR</button>
                                </form>
                            </td>

                            <!-- Botão Excluir -->
                            <td>
                                <form method="get" action="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador">
                                    <input type="hidden" name="idAvaliacao" value="${avaliacao.idAvaliacao}">
                                    <input type="hidden" name="nota" value="${avaliacao.nota}">
                                    <input type="hidden" name="comentario" value="${avaliacao.comentario}">
                                    <input type="hidden" name="data" value="${avaliacao.data}">
                                    <input type="hidden" name="clientesIdCliente" value="${avaliacao.clientesIdCliente}">
                                    <input type="hidden" name="produtosIdProduto" value="${avaliacao.produtosIdProduto}">
                                    <input type="hidden" name="opcao" value="enviarExcluir">
                                    <button type="submit" class="btn-excluir">EXCLUIR</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </body>
</html>