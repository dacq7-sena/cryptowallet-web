<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Inicio"/>
<c:set var="seccion" value="inicio"/>
<%@ include file="/WEB-INF/fragmentos/encabezado.jspf" %>

<section class="bienvenida">
  <h1>Módulo de gestión</h1>
  <p>Administración de los usuarios y del catálogo de criptomonedas de la plataforma educativa
    CryptoWallet. Cada usuario empieza con un saldo simulado de USD 10.000 para practicar sin
    arriesgar dinero real.</p>
</section>

<section class="tarjetas">
  <article class="tarjeta">
    <h2>Usuarios</h2>
    <p>Registrar, consultar, actualizar y eliminar usuarios. Al registrarse, cada usuario recibe
      su portafolio vacío.</p>
    <a class="boton" href="${pageContext.request.contextPath}/usuarios">Ir a usuarios</a>
  </article>
  <article class="tarjeta">
    <h2>Criptomonedas</h2>
    <p>Mantener el catálogo de monedas disponibles para simular compras y ventas, con su símbolo
      y precio en dólares.</p>
    <a class="boton" href="${pageContext.request.contextPath}/criptomonedas">Ir a criptomonedas</a>
  </article>
</section>

<%@ include file="/WEB-INF/fragmentos/pie.jspf" %>
