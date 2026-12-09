package co.edu.sena.cryptowallet.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/** Reglas de validación de los datos antes de enviarlos a la base de datos. */
public final class Validador {

  private static final Pattern PATRON_CORREO =
      Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");
  private static final Pattern PATRON_SIMBOLO = Pattern.compile("^[A-Z0-9]{2,10}$");
  private static final int LONGITUD_MAXIMA_NOMBRE_USUARIO = 80;
  private static final int LONGITUD_MAXIMA_NOMBRE_CRIPTO = 60;
  private static final int LONGITUD_MINIMA_CONTRASENA = 8;

  private Validador() {
    // Clase de utilidad: no se instancia.
  }

  public static void validarNombreUsuario(String nombre) {
    validarTexto(nombre, "El nombre", LONGITUD_MAXIMA_NOMBRE_USUARIO);
  }

  public static void validarNombreCripto(String nombre) {
    validarTexto(nombre, "El nombre", LONGITUD_MAXIMA_NOMBRE_CRIPTO);
  }

  public static void validarCorreo(String correo) {
    if (correo == null || !PATRON_CORREO.matcher(correo).matches()) {
      throw new IllegalArgumentException("El correo no tiene un formato válido.");
    }
  }

  public static void validarContrasena(String contrasena) {
    if (contrasena == null || contrasena.length() < LONGITUD_MINIMA_CONTRASENA) {
      throw new IllegalArgumentException(
          "La contraseña debe tener al menos " + LONGITUD_MINIMA_CONTRASENA + " caracteres.");
    }
  }

  public static void validarSimbolo(String simbolo) {
    if (simbolo == null || !PATRON_SIMBOLO.matcher(simbolo).matches()) {
      throw new IllegalArgumentException(
          "El símbolo debe tener de 2 a 10 letras mayúsculas o números (por ejemplo BTC).");
    }
  }

  /** Los saldos y precios no pueden ser negativos (igual que las restricciones CHECK). */
  public static void validarNoNegativo(BigDecimal valor, String campo) {
    if (valor == null || valor.signum() < 0) {
      throw new IllegalArgumentException(campo + " no puede ser negativo.");
    }
  }

  private static void validarTexto(String texto, String campo, int longitudMaxima) {
    if (texto == null || texto.isBlank()) {
      throw new IllegalArgumentException(campo + " es obligatorio.");
    }
    if (texto.length() > longitudMaxima) {
      throw new IllegalArgumentException(
          campo + " no puede tener más de " + longitudMaxima + " caracteres.");
    }
  }
}
