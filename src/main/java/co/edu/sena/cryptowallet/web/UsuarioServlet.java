package co.edu.sena.cryptowallet.web;

import co.edu.sena.cryptowallet.dao.UsuarioDao;
import co.edu.sena.cryptowallet.dao.jdbc.UsuarioDaoJdbc;
import co.edu.sena.cryptowallet.excepcion.DatosException;
import co.edu.sena.cryptowallet.modelo.Usuario;
import co.edu.sena.cryptowallet.util.CifradoContrasena;
import co.edu.sena.cryptowallet.util.Validador;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Controlador del módulo de usuarios.
 *
 * <ul>
 *   <li>GET: listar, buscar por correo, mostrar el formulario de registro o de edición.
 *   <li>POST: crear, actualizar y eliminar (operaciones que cambian datos).
 * </ul>
 */
@WebServlet(name = "UsuarioServlet", urlPatterns = "/usuarios")
public class UsuarioServlet extends HttpServlet {

  private static final long serialVersionUID = 1L;
  private static final String RUTA = "/usuarios";
  private static final String VISTA_LISTA = "/WEB-INF/vistas/usuarios/lista.jsp";
  private static final String VISTA_FORMULARIO = "/WEB-INF/vistas/usuarios/formulario.jsp";

  private transient UsuarioDao usuarioDao;

  @Override
  public void init() {
    usuarioDao = new UsuarioDaoJdbc();
  }

  @Override
  protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    String accion = UtilidadesWeb.leerTexto(peticion, "accion");
    try {
      switch (accion) {
        case "nuevo" -> mostrarFormulario(peticion, respuesta, new Usuario(), false);
        case "editar" -> mostrarEdicion(peticion, respuesta);
        default -> listar(peticion, respuesta);
      }
    } catch (IllegalArgumentException | DatosException e) {
      peticion.setAttribute("error", e.getMessage());
      listar(peticion, respuesta);
    }
  }

  @Override
  protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    String accion = UtilidadesWeb.leerTexto(peticion, "accion");
    switch (accion) {
      case "crear" -> crear(peticion, respuesta);
      case "actualizar" -> actualizar(peticion, respuesta);
      case "eliminar" -> eliminar(peticion, respuesta);
      default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida.");
    }
  }

  private void listar(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    String correo = UtilidadesWeb.leerTexto(peticion, "correo").toLowerCase();
    List<Usuario> usuarios;
    if (correo.isEmpty()) {
      usuarios = usuarioDao.listarTodos();
    } else {
      usuarios = usuarioDao.buscarPorCorreo(correo).map(List::of).orElse(List.of());
    }
    peticion.setAttribute("usuarios", usuarios);
    peticion.setAttribute("correoBuscado", correo);
    peticion.getRequestDispatcher(VISTA_LISTA).forward(peticion, respuesta);
  }

  private void mostrarEdicion(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    int idUsuario = UtilidadesWeb.leerEntero(peticion, "id");
    Optional<Usuario> usuario = usuarioDao.buscarPorId(idUsuario);
    if (usuario.isEmpty()) {
      throw new IllegalArgumentException("No existe un usuario con id " + idUsuario + ".");
    }
    mostrarFormulario(peticion, respuesta, usuario.get(), true);
  }

  private void crear(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    Usuario usuario = new Usuario();
    usuario.setNombre(UtilidadesWeb.leerTexto(peticion, "nombre"));
    usuario.setCorreo(UtilidadesWeb.leerTexto(peticion, "correo").toLowerCase());
    String contrasena = peticion.getParameter("contrasena");
    try {
      Validador.validarNombreUsuario(usuario.getNombre());
      Validador.validarCorreo(usuario.getCorreo());
      Validador.validarContrasena(contrasena);
      usuario.setContrasenaHash(CifradoContrasena.cifrar(contrasena));
      int idUsuario = usuarioDao.insertar(usuario);
      UtilidadesWeb.redirigirConMensaje(peticion, respuesta, RUTA, "Usuario " + usuario.getNombre()
          + " registrado con id " + idUsuario + ". Se creó su portafolio con USD 10.000.");
    } catch (IllegalArgumentException | DatosException e) {
      peticion.setAttribute("error", e.getMessage());
      mostrarFormulario(peticion, respuesta, usuario, false);
    }
  }

  private void actualizar(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    Usuario usuario = new Usuario();
    try {
      usuario.setIdUsuario(UtilidadesWeb.leerEntero(peticion, "id"));
      usuario.setNombre(UtilidadesWeb.leerTexto(peticion, "nombre"));
      usuario.setCorreo(UtilidadesWeb.leerTexto(peticion, "correo").toLowerCase());
      BigDecimal saldo = UtilidadesWeb.leerDecimal(peticion, "saldo", "El saldo");
      usuario.setSaldoEducativo(saldo);
      Validador.validarNombreUsuario(usuario.getNombre());
      Validador.validarCorreo(usuario.getCorreo());
      Validador.validarNoNegativo(saldo, "El saldo");
      if (!usuarioDao.actualizar(usuario)) {
        throw new IllegalArgumentException("El usuario ya no existe.");
      }
      UtilidadesWeb.redirigirConMensaje(peticion, respuesta, RUTA,
          "Usuario " + usuario.getNombre() + " actualizado.");
    } catch (IllegalArgumentException | DatosException e) {
      peticion.setAttribute("error", e.getMessage());
      mostrarFormulario(peticion, respuesta, usuario, true);
    }
  }

  private void eliminar(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    try {
      int idUsuario = UtilidadesWeb.leerEntero(peticion, "id");
      if (!usuarioDao.eliminar(idUsuario)) {
        throw new IllegalArgumentException("El usuario ya no existe.");
      }
      UtilidadesWeb.redirigirConMensaje(peticion, respuesta, RUTA,
          "Usuario eliminado junto con su portafolio y sus operaciones.");
    } catch (IllegalArgumentException | DatosException e) {
      peticion.setAttribute("error", e.getMessage());
      listar(peticion, respuesta);
    }
  }

  private void mostrarFormulario(HttpServletRequest peticion, HttpServletResponse respuesta,
      Usuario usuario, boolean esEdicion) throws ServletException, IOException {
    peticion.setAttribute("usuario", usuario);
    peticion.setAttribute("esEdicion", esEdicion);
    peticion.getRequestDispatcher(VISTA_FORMULARIO).forward(peticion, respuesta);
  }
}
