package co.edu.sena.cryptowallet.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Usuario de la plataforma. Corresponde a la tabla {@code usuario}. */
public class Usuario {

  /** Saldo educativo con el que empieza cada usuario nuevo (USD simulados). */
  public static final BigDecimal SALDO_INICIAL = new BigDecimal("10000.00");

  private static final DateTimeFormatter FORMATO_FECHA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

  private int idUsuario;
  private String nombre;
  private String correo;
  private String contrasenaHash;
  private BigDecimal saldoEducativo;
  private LocalDateTime fechaRegistro;

  public Usuario() {
    this.saldoEducativo = SALDO_INICIAL;
  }

  public Usuario(String nombre, String correo, String contrasenaHash) {
    this();
    this.nombre = nombre;
    this.correo = correo;
    this.contrasenaHash = contrasenaHash;
  }

  public int getIdUsuario() {
    return idUsuario;
  }

  public void setIdUsuario(int idUsuario) {
    this.idUsuario = idUsuario;
  }

  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public String getCorreo() {
    return correo;
  }

  public void setCorreo(String correo) {
    this.correo = correo;
  }

  public String getContrasenaHash() {
    return contrasenaHash;
  }

  public void setContrasenaHash(String contrasenaHash) {
    this.contrasenaHash = contrasenaHash;
  }

  public BigDecimal getSaldoEducativo() {
    return saldoEducativo;
  }

  public void setSaldoEducativo(BigDecimal saldoEducativo) {
    this.saldoEducativo = saldoEducativo;
  }

  public LocalDateTime getFechaRegistro() {
    return fechaRegistro;
  }

  public void setFechaRegistro(LocalDateTime fechaRegistro) {
    this.fechaRegistro = fechaRegistro;
  }

  /** Fecha de registro lista para mostrar en las páginas JSP (dd/MM/yyyy HH:mm). */
  public String getFechaRegistroTexto() {
    return fechaRegistro == null ? "" : fechaRegistro.format(FORMATO_FECHA);
  }

  @Override
  public String toString() {
    return "Usuario{id=" + idUsuario + ", nombre='" + nombre + "', correo='" + correo
        + "', saldo=" + saldoEducativo + "}";
  }
}
