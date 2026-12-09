<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="tituloPagina" value="Usuarios"/>
<c:set var="seccion" value="usuarios"/>
<fmt:setLocale value="es_CO"/>
<%@ include file="/WEB-INF/fragmentos/encabezado.jspf" %>

<div class="titulo-seccion">
  <h1>Usuarios</h1>
  <a class="boton" href="<c:url value='/usuarios'><c:param name='accion' value='nuevo'/></c:url>">
    + Registrar usuario</a>
</div>

<jsp:include page="/WEB-INF/fragmentos/mensajes.jsp"/>

<%-- Búsqueda con GET: el correo viaja en la URL (/usuarios?correo=...) --%>
<form class="buscador" method="get" action="${pageContext.request.contextPath}/usuarios">
  <label for="correo">Buscar por correo</label>
  <input type="email" id="correo" name="correo" value="${fn:escapeXml(correoBuscado)}"
         placeholder="usuario@correo.com">
  <button type="submit" class="boton boton-secundario">Buscar</button>
  <c:if test="${not empty correoBuscado}">
    <a href="${pageContext.request.contextPath}/usuarios">Ver todos</a>
  </c:if>
</form>

<c:choose>
  <c:when test="${empty usuarios}">
    <p class="vacio">
      <c:choose>
        <c:when test="${not empty correoBuscado}">No hay usuarios con el correo
          <strong><c:out value="${correoBuscado}"/></strong>.</c:when>
        <c:otherwise>Todavía no hay usuarios registrados.</c:otherwise>
      </c:choose>
    </p>
  </c:when>
  <c:otherwise>
    <table class="tabla">
      <caption>${fn:length(usuarios)} usuario(s)</caption>
      <thead>
        <tr><th>ID</th><th>Nombre</th><th>Correo</th><th class="num">Saldo (USD)</th>
          <th>Registro</th><th>Acciones</th></tr>
      </thead>
      <tbody>
        <c:forEach var="u" items="${usuarios}">
          <tr>
            <td>${u.idUsuario}</td>
            <td><c:out value="${u.nombre}"/></td>
            <td><c:out value="${u.correo}"/></td>
            <td class="num"><fmt:formatNumber value="${u.saldoEducativo}" type="number"
                minFractionDigits="2" maxFractionDigits="2"/></td>
            <td>${u.fechaRegistroTexto}</td>
            <td class="acciones">
              <a class="boton boton-pequeno boton-secundario" href="<c:url value='/usuarios'>
                  <c:param name='accion' value='editar'/><c:param name='id' value='${u.idUsuario}'/>
                </c:url>">Editar</a>
              <%-- Eliminar cambia datos, por eso se envía con POST --%>
              <form method="post" action="${pageContext.request.contextPath}/usuarios"
                    onsubmit="return confirm('¿Eliminar este usuario? Se borrará también su portafolio.');">
                <input type="hidden" name="accion" value="eliminar">
                <input type="hidden" name="id" value="${u.idUsuario}">
                <button type="submit" class="boton boton-pequeno boton-peligro">Eliminar</button>
              </form>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
