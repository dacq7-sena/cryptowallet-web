package co.edu.sena.cryptowallet.config;

import co.edu.sena.cryptowallet.excepcion.DatosException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Crea las conexiones JDBC con la base de datos MySQL del proyecto.
 *
 * <p>Los datos de conexión se leen del archivo {@code db.properties}. Cada valor se puede
 * reemplazar al ejecutar con una propiedad del sistema del mismo nombre, por ejemplo
 * {@code -Ddb.contrasena=miClave}.
 */
public final class ConexionBD {

  private static final String ARCHIVO_CONFIGURACION = "/db.properties";
  private static final String CLASE_DRIVER_MYSQL = "com.mysql.cj.jdbc.Driver";
  private static final Properties PROPIEDADES = cargarPropiedades();

  static {
    // En un servidor web el driver está en WEB-INF/lib; cargarlo explícitamente asegura que
    // DriverManager lo encuentre con el cargador de clases de la aplicación.
    try {
      Class.forName(CLASE_DRIVER_MYSQL);
    } catch (ClassNotFoundException e) {
      // Si no está, DriverManager intentará con los drivers disponibles en el classpath.
    }
  }

  private ConexionBD() {
    // Clase de utilidad: no se instancia.
  }

  /**
   * Abre una nueva conexión con la base de datos. Quien la recibe debe cerrarla, idealmente con
   * try-with-resources.
   *
   * @return conexión abierta
   * @throws DatosException si no es posible conectarse
   */
  public static Connection obtenerConexion() {
    try {
      return DriverManager.getConnection(
          leerPropiedad("db.url"), leerPropiedad("db.usuario"), leerPropiedad("db.contrasena"));
    } catch (SQLException e) {
      throw new DatosException(
          "No fue posible conectarse a la base de datos. Revise que MySQL esté en ejecución y los"
              + " datos de db.properties.",
          e);
    }
  }

  /** Devuelve la URL JDBC configurada, sin usuario ni contraseña. */
  public static String obtenerUrl() {
    return leerPropiedad("db.url");
  }

  private static String leerPropiedad(String clave) {
    return System.getProperty(clave, PROPIEDADES.getProperty(clave, ""));
  }

  private static Properties cargarPropiedades() {
    Properties propiedades = new Properties();
    try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO_CONFIGURACION)) {
      if (entrada != null) {
        propiedades.load(entrada);
      }
    } catch (IOException e) {
      throw new DatosException("No se pudo leer el archivo db.properties.", e);
    }
    return propiedades;
  }
}
