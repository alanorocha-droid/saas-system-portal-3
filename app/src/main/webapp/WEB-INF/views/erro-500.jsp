<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%
    // O detalhe técnico vai para o log do Tomcat; o usuário NÃO vê stack trace.
    if (exception != null) {
        application.log("Erro na requisição " + request.getAttribute("jakarta.servlet.error.request_uri"), exception);
    }
%>
<!DOCTYPE html>
<html lang="pt-BR">
<head><meta charset="UTF-8"><title>Erro</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/static/estilo.css"></head>
<body class="pagina-login">
  <div class="cartao login">
    <h1>Ops, algo deu errado</h1>
    <p>O sistema não conseguiu completar sua solicitação. Se o problema continuar,
       o banco de dados pode estar indisponível. Tente novamente em instantes.</p>
    <a class="botao" href="<%= request.getContextPath() %>/app/inicio">Tentar novamente</a>
  </div>
</body>
</html>
