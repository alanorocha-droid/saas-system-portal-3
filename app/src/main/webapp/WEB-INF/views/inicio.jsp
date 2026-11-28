<%@ page import="java.util.List, br.com.exemplo.portal.modelo.Documento" %>
<% String tituloPagina = "Documentos"; %>
<%@ include file="_topo.jspf" %>
<%
    @SuppressWarnings("unchecked")
    List<Documento> documentos = (List<Documento>) request.getAttribute("documentos");
%>
<h1>Documentos</h1>
<p class="sutil">
  <% if (ehAdmin) { %>
    Você é <strong>administrador</strong>: vê todos os documentos, inclusive os restritos.
  <% } else { %>
    Você é <strong>usuário comum</strong>: vê apenas documentos públicos.
  <% } %>
</p>

<% if (documentos.isEmpty()) { %>
  <p>Nenhum documento disponível.</p>
<% } else { %>
<ul class="lista-docs">
  <% for (Documento d : documentos) { %>
  <li class="cartao">
    <a href="<%= ctx %>/app/documento?id=<%= d.id() %>"><%= Html.e(d.titulo()) %></a>
    <% if (d.somenteAdmin()) { %><span class="selo admin">só admin</span><% } %>
    <div class="sutil pequeno">por <%= Html.e(d.autor()) %> em <%= Html.data(d.criadoEm()) %></div>
  </li>
  <% } %>
</ul>
<% } %>
<%@ include file="_rodape.jspf" %>
