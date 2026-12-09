<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Error"/>
<c:set var="seccion" value=""/>
<%@ include file="/WEB-INF/fragmentos/encabezado.jspf" %>

<section class="panel">
  <c:choose>
    <c:when test="${pageContext.errorData.statusCode == 404}">
      <h1>Página no encontrada</h1>
      <p>La dirección que buscó no existe.</p>
    </c:when>
    <c:otherwise>
      <h1>Ocurrió un error</h1>
      <p>No fue posible completar la operación. Revise que la base de datos esté disponible e
        intente de nuevo.</p>
    </c:otherwise>
  </c:choose>
  <a class="boton" href="${pageContext.request.contextPath}/">Volver al inicio</a>
</section>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
