package co.edu.sena.cryptowallet.modelo;

import java.math.BigDecimal;

/** Criptomoneda disponible para simular operaciones. Tabla {@code criptomoneda}. */
public class Criptomoneda {

  private int idCripto;
  private String nombre;
  private String simbolo;
  private BigDecimal precioActual;

  public Criptomoneda() {
    // Constructor vacío para crear el objeto a partir de un ResultSet.
  }

  public Criptomoneda(String nombre, String simbolo, BigDecimal precioActual) {
    this.nombre = nombre;
    this.simbolo = simbolo;
    this.precioActual = precioActual;
  }

  public int getIdCripto() {
    return idCripto;
  }

  public void setIdCripto(int idCripto) {
    this.idCripto = idCripto;
  }

  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public String getSimbolo() {
    return simbolo;
  }

  public void setSimbolo(String simbolo) {
    this.simbolo = simbolo;
  }

  public BigDecimal getPrecioActual() {
    return precioActual;
  }

  public void setPrecioActual(BigDecimal precioActual) {
    this.precioActual = precioActual;
  }

  @Override
  public String toString() {
    return "Criptomoneda{id=" + idCripto + ", nombre='" + nombre + "', simbolo='" + simbolo
        + "', precio=" + precioActual + "}";
  }
}
