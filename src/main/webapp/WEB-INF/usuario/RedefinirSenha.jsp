<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <meta name="referrer" content="no-referrer">
        <title>Nova senha · Loja Virtual</title>
        <%@include file="/WEB-INF/jspf/Estilos.jspf"%>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Autenticacao.css">
    </head>
    <body class="auth-page">
        <main class="auth-container">
            <div class="auth-brand"><span class="brand-mark" aria-hidden="true">LV</span> Loja Virtual</div>
            <section class="surface auth-card" aria-labelledby="titulo">
                <div class="page-header">
                    <div class="section-label">Recuperação de acesso</div>
                    <h1 id="titulo">Defina uma nova senha</h1>
                    <p>Escolha uma senha para voltar a acessar sua conta.</p>
                </div>
                <c:if test="${not empty mensagem}">
                    <div class="alert alert-danger mensagem-feedback" role="alert"><c:out value="${mensagem}"/></div>
                </c:if>
                <c:choose>
                    <c:when test="${tokenValido}">
                        <form action="${pageContext.request.contextPath}/RecuperacaoSenhaControlador" method="post">
                            <input type="hidden" name="opcao" value="redefinir">
                            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                            <input type="hidden" name="token" value="<c:out value='${token}'/>">
                            <div class="mb-3">
                                <label for="senha" class="form-label">Nova senha</label>
                                <input id="senha" name="senha" class="form-control" type="password" minlength="8"
                                       maxlength="72" autocomplete="new-password" aria-describedby="senhaAjuda" required autofocus>
                                <small id="senhaAjuda" class="text-muted">Use de 8 a 72 caracteres. Com acentos ou emojis, o limite pode ser menor.</small>
                            </div>
                            <div class="mb-4">
                                <label for="confirmacaoSenha" class="form-label">Confirme a nova senha</label>
                                <input id="confirmacaoSenha" name="confirmacaoSenha" class="form-control" type="password"
                                       minlength="8" maxlength="72" autocomplete="new-password" required>
                            </div>
                            <button type="submit" class="btn btn-primary w-100">Salvar nova senha</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-primary w-100" href="${pageContext.request.contextPath}/EsqueciSenha.jsp">Solicitar novo link</a>
                    </c:otherwise>
                </c:choose>
                <p class="auth-footer"><a href="${pageContext.request.contextPath}/Login.jsp">Voltar para entrar</a></p>
            </section>
        </main>
    </body>
</html>
