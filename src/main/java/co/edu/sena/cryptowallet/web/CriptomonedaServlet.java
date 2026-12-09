package co.edu.sena.cryptowallet.web;

import co.edu.sena.cryptowallet.dao.CriptomonedaDao;
import co.edu.sena.cryptowallet.dao.jdbc.CriptomonedaDaoJdbc;
import co.edu.sena.cryptowallet.excepcion.DatosException;
import co.edu.sena.cryptowallet.modelo.Criptomoneda;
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
 * Controlador del catálogo de criptomonedas.
 *
 * <ul>
 *   <li>GET: listar, buscar por símbolo, mostrar el formulario para agregar o editar.
 *   <li>POST: crear, actualizar y eliminar.
 * </ul>
 */
@WebServlet(name = "CriptomonedaServlet", urlPatterns = "/criptomonedas")
public class CriptomonedaServlet extends HttpServlet {

  private static final long serialVersionUID = 1L;
  private static final String RUTA = "/criptomonedas";
  private static final String VISTA_LISTA = "/WEB-INF/vistas/criptomonedas/lista.jsp";
  private static final String VISTA_FORMULARIO = "/WEB-INF/vistas/criptomonedas/formulario.jsp";

  private transient CriptomonedaDao criptomonedaDao;

  @Override
  public void init() {
    criptomonedaDao = new CriptomonedaDaoJdbc();
  }

  @Override
  protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    String accion = UtilidadesWeb.leerTexto(peticion, "accion");
    try {
      switch (accion) {
        case "nuevo" -> mostrarFormulario(peticion, respuesta, new Criptomoneda(), false);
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
      case "crear" -> guardar(peticion, respuesta, false);
      case "actualizar" -> guardar(peticion, respuesta, true);
      case "eliminar" -> eliminar(peticion, respuesta);
      default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida.");
    }
  }

  private void listar(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    String simbolo = UtilidadesWeb.leerTexto(peticion, "simbolo").toUpperCase();
    List<Criptomoneda> criptomonedas;
    if (simbolo.isEmpty()) {
      criptomonedas = criptomonedaDao.listarTodas();
    } else {
      criptomonedas = criptomonedaDao.buscarPorSimbolo(simbolo).map(List::of).orElse(List.of());
    }
    peticion.setAttribute("criptomonedas", criptomonedas);
    peticion.setAttribute("simboloBuscado", simbolo);
    peticion.getRequestDispatcher(VISTA_LISTA).forward(peticion, respuesta);
  }

  private void mostrarEdicion(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    int idCripto = UtilidadesWeb.leerEntero(peticion, "id");
    Optional<Criptomoneda> criptomoneda = criptomonedaDao.buscarPorId(idCripto);
    if (criptomoneda.isEmpty()) {
      throw new IllegalArgumentException("No existe una criptomoneda con id " + idCripto + ".");
    }
    mostrarFormulario(peticion, respuesta, criptomoneda.get(), true);
  }

  private void guardar(HttpServletRequest peticion, HttpServletResponse respuesta,
      boolean esEdicion) throws ServletException, IOException {
    Criptomoneda criptomoneda = new Criptomoneda();
    try {
      if (esEdicion) {
        criptomoneda.setIdCripto(UtilidadesWeb.leerEntero(peticion, "id"));
      }
      criptomoneda.setNombre(UtilidadesWeb.leerTexto(peticion, "nombre"));
      criptomoneda.setSimbolo(UtilidadesWeb.leerTexto(peticion, "simbolo").toUpperCase());
      BigDecimal precio = UtilidadesWeb.leerDecimal(peticion, "precio", "El precio");
      criptomoneda.setPrecioActual(precio);
      Validador.validarNombreCripto(criptomoneda.getNombre());
      Validador.validarSimbolo(criptomoneda.getSimbolo());
      Validador.validarNoNegativo(precio, "El precio");

      String mensaje;
      if (esEdicion) {
        if (!criptomonedaDao.actualizar(criptomoneda)) {
          throw new IllegalArgumentException("La criptomoneda ya no existe.");
        }
        mensaje = "Criptomoneda " + criptomoneda.getSimbolo() + " actualizada.";
      } else {
        int idCripto = criptomonedaDao.insertar(criptomoneda);
        mensaje =
            "Criptomoneda " + criptomoneda.getSimbolo() + " agregada con id " + idCripto + ".";
      }
      UtilidadesWeb.redirigirConMensaje(peticion, respuesta, RUTA, mensaje);
    } catch (IllegalArgumentException | DatosException e) {
      peticion.setAttribute("error", e.getMessage());
      mostrarFormulario(peticion, respuesta, criptomoneda, esEdicion);
    }
  }

  private void eliminar(HttpServletRequest peticion, HttpServletResponse respuesta)
      throws ServletException, IOException {
    try {
      int idCripto = UtilidadesWeb.leerEntero(peticion, "id");
      if (!criptomonedaDao.eliminar(idCripto)) {
        throw new IllegalArgumentException("La criptomoneda ya no existe.");
      }
      UtilidadesWeb.redirigirConMensaje(peticion, respuesta, RUTA, "Criptomoneda eliminada.");
    } catch (IllegalArgumentException | DatosException e) {
      peticion.setAttribute("error", e.getMessage());
      listar(peticion, respuesta);
    }
  }

  private void mostrarFormulario(HttpServletRequest peticion, HttpServletResponse respuesta,
      Criptomoneda criptomoneda, boolean esEdicion) throws ServletException, IOException {
    peticion.setAttribute("criptomoneda", criptomoneda);
    peticion.setAttribute("esEdicion", esEdicion);
    peticion.getRequestDispatcher(VISTA_FORMULARIO).forward(peticion, respuesta);
  }
}
