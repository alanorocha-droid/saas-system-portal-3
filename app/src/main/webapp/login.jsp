<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="jakarta.servlet.RequestDispatcher" %>
<%
    // Já está logado? Vai direto para o início.
    if (request.getRemoteUser() != null) {
        response.sendRedirect(request.getContextPath() + "/app/inicio");
        return;
    }
    // Esta página deve ser mostrada PELO TOMCAT, quando alguém tenta abrir
    // uma página protegida. Se a pessoa digitou /login.jsp direto, mandamos
    // para a área protegida: o Tomcat lembra o destino e mostra este form.
    if (request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI) == null) {
        response.sendRedirect(request.getContextPath() + "/app/inicio");
        return;
    }
    boolean saiu = session.getAttribute("acabouDeSair") != null;
    session.removeAttribute("acabouDeSair");
    response.setHeader("Cache-Control", "no-store");
%><!DOCTYPE html>
<html lang="pt-BR">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Entrar · Portal 3 Camadas</title>
  <link rel="stylesheet" href="<%= request.getContextPath() %>/static/estilo.css">
</head>
<body class="pagina-login">
  <form class="cartao login" method="post" action="j_security_check" autocomplete="on">
    <h1>Portal 3 Camadas</h1>
    <p class="sutil">Navegador &rarr; Tomcat &rarr; MySQL</p>

    <% if (request.getParameter("erro") != null) { %>
      <div class="alerta erro">Usuário ou senha inválidos (ou conta bloqueada).</div>
    <% } else if (saiu) { %>
      <div class="alerta ok">Você saiu do sistema.</div>
    <% } %>

    <label for="u">Usuário</label>
    <input id="u" name="j_username" required autofocus autocomplete="username">

    <label for="p">Senha</label>
    <input id="p" name="j_password" type="password" required autocomplete="current-password">

    <button type="submit">Entrar</button>
    <p class="sutil pequeno">Demonstração: <code>admin / Admin@123</code> ou <code>maria / Maria@123</code></p>
  </form>
</body>
</html>
