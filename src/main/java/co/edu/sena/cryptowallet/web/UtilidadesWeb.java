package co.edu.sena.cryptowallet.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

/** Funciones comunes de los servlets: lectura de parámetros, mensajes y redirecciones. */
final class UtilidadesWeb {

  /** Atributo de sesión con el mensaje que se muestra una sola vez después de redirigir. */
  static final String ATRIBUTO_MENSAJE = "mensajeExito";

  private UtilidadesWeb() {
    // Clase de utilidad: no se instancia.
  }

  /** Devuelve el parámetro sin espacios al inicio ni al final, o una cadena vacía. */
  static String leerTexto(HttpServletRequest peticion, String nombre) {
    String valor = peticion.getParameter(nombre);
    return valor == null ? "" : valor.trim();
  }

  /** Convierte el parámetro a entero; lanza IllegalArgumentException si no es válido. */
  static int leerEntero(HttpServletRequest peticion, String nombre) {
    try {
      return Integer.parseInt(leerTexto(peticion, nombre));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("El identificador no es válido.");
    }
  }

  /** Convierte el parámetro a decimal (acepta punto o coma). */
  static BigDecimal leerDecimal(HttpServletRequest peticion, String nombre, String campo) {
    try {
      return new BigDecimal(leerTexto(peticion, nombre).replace(',', '.'));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(campo + " debe ser un número, por ejemplo 1500.50");
    }
  }

  /**
   * Guarda un mensaje en la sesión y redirige con GET (patrón Post/Redirect/Get), para que al
   * recargar la página no se vuelva a enviar el formulario.
   */
  static void redirigirConMensaje(HttpServletRequest peticion, HttpServletResponse respuesta,
      String ruta, String mensaje) throws IOException {
    peticion.getSession().setAttribute(ATRIBUTO_MENSAJE, mensaje);
    respuesta.sendRedirect(peticion.getContextPath() + ruta);
  }
}
