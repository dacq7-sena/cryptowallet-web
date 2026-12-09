<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="tituloPagina" value="Criptomonedas"/>
<c:set var="seccion" value="criptomonedas"/>
<fmt:setLocale value="es_CO"/>
<%@ include file="/WEB-INF/fragmentos/encabezado.jspf" %>

<div class="titulo-seccion">
  <h1>Catálogo de criptomonedas</h1>
  <a class="boton" href="<c:url value='/criptomonedas'><c:param name='accion' value='nuevo'/></c:url>">
    + Agregar criptomoneda</a>
</div>

<jsp:include page="/WEB-INF/fragmentos/mensajes.jsp"/>

<%-- Búsqueda con GET: el símbolo viaja en la URL (/criptomonedas?simbolo=BTC) --%>
<form class="buscador" method="get" action="${pageContext.request.contextPath}/criptomonedas">
  <label for="simbolo">Buscar por símbolo</label>
  <input type="text" id="simbolo" name="simbolo" maxlength="10" placeholder="BTC"
         value="${fn:escapeXml(simboloBuscado)}">
  <button type="submit" class="boton boton-secundario">Buscar</button>
  <c:if test="${not empty simboloBuscado}">
    <a href="${pageContext.request.contextPath}/criptomonedas">Ver todas</a>
  </c:if>
</form>

<c:choose>
  <c:when test="${empty criptomonedas}">
    <p class="vacio">
      <c:choose>
        <c:when test="${not empty simboloBuscado}">No hay criptomonedas con el símbolo
          <strong><c:out value="${simboloBuscado}"/></strong>.</c:when>
        <c:otherwise>Todavía no hay criptomonedas en el catálogo.</c:otherwise>
      </c:choose>
    </p>
  </c:when>
  <c:otherwise>
    <table class="tabla">
      <caption>${fn:length(criptomonedas)} criptomoneda(s)</caption>
      <thead>
        <tr><th>ID</th><th>Nombre</th><th>Símbolo</th><th class="num">Precio (USD)</th>
          <th>Acciones</th></tr>
      </thead>
      <tbody>
        <c:forEach var="cripto" items="${criptomonedas}">
          <tr>
            <td>${cripto.idCripto}</td>
            <td><c:out value="${cripto.nombre}"/></td>
            <td><span class="simbolo"><c:out value="${cripto.simbolo}"/></span></td>
            <td class="num"><fmt:formatNumber value="${cripto.precioActual}" type="number"
                minFractionDigits="2" maxFractionDigits="8"/></td>
            <td class="acciones">
              <a class="boton boton-pequeno boton-secundario" href="<c:url value='/criptomonedas'>
                  <c:param name='accion' value='editar'/><c:param name='id' value='${cripto.idCripto}'/>
                </c:url>">Editar</a>
              <form method="post" action="${pageContext.request.contextPath}/criptomonedas"
                    onsubmit="return confirm('¿Eliminar ${fn:escapeXml(cripto.simbolo)} del catálogo?');">
                <input type="hidden" name="accion" value="eliminar">
                <input type="hidden" name="id" value="${cripto.idCripto}">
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
