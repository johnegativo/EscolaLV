<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="pt-BR" data-bs-theme="dark">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Criar conta · Loja Virtual</title>
        <%@include file="/WEB-INF/jspf/Estilos.jspf"%>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Autenticacao.css">
    </head>
    <body class="auth-page">
        <main class="auth-container">
            <div class="auth-brand"><span class="brand-mark" aria-hidden="true">LV</span> Loja Virtual</div>
            <section class="surface auth-card" aria-labelledby="titulo">
                <div class="page-header">
                    <div class="section-label">Acesso ao painel</div>
                    <h1 id="titulo">Crie sua conta</h1>
                    <p>Preencha os dados para acessar a loja.</p>
                </div>
                <c:if test="${not empty mensagem}">
                    <div class="alert alert-danger mensagem-feedback" role="alert"><c:out value="${mensagem}"/></div>
                </c:if>
                <form action="${pageContext.request.contextPath}/LoginControlador" method="post">
                    <input type="hidden" name="opcao" value="cadastrar">
                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                    <div class="mb-3">
                        <label for="nomeUsuario" class="form-label">Nome de usuário</label>
                        <input id="nomeUsuario" name="nomeUsuario" class="form-control" type="text"
                               value="<c:out value='${nomeUsuario}'/>" minlength="3" maxlength="255"
                               autocomplete="username" aria-describedby="nomeAjuda" required autofocus>
                        <small id="nomeAjuda" class="text-muted">Use letras, números, pontos, hífens ou sublinhados.</small>
                    </div>
                    <div class="mb-3">
                        <label for="email" class="form-label">E-mail</label>
                        <input id="email" name="email" class="form-control" type="email"
                               value="<c:out value='${email}'/>" maxlength="255" autocomplete="email" required>
                    </div>
                    <div class="mb-3">
                        <label for="senha" class="form-label">Senha</label>
                        <input id="senha" name="senha" class="form-control" type="password" minlength="8"
                               maxlength="72" autocomplete="new-password" aria-describedby="senhaAjuda" required>
                        <small id="senhaAjuda" class="text-muted">Use de 8 a 72 caracteres. Com acentos ou emojis, o limite pode ser menor.</small>
                    </div>
                    <div class="mb-4">
                        <label for="confirmacaoSenha" class="form-label">Confirme a senha</label>
                        <input id="confirmacaoSenha" name="confirmacaoSenha" class="form-control" type="password"
                               minlength="8" maxlength="72" autocomplete="new-password" required>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Criar conta</button>
                </form>
                <p class="auth-footer">Já tem uma conta? <a href="${pageContext.request.contextPath}/Login.jsp">Entrar</a></p>
            </section>
        </main>
    </body>
</html>
