package co.edu.sena.cryptowallet.excepcion;

/**
 * Error de acceso a datos con un mensaje que se puede mostrar al usuario.
 *
 * <p>Envuelve las {@link java.sql.SQLException} para que las capas superiores no dependan de JDBC.
 */
public class DatosException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public DatosException(String mensaje) {
    super(mensaje);
  }

  public DatosException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
