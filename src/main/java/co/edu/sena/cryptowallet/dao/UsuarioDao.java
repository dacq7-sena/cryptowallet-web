package co.edu.sena.cryptowallet.dao;

import co.edu.sena.cryptowallet.modelo.Usuario;
import java.util.List;
import java.util.Optional;

/** Operaciones CRUD sobre los usuarios de la plataforma. */
public interface UsuarioDao {

  /**
   * Registra un usuario nuevo junto con su portafolio vacío.
   *
   * @param usuario datos del usuario; la contraseña debe venir cifrada
   * @return identificador generado por la base de datos
   */
  int insertar(Usuario usuario);

  /** Consulta todos los usuarios ordenados por identificador. */
  List<Usuario> listarTodos();

  /** Consulta un usuario por su identificador. */
  Optional<Usuario> buscarPorId(int idUsuario);

  /** Consulta un usuario por su correo electrónico. */
  Optional<Usuario> buscarPorCorreo(String correo);

  /**
   * Actualiza el nombre, el correo y el saldo educativo de un usuario.
   *
   * @return {@code true} si el usuario existía y se actualizó
   */
  boolean actualizar(Usuario usuario);

  /**
   * Elimina un usuario. Su portafolio, posiciones y operaciones se eliminan en cascada.
   *
   * @return {@code true} si el usuario existía y se eliminó
   */
  boolean eliminar(int idUsuario);
}
