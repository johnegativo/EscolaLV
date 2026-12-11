<%@page pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%-- 
    MENU.JSP - Navbar reutilizável do sistema
    
    Como usar em outras páginas:
    1. Defina a variável "paginaAtual" ANTES do include, com o nome
       exato de uma das opções abaixo (ex: "produtos", "pedidos") e scope="request"
    2. Inclua este arquivo com: jsp:include page="/Menu.jsp"
    
    Valores aceitos para paginaAtual:
    inicio, marcas, categorias, transportadoras, fornecedores, clientes,
    produtos, enderecos, pedidos, itensPedido, pagamentos, avaliacoes, caixa, relatorios
--%>

<nav aria-label="Navegação principal" class="navbar navbar-expand-xl app-navbar">
    <div class="container-fluid px-4">

        <!-- Marca/logo -->
        <a class="navbar-brand" href="${pageContext.request.contextPath}${URL_BASE}/">
            <span class="brand-mark" aria-hidden="true">LV</span> Loja Virtual
        </a>

        <div class="d-flex align-items-center gap-3 ms-auto me-3">
            <c:choose>
                <c:when test="${not empty sessionScope.usuarioId}">
                    <span class="small text-muted">Olá, <c:out value="${sessionScope.usuarioNome}"/></span>
                    <form action="${pageContext.request.contextPath}/LogoutControlador" method="post" class="m-0">
                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <button type="submit" class="btn btn-outline-secondary btn-sm">Sair</button>
                    </form>
                </c:when>
                <c:otherwise><a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/Login.jsp">Entrar</a></c:otherwise>
            </c:choose>
        </div>

        <!-- Botão hambúrguer (aparece só em telas pequenas) -->
        <button class="navbar-toggler" type="button"
                data-bs-toggle="collapse" data-bs-target="#menuPrincipal"
                aria-controls="menuPrincipal" aria-expanded="false" aria-label="Abrir menu">
            <span class="navbar-toggler-icon"></span>
        </button>

        <!-- Conteúdo que colapsa no celular -->
        <div class="collapse navbar-collapse" id="menuPrincipal">
            <ul class="navbar-nav mb-0">

                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'inicio' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'inicio' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/">Início</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'marcas' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'marcas' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/MarcaControlador">Marcas</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'categorias' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'categorias' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/CategoriaControlador">Categorias</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'transportadoras' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'transportadoras' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/TransportadoraControlador">Transportadoras</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'fornecedores' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'fornecedores' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/FornecedorControlador">Fornecedores</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'clientes' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'clientes' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/ClienteControlador">Clientes</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'produtos' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'produtos' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/ProdutoControlador">Produtos</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'enderecos' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'enderecos' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/EnderecoControlador">Endereços</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'pedidos' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'pedidos' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/PedidoControlador">Pedidos</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'itensPedido' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'itensPedido' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/ItemPedidoControlador">Itens de Pedido</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'pagamentos' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'pagamentos' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/PagamentoControlador">Pagamentos</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'avaliacoes' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'avaliacoes' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/AvaliacaoControlador">Avaliações</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'caixa' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'caixa' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/CaixaControlador">Caixa</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${paginaAtual == 'relatorios' ? 'active fw-bold' : ''}"
                       aria-current="${paginaAtual == 'relatorios' ? 'page' : 'false'}"
                       href="${pageContext.request.contextPath}${URL_BASE}/RelatorioControlador">Relatórios</a>
                </li>

            </ul>
        </div>
    </div>
</nav>
