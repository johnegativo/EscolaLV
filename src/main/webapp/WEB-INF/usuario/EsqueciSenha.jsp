<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <meta name="referrer" content="no-referrer">
        <title>Recuperar senha · Loja Virtual</title>
        <%@include file="/WEB-INF/jspf/Estilos.jspf"%>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Autenticacao.css">
    </head>
    <body class="auth-page">
        <main class="auth-container">
            <div class="auth-brand"><span class="brand-mark" aria-hidden="true">LV</span> Loja Virtual</div>
            <section class="surface auth-card" aria-labelledby="titulo">
                <div class="page-header">
                    <div class="section-label">Recuperação de acesso</div>
                    <h1 id="titulo">Esqueceu sua senha?</h1>
                    <p>Informe o e-mail da sua conta para receber um link de recuperação.</p>
                </div>
                <c:if test="${not empty sucesso}">
                    <div class="alert alert-success mensagem-feedback" role="status"><c:out value="${sucesso}"/></div>
                </c:if>
                <c:if test="${not empty mensagem}">
                    <div class="alert alert-danger mensagem-feedback" role="alert"><c:out value="${mensagem}"/></div>
                </c:if>
                <form action="${pageContext.request.contextPath}/RecuperacaoSenhaControlador" method="post">
                    <input type="hidden" name="opcao" value="solicitar">
                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                    <div class="mb-4">
                        <label for="email" class="form-label">E-mail da conta</label>
                        <input id="email" name="email" class="form-control" type="email" maxlength="255"
                               autocomplete="email" required autofocus>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Enviar link de recuperação</button>
                </form>
                <p class="auth-footer"><a href="${pageContext.request.contextPath}/Login.jsp">Voltar para entrar</a></p>
            </section>
        </main>
    </body>
</html>
