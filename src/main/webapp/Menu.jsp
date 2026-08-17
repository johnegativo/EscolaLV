<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%-- 
    MENU.JSP - Navbar reutilizável do sistema
    
    Como usar em outras páginas:
    1. Defina a variável "paginaAtual" ANTES do include, com o nome
       exato de uma das opções abaixo (ex: "produtos", "pedidos")
    2. Inclua este arquivo com: jsp:include page="/Menu.jsp"
    
    Valores aceitos para paginaAtual:
    inicio, marcas, categorias, transportadoras, fornecedores, clientes,
    produtos, enderecos, pedidos, itensPedido, pagamentos, avaliacoes
--%>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark sticky-top shadow">
    <div class="container-fluid px-4">

        <!-- Marca/logo -->
        <a class="navbar-brand fw-bold fs-4" href="${pageContext.request.contextPath}${URL_BASE}/">
            ? Loja Virtual
        </a>

        <!-- Botão hambúrguer (aparece só em telas pequenas) -->
        <button class="navbar-toggler" type="button"
                data-bs-toggle="collapse" data-bs-target="#menuPrincipal"
                aria-controls="menuPrincipal" aria-expanded="false" aria-label="Abrir menu">
            <span class="navbar-toggler-icon"></span>
        </button>

        <!-- Conteúdo que colapsa no celular -->
        <div class="collapse navbar-collapse" id="menuPrincipal">
            <ul class="navbar-nav ms-auto mb-2 mb-lg-0">

                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'inicio' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/">Início</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'marcas' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/MarcaControlador">Marcas</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'categorias' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/CategoriaControlador">Categorias</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'transportadoras' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/TransportadoraControlador">Transportadoras</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'fornecedores' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/FornecedorControlador">Fornecedores</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'clientes' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/ClienteControlador">Clientes</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'produtos' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/ProdutoControlador">Produtos</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'enderecos' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/EnderecoControlador">Endereços</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'pedidos' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/PedidoControlador">Pedidos</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'itensPedido' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/ItemPedidoControlador">Itens de Pedido</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'pagamentos' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/PagamentoControlador">Pagamentos</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'avaliacoes' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador">Avaliações</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'caixa' ? 'active fw-bold' : ''}"
                       href="${pageContext.request.contextPath}${URL_BASE}/CaixaControlador">Caixa</a>
                </li>

            </ul>
        </div>
    </div>
</nav>