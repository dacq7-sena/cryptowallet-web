<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="tituloPagina" value="${esEdicion ? 'Editar criptomoneda' : 'Agregar criptomoneda'}"/>
<c:set var="seccion" value="criptomonedas"/>
<%@ include file="/WEB-INF/fragmentos/encabezado.jspf" %>

<section class="panel panel-formulario">
  <h1>${tituloPagina}</h1>
  <jsp:include page="/WEB-INF/fragmentos/mensajes.jsp"/>

  <%-- El formulario se envía con POST al CriptomonedaServlet --%>
  <form method="post" action="${pageContext.request.contextPath}/criptomonedas" class="formulario">
    <input type="hidden" name="accion" value="${esEdicion ? 'actualizar' : 'crear'}">
    <c:if test="${esEdicion}">
      <input type="hidden" name="id" value="${criptomoneda.idCripto}">
      <p class="dato">ID de la criptomoneda: <strong>${criptomoneda.idCripto}</strong></p>
    </c:if>

    <label for="nombre">Nombre</label>
    <input type="text" id="nombre" name="nombre" maxlength="60" required placeholder="Bitcoin"
           value="${fn:escapeXml(criptomoneda.nombre)}">

    <label for="simbolo">Símbolo</label>
    <input type="text" id="simbolo" name="simbolo" maxlength="10" required placeholder="BTC"
           value="${fn:escapeXml(criptomoneda.simbolo)}">
    <p class="ayuda">De 2 a 10 letras o números. Se guarda en mayúsculas.</p>

    <label for="precio">Precio actual (USD)</label>
    <input type="number" id="precio" name="precio" min="0" step="any" required
           value="${empty criptomoneda.precioActual ? '' : criptomoneda.precioActual.stripTrailingZeros().toPlainString()}">

    <div class="botones">
      <button type="submit" class="boton">${esEdicion ? 'Guardar cambios' : 'Agregar'}</button>
      <a class="boton boton-secundario" href="${pageContext.request.contextPath}/criptomonedas">Cancelar</a>
    </div>
  </form>
</section>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
