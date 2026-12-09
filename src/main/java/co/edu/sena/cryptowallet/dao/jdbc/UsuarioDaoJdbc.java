package co.edu.sena.cryptowallet.dao.jdbc;

import co.edu.sena.cryptowallet.config.ConexionBD;
import co.edu.sena.cryptowallet.dao.UsuarioDao;
import co.edu.sena.cryptowallet.excepcion.DatosException;
import co.edu.sena.cryptowallet.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación JDBC de {@link UsuarioDao} sobre MySQL. */
public class UsuarioDaoJdbc implements UsuarioDao {

  private static final String SQL_INSERTAR_USUARIO =
      "INSERT INTO usuario (nombre, correo, contrasena, saldo_educativo) VALUES (?, ?, ?, ?)";
  private static final String SQL_INSERTAR_PORTAFOLIO =
      "INSERT INTO portafolio (id_usuario, valor_total) VALUES (?, 0.00)";
  private static final String SQL_SELECCIONAR =
      "SELECT id_usuario, nombre, correo, contrasena, saldo_educativo, fecha_registro FROM usuario";
  private static final String SQL_LISTAR = SQL_SELECCIONAR + " ORDER BY id_usuario";
  private static final String SQL_BUSCAR_POR_ID = SQL_SELECCIONAR + " WHERE id_usuario = ?";
  private static final String SQL_BUSCAR_POR_CORREO = SQL_SELECCIONAR + " WHERE correo = ?";
  private static final String SQL_ACTUALIZAR =
      "UPDATE usuario SET nombre = ?, correo = ?, saldo_educativo = ? WHERE id_usuario = ?";
  private static final String SQL_ELIMINAR = "DELETE FROM usuario WHERE id_usuario = ?";

  /** Código SQLSTATE de MySQL para violaciones de integridad (clave duplicada, llave foránea). */
  private static final String SQLSTATE_INTEGRIDAD = "23";

  @Override
  public int insertar(Usuario usuario) {
    try (Connection conexion = ConexionBD.obtenerConexion()) {
      // El usuario y su portafolio se crean en una misma transacción: o se guardan los dos o
      // ninguno.
      conexion.setAutoCommit(false);
      try {
        int idGenerado = insertarUsuario(conexion, usuario);
        insertarPortafolio(conexion, idGenerado);
        conexion.commit();
        usuario.setIdUsuario(idGenerado);
        return idGenerado;
      } catch (SQLException e) {
        conexion.rollback();
        throw e;
      }
    } catch (SQLException e) {
      throw traducirError("registrar el usuario", e);
    }
  }

  @Override
  public List<Usuario> listarTodos() {
    List<Usuario> usuarios = new ArrayList<>();
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
        ResultSet resultado = sentencia.executeQuery()) {
      while (resultado.next()) {
        usuarios.add(mapearUsuario(resultado));
      }
      return usuarios;
    } catch (SQLException e) {
      throw traducirError("consultar los usuarios", e);
    }
  }

  @Override
  public Optional<Usuario> buscarPorId(int idUsuario) {
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
      sentencia.setInt(1, idUsuario);
      return consultarUno(sentencia);
    } catch (SQLException e) {
      throw traducirError("consultar el usuario", e);
    }
  }

  @Override
  public Optional<Usuario> buscarPorCorreo(String correo) {
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_CORREO)) {
      sentencia.setString(1, correo);
      return consultarUno(sentencia);
    } catch (SQLException e) {
      throw traducirError("consultar el usuario", e);
    }
  }

  @Override
  public boolean actualizar(Usuario usuario) {
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
      sentencia.setString(1, usuario.getNombre());
      sentencia.setString(2, usuario.getCorreo());
      sentencia.setBigDecimal(3, usuario.getSaldoEducativo());
      sentencia.setInt(4, usuario.getIdUsuario());
      return sentencia.executeUpdate() == 1;
    } catch (SQLException e) {
      throw traducirError("actualizar el usuario", e);
    }
  }

  @Override
  public boolean eliminar(int idUsuario) {
    try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
      sentencia.setInt(1, idUsuario);
      return sentencia.executeUpdate() == 1;
    } catch (SQLException e) {
      throw traducirError("eliminar el usuario", e);
    }
  }

  private int insertarUsuario(Connection conexion, Usuario usuario) throws SQLException {
    try (PreparedStatement sentencia =
        conexion.prepareStatement(SQL_INSERTAR_USUARIO, Statement.RETURN_GENERATED_KEYS)) {
      sentencia.setString(1, usuario.getNombre());
      sentencia.setString(2, usuario.getCorreo());
      sentencia.setString(3, usuario.getContrasenaHash());
      sentencia.setBigDecimal(4, usuario.getSaldoEducativo());
      sentencia.executeUpdate();
      try (ResultSet llaves = sentencia.getGeneratedKeys()) {
        if (!llaves.next()) {
          throw new SQLException("La base de datos no devolvió el id del usuario.");
        }
        return llaves.getInt(1);
      }
    }
  }

  private void insertarPortafolio(Connection conexion, int idUsuario) throws SQLException {
    try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_PORTAFOLIO)) {
      sentencia.setInt(1, idUsuario);
      sentencia.executeUpdate();
    }
  }

  private Optional<Usuario> consultarUno(PreparedStatement sentencia) throws SQLException {
    try (ResultSet resultado = sentencia.executeQuery()) {
      return resultado.next() ? Optional.of(mapearUsuario(resultado)) : Optional.empty();
    }
  }

  private Usuario mapearUsuario(ResultSet resultado) throws SQLException {
    Usuario usuario = new Usuario();
    usuario.setIdUsuario(resultado.getInt("id_usuario"));
    usuario.setNombre(resultado.getString("nombre"));
    usuario.setCorreo(resultado.getString("correo"));
    usuario.setContrasenaHash(resultado.getString("contrasena"));
    usuario.setSaldoEducativo(resultado.getBigDecimal("saldo_educativo"));
    Timestamp fechaRegistro = resultado.getTimestamp("fecha_registro");
    usuario.setFechaRegistro(fechaRegistro == null ? null : fechaRegistro.toLocalDateTime());
    return usuario;
  }

  private DatosException traducirError(String accion, SQLException e) {
    if (e.getSQLState() != null && e.getSQLState().startsWith(SQLSTATE_INTEGRIDAD)) {
      return new DatosException(
          "No se pudo " + accion + ": ya existe un usuario registrado con ese correo.", e);
    }
    return new DatosException("No se pudo " + accion + ": " + e.getMessage(), e);
  }
}
