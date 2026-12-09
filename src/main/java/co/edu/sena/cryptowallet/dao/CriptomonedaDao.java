package co.edu.sena.cryptowallet.dao;

import co.edu.sena.cryptowallet.modelo.Criptomoneda;
import java.util.List;
import java.util.Optional;

/** Operaciones CRUD sobre el catálogo de criptomonedas. */
public interface CriptomonedaDao {

  /**
   * Agrega una criptomoneda al catálogo.
   *
   * @return identificador generado por la base de datos
   */
  int insertar(Criptomoneda criptomoneda);

  /** Consulta todas las criptomonedas ordenadas por identificador. */
  List<Criptomoneda> listarTodas();

  /** Consulta una criptomoneda por su identificador. */
  Optional<Criptomoneda> buscarPorId(int idCripto);

  /** Consulta una criptomoneda por su símbolo (BTC, ETH...). */
  Optional<Criptomoneda> buscarPorSimbolo(String simbolo);

  /**
   * Actualiza el nombre, el símbolo y el precio de una criptomoneda.
   *
   * @return {@code true} si la criptomoneda existía y se actualizó
   */
  boolean actualizar(Criptomoneda criptomoneda);

  /**
   * Elimina una criptomoneda. No se permite si tiene posiciones u operaciones asociadas.
   *
   * @return {@code true} si la criptomoneda existía y se eliminó
   */
  boolean eliminar(int idCripto);
}
