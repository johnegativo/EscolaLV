<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Loja Virtual - Sistema de Gerenciamento</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}${URL_BASE}/css/Estilo.css">
    </head>
    <body>

        <c:set var="paginaAtual" value="inicio" />
        <jsp:include page="/Menu.jsp" />

        <div class="container main-container">

            <!-- SEÇÃO DE BOAS-VINDAS -->
            <div class="bg-white rounded-3 shadow p-4 mb-4 text-center">
                <h2 class="fw-bold">📦 Sistema de Gerenciamento de Loja Virtual</h2>
                <p class="text-muted mb-0">
                    Bem-vindo ao sistema de gerenciamento! Escolha uma das opções abaixo para gerenciar
                    todo o catálogo, clientes e pedidos da loja.
                </p>
            </div>

            <!-- CARDS DOS MÓDULOS -->
            <div class="row g-4">

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/MarcaControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">🏷️</div>
                        <h3 class="h5 fw-bold mt-2">Marcas</h3>
                        <p class="text-muted small mb-0">Gerencie as marcas dos produtos cadastrados no sistema</p>
                    </a>
                </div>

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/CategoriaControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">📁</div>
                        <h3 class="h5 fw-bold mt-2">Categorias</h3>
                        <p class="text-muted small mb-0">Organize os produtos por categorias e subcategorias</p>
                    </a>
                </div>

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/TransportadoraControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">🚚</div>
                        <h3 class="h5 fw-bold mt-2">Transportadoras</h3>
                        <p class="text-muted small mb-0">Cadastre e gerencie as empresas de transporte</p>
                    </a>
                </div>

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/FornecedorControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">🏭</div>
                        <h3 class="h5 fw-bold mt-2">Fornecedores</h3>
                        <p class="text-muted small mb-0">Controle os fornecedores de produtos da loja</p>
                    </a>
                </div>

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/ClienteControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">👥</div>
                        <h3 class="h5 fw-bold mt-2">Clientes</h3>
                        <p class="text-muted small mb-0">Gerencie o cadastro de clientes da loja virtual</p>
                    </a>
                </div>

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/ProdutoControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">📦</div>
                        <h3 class="h5 fw-bold mt-2">Produtos</h3>
                        <p class="text-muted small mb-0">Cadastre produtos e vincule a marcas e categorias</p>
                    </a>
                </div>

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/EnderecoControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">📍</div>
                        <h3 class="h5 fw-bold mt-2">Endereços</h3>
                        <p class="text-muted small mb-0">Gerencie os endereços de entrega dos clientes</p>
                    </a>
                </div>

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/PedidoControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">🛒</div>
                        <h3 class="h5 fw-bold mt-2">Pedidos</h3>
                        <p class="text-muted small mb-0">Crie e acompanhe os pedidos realizados pelos clientes</p>
                    </a>
                </div>

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/ItemPedidoControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">🧾</div>
                        <h3 class="h5 fw-bold mt-2">Itens de Pedido</h3>
                        <p class="text-muted small mb-0">Adicione produtos aos pedidos já cadastrados</p>
                    </a>
                </div>

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/PagamentoControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">💳</div>
                        <h3 class="h5 fw-bold mt-2">Pagamentos</h3>
                        <p class="text-muted small mb-0">Registre os pagamentos referentes aos pedidos</p>
                    </a>
                </div>

                <div class="col-12 col-sm-6 col-lg-4">
                    <a href="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador"
                       class="card card-modulo shadow-sm h-100 text-center p-3">
                        <div class="card-icon">⭐</div>
                        <h3 class="h5 fw-bold mt-2">Avaliações</h3>
                        <p class="text-muted small mb-0">Veja e cadastre avaliações de produtos pelos clientes</p>
                    </a>
                </div>

            </div>

            <!-- RODAPÉ COM INFORMAÇÕES -->
            <div class="bg-white rounded-3 shadow p-3 mt-4 text-center">
                <p class="rodape-info mb-0">
                    💻 Desenvolvido como projeto escolar | Java Web
                </p>
            </div>

        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>