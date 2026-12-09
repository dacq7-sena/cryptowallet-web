<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Página incluida con la acción <jsp:include>: muestra el mensaje de éxito guardado en la
     sesión (una sola vez) y el error que el servlet dejó en la petición. --%>
<c:if test="${not empty sessionScope.mensajeExito}">
  <p class="alerta alerta-exito" role="status"><c:out value="${sessionScope.mensajeExito}"/></p>
  <c:remove var="mensajeExito" scope="session"/>
</c:if>
<c:if test="${not empty requestScope.error}">
  <p class="alerta alerta-error" role="alert"><c:out value="${requestScope.error}"/></p>
</c:if>
