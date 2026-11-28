<% String tituloPagina = "Novo documento"; %>
<%@ include file="_topo.jspf" %>
<h1>Novo documento</h1>
<form class="cartao formulario" method="post" action="<%= ctx %>/admin/documentos">
  <%= Csrf.campo(request) %>
  <label for="titulo">Título</label>
  <input id="titulo" name="titulo" maxlength="150" required>

  <label for="conteudo">Conteúdo</label>
  <textarea id="conteudo" name="conteudo" rows="6" required></textarea>

  <label for="visibilidade">Quem pode ver?</label>
  <select id="visibilidade" name="visibilidade">
    <option value="TODOS">Todos os usuários logados</option>
    <option value="ADMIN">Somente administradores</option>
  </select>

  <button type="submit">Publicar</button>
</form>
<%@ include file="_rodape.jspf" %>
