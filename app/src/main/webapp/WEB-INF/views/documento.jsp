<%@ page import="br.com.exemplo.portal.modelo.Documento" %>
<%
    Documento doc = (Documento) request.getAttribute("documento");
    String tituloPagina = doc.titulo();
%>
<%@ include file="_topo.jspf" %>
<p><a href="<%= ctx %>/app/inicio">&larr; Voltar</a></p>
<article class="cartao">
  <h1><%= Html.e(doc.titulo()) %>
    <% if (doc.somenteAdmin()) { %><span class="selo admin">só admin</span><% } %></h1>
  <p class="sutil pequeno">por <%= Html.e(doc.autor()) %> em <%= Html.data(doc.criadoEm()) %></p>
  <p class="conteudo"><%= Html.e(doc.conteudo()) %></p>
</article>
<%@ include file="_rodape.jspf" %>
