package co.edu.sena.cryptowallet.dao.jdbc;

import co.edu.sena.cryptowallet.config.ConexionBD;
import co.edu.sena.cryptowallet.dao.CriptomonedaDao;
import co.edu.sena.cryptowallet.excepcion.DatosException;
import co.edu.sena.cryptowallet.modelo.Criptomoneda;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación JDBC de {@link CriptomonedaDao} sobre MySQL. */
public class CriptomonedaDaoJdbc implements CriptomonedaDao {

  private static final String SQL_INSERTAR =
      "INSERT INTO criptomoneda (nombre, simbolo, precio_actual) VALUES (?, ?, ?)";
  private static final String SQL_SELECCIONAR =
      "SELECT id_cripto, nombre, simbolo, precio_actual FROM criptomoneda";
  private static final String SQL_LISTAR = SQL_SELECCIONAR + " ORDER BY id_cripto";
  private static final String SQL_BUSCAR_POR_ID = SQL_SELECCIONAR + " WHERE id_cripto = ?";
  private static final String SQL_BUSCAR_POR_SIMBOLO = SQL_SELECCIONAR + " WHERE simbolo = ?";
  private static final String SQL_ACTUALIZAR =
      "UPDATE criptomoneda SET nombre = ?, simbolo = ?, precio_actual = ? WHERE id_cripto = ?";
  private static final String SQL_ELIMINAR = "DELETE FROM criptomoneda WHERE id_cripto = ?";

  /** Código MySQL de clave duplicada (símbolo repetido). */
  private static final int ERROR_CLAVE_DUPLICADA = 1062;
  /** Códigos MySQL de llave foránea: la fila está referenciada por otra tabla. */
  private static final int ERROR_FILA_REFERENCIADA = 1451;
  private static final int ERROR_FILA_REFERENCIADA_ANTIGUO = 1217;

  @Override
  public int insertar(Criptomoneda criptomoneda) {
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia =
            conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
      sentencia.setString(1, criptomoneda.getNombre());
      sentencia.setString(2, criptomoneda.getSimbolo());
      sentencia.setBigDecimal(3, criptomoneda.getPrecioActual());
      sentencia.executeUpdate();
      try (ResultSet llaves = sentencia.getGeneratedKeys()) {
        if (!llaves.next()) {
          throw new SQLException("La base de datos no devolvió el id de la criptomoneda.");
        }
        int idGenerado = llaves.getInt(1);
        criptomoneda.setIdCripto(idGenerado);
        return idGenerado;
      }
    } catch (SQLException e) {
      throw traducirError("registrar la criptomoneda", e);
    }
  }

  @Override
  public List<Criptomoneda> listarTodas() {
    List<Criptomoneda> criptomonedas = new ArrayList<>();
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
        ResultSet resultado = sentencia.executeQuery()) {
      while (resultado.next()) {
        criptomonedas.add(mapearCriptomoneda(resultado));
      }
      return criptomonedas;
    } catch (SQLException e) {
      throw traducirError("consultar las criptomonedas", e);
    }
  }

  @Override
  public Optional<Criptomoneda> buscarPorId(int idCripto) {
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
      sentencia.setInt(1, idCripto);
      return consultarUna(sentencia);
    } catch (SQLException e) {
      throw traducirError("consultar la criptomoneda", e);
    }
  }

  @Override
  public Optional<Criptomoneda> buscarPorSimbolo(String simbolo) {
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_SIMBOLO)) {
      sentencia.setString(1, simbolo);
      return consultarUna(sentencia);
    } catch (SQLException e) {
      throw traducirError("consultar la criptomoneda", e);
    }
  }

  @Override
  public boolean actualizar(Criptomoneda criptomoneda) {
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
      sentencia.setString(1, criptomoneda.getNombre());
      sentencia.setString(2, criptomoneda.getSimbolo());
      sentencia.setBigDecimal(3, criptomoneda.getPrecioActual());
      sentencia.setInt(4, criptomoneda.getIdCripto());
      return sentencia.executeUpdate() == 1;
    } catch (SQLException e) {
      throw traducirError("actualizar la criptomoneda", e);
    }
  }

  @Override
  public boolean eliminar(int idCripto) {
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
      sentencia.setInt(1, idCripto);
      return sentencia.executeUpdate() == 1;
    } catch (SQLException e) {
      throw traducirError("eliminar la criptomoneda", e);
    }
  }

  private Optional<Criptomoneda> consultarUna(PreparedStatement sentencia) throws SQLException {
    try (ResultSet resultado = sentencia.executeQuery()) {
      return resultado.next() ? Optional.of(mapearCriptomoneda(resultado)) : Optional.empty();
    }
  }

  private Criptomoneda mapearCriptomoneda(ResultSet resultado) throws SQLException {
    Criptomoneda criptomoneda = new Criptomoneda();
    criptomoneda.setIdCripto(resultado.getInt("id_cripto"));
    criptomoneda.setNombre(resultado.getString("nombre"));
    criptomoneda.setSimbolo(resultado.getString("simbolo"));
    criptomoneda.setPrecioActual(resultado.getBigDecimal("precio_actual"));
    return criptomoneda;
  }

  private DatosException traducirError(String accion, SQLException e) {
    int codigo = e.getErrorCode();
    if (codigo == ERROR_CLAVE_DUPLICADA) {
      return new DatosException(
          "No se pudo " + accion + ": ya existe una criptomoneda con ese símbolo.", e);
    }
    if (codigo == ERROR_FILA_REFERENCIADA || codigo == ERROR_FILA_REFERENCIADA_ANTIGUO) {
      return new DatosException(
          "No se pudo " + accion + ": hay portafolios u operaciones que la usan.", e);
    }
    return new DatosException("No se pudo " + accion + ": " + e.getMessage(), e);
  }
}
