<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head><meta charset="UTF-8"><title>Acesso negado</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/static/estilo.css"></head>
<body class="pagina-login">
  <div class="cartao login">
    <h1>403 · Acesso negado</h1>
    <p>Você está logado como <strong><%= br.com.exemplo.portal.infra.Html.e(request.getRemoteUser()) %></strong>,
       mas seu papel não permite acessar esta página.</p>
    <p class="sutil pequeno">Isso é <em>autorização</em>: o sistema sabe quem você é, mas você não tem permissão.
       A tentativa foi registrada na auditoria.</p>
    <a class="botao" href="<%= request.getContextPath() %>/app/inicio">Voltar ao início</a>
  </div>
</body>
</html>
