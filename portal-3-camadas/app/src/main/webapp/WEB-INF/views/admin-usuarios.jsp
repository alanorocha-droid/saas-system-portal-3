<%@ page import="java.util.List, br.com.exemplo.portal.modelo.Usuario" %>
<% String tituloPagina = "Usuários"; %>
<%@ include file="_topo.jspf" %>
<%
    @SuppressWarnings("unchecked")
    List<Usuario> usuarios = (List<Usuario>) request.getAttribute("usuarios");
%>
<h1>Usuários</h1>
<table class="tabela">
  <thead><tr><th>Login</th><th>Nome</th><th>Papéis</th><th>Situação</th><th>Criado em</th><th></th></tr></thead>
  <tbody>
  <% for (Usuario u : usuarios) { %>
    <tr class="<%= u.ativo() ? "" : "inativo" %>">
      <td><code><%= Html.e(u.login()) %></code></td>
      <td><%= Html.e(u.nome()) %></td>
      <td><%= Html.e(u.papeis()) %></td>
      <td><%= u.ativo() ? "Ativo" : "Desativado" %></td>
      <td class="pequeno"><%= Html.data(u.criadoEm()) %></td>
      <td>
        <% if (!u.login().equals(request.getRemoteUser())) { %>
        <form method="post" action="<%= ctx %>/admin/usuarios">
          <%= Csrf.campo(request) %>
          <input type="hidden" name="login" value="<%= Html.e(u.login()) %>">
          <input type="hidden" name="acao" value="<%= u.ativo() ? "desativar" : "ativar" %>">
          <button class="link"><%= u.ativo() ? "Desativar" : "Ativar" %></button>
        </form>
        <% } %>
      </td>
    </tr>
  <% } %>
  </tbody>
</table>

<h2>Criar usuário</h2>
<form class="cartao formulario" method="post" action="<%= ctx %>/admin/usuarios">
  <%= Csrf.campo(request) %>
  <input type="hidden" name="acao" value="criar">
  <label for="login">Login</label>
  <input id="login" name="login" pattern="[a-z0-9._\-]{3,50}" required>
  <label for="nome">Nome</label>
  <input id="nome" name="nome" maxlength="100" required>
  <label for="senha">Senha (mín. 8 caracteres)</label>
  <input id="senha" name="senha" type="password" minlength="8" required autocomplete="new-password">
  <label for="papel">Papel</label>
  <select id="papel" name="papel">
    <option value="usuario">Usuário comum</option>
    <option value="admin">Administrador</option>
  </select>
  <button type="submit">Criar</button>
</form>
<%@ include file="_rodape.jspf" %>
