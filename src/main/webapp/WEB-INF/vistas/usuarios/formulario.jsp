<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="tituloPagina" value="${esEdicion ? 'Editar usuario' : 'Registrar usuario'}"/>
<c:set var="seccion" value="usuarios"/>
<%@ include file="/WEB-INF/fragmentos/encabezado.jspf" %>

<section class="panel panel-formulario">
  <h1>${tituloPagina}</h1>
  <jsp:include page="/WEB-INF/fragmentos/mensajes.jsp"/>

  <%-- El formulario se envía con POST al UsuarioServlet --%>
  <form method="post" action="${pageContext.request.contextPath}/usuarios" class="formulario">
    <input type="hidden" name="accion" value="${esEdicion ? 'actualizar' : 'crear'}">
    <c:if test="${esEdicion}">
      <input type="hidden" name="id" value="${usuario.idUsuario}">
      <p class="dato">ID del usuario: <strong>${usuario.idUsuario}</strong></p>
    </c:if>

    <label for="nombre">Nombre completo</label>
    <input type="text" id="nombre" name="nombre" maxlength="80" required
           value="${fn:escapeXml(usuario.nombre)}">

    <label for="correo">Correo electrónico</label>
    <input type="email" id="correo" name="correo" maxlength="120" required
           value="${fn:escapeXml(usuario.correo)}">

    <c:choose>
      <c:when test="${esEdicion}">
        <label for="saldo">Saldo educativo (USD)</label>
        <input type="number" id="saldo" name="saldo" min="0" step="0.01" required
               value="${usuario.saldoEducativo}">
      </c:when>
      <c:otherwise>
        <label for="contrasena">Contraseña</label>
        <input type="password" id="contrasena" name="contrasena" minlength="8" required
               autocomplete="new-password">
        <p class="ayuda">Mínimo 8 caracteres. Se guarda cifrada. El usuario empieza con
          USD 10.000 de saldo educativo.</p>
      </c:otherwise>
    </c:choose>

    <div class="botones">
      <button type="submit" class="boton">${esEdicion ? 'Guardar cambios' : 'Registrar'}</button>
      <a class="boton boton-secundario" href="${pageContext.request.contextPath}/usuarios">Cancelar</a>
    </div>
  </form>
</section>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
