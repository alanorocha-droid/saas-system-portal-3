<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head><meta charset="UTF-8"><title>Não encontrado</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/static/estilo.css"></head>
<body class="pagina-login">
  <div class="cartao login">
    <h1>404 · Não encontrado</h1>
    <p>A página ou documento que você procurou não existe.</p>
    <a class="botao" href="<%= request.getContextPath() %>/app/inicio">Voltar ao início</a>
  </div>
</body>
</html>
