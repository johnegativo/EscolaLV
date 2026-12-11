<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Entrar · Loja Virtual</title>
        <%@include file="/WEB-INF/jspf/Estilos.jspf"%>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Autenticacao.css">
    </head>
    <body class="auth-page">
        <main class="auth-container">
            <div class="auth-brand"><span class="brand-mark" aria-hidden="true">LV</span> Loja Virtual</div>
            <section class="surface auth-card" aria-labelledby="titulo">
                <div class="page-header">
                    <div class="section-label">Acesso ao painel</div>
                    <h1 id="titulo">Bem-vindo de volta</h1>
                    <p>Entre com sua conta para gerenciar a loja.</p>
                </div>
                <c:if test="${not empty sucesso}">
                    <div class="alert alert-success mensagem-feedback" role="status"><c:out value="${sucesso}"/></div>
                </c:if>
                <c:if test="${not empty mensagem}">
                    <div class="alert alert-danger mensagem-feedback" role="alert"><c:out value="${mensagem}"/></div>
                </c:if>
                <form action="${pageContext.request.contextPath}/LoginControlador" method="post">
                    <input type="hidden" name="opcao" value="login">
                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                    <div class="mb-3">
                        <label for="nomeUsuario" class="form-label">Nome de usuário</label>
                        <input id="nomeUsuario" name="nomeUsuario" class="form-control" type="text"
                               value="<c:out value='${nomeUsuario}'/>" maxlength="255" autocomplete="username" required autofocus>
                    </div>
                    <div class="mb-4">
                        <label for="senha" class="form-label">Senha</label>
                        <input id="senha" name="senha" class="form-control" type="password"
                               maxlength="72" autocomplete="current-password" required>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Entrar</button>
                </form>
                <p class="text-center mt-3 mb-0"><a href="${pageContext.request.contextPath}/EsqueciSenha.jsp">Esqueci minha senha</a></p>
                <p class="auth-footer">Ainda não tem uma conta? <a href="${pageContext.request.contextPath}/CadastroUsuario.jsp">Criar conta</a></p>
            </section>
        </main>
    </body>
</html>
