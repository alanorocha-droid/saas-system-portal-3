<%@ page import="java.util.List, br.com.exemplo.portal.modelo.Acesso" %>
<% String tituloPagina = "Auditoria"; %>
<%@ include file="_topo.jspf" %>
<%
    @SuppressWarnings("unchecked")
    List<Acesso> acessos = (List<Acesso>) request.getAttribute("acessos");
%>
<h1>Auditoria de acessos</h1>
<p class="sutil">Últimos 100 eventos: logins, logouts, acessos negados e alterações de usuários.</p>
<table class="tabela">
  <thead><tr><th>Quando</th><th>Usuário</th><th>Ação</th><th>Detalhe</th><th>IP</th></tr></thead>
  <tbody>
  <% for (Acesso a : acessos) { %>
    <tr>
      <td class="pequeno"><%= Html.data(a.quando()) %></td>
      <td><%= Html.e(a.login()) %></td>
      <td><span class="acao <%= Html.e(a.acao()) %>"><%= Html.e(a.acao()) %></span></td>
      <td class="pequeno"><%= Html.e(a.detalhe()) %></td>
      <td class="pequeno"><%= Html.e(a.ip()) %></td>
    </tr>
  <% } %>
  </tbody>
</table>
<%@ include file="_rodape.jspf" %>
