package co.edu.sena.cryptowallet.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Cifra contraseñas con PBKDF2 (incluido en Java) para no guardarlas en texto plano.
 *
 * <p>Formato guardado: {@code pbkdf2$iteraciones$salBase64$hashBase64}.
 */
public final class CifradoContrasena {

  private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
  private static final int ITERACIONES = 120_000;
  private static final int LONGITUD_SAL_BYTES = 16;
  private static final int LONGITUD_HASH_BITS = 256;
  private static final SecureRandom GENERADOR_ALEATORIO = new SecureRandom();

  private CifradoContrasena() {
    // Clase de utilidad: no se instancia.
  }

  /** Cifra una contraseña con una sal aleatoria. */
  public static String cifrar(String contrasena) {
    byte[] sal = new byte[LONGITUD_SAL_BYTES];
    GENERADOR_ALEATORIO.nextBytes(sal);
    byte[] hash = calcularHash(contrasena.toCharArray(), sal, ITERACIONES);
    Base64.Encoder codificador = Base64.getEncoder();
    return "pbkdf2$" + ITERACIONES + "$" + codificador.encodeToString(sal) + "$"
        + codificador.encodeToString(hash);
  }

  /** Comprueba si una contraseña coincide con un valor cifrado por {@link #cifrar(String)}. */
  public static boolean verificar(String contrasena, String valorCifrado) {
    String[] partes = valorCifrado.split("\\$");
    if (partes.length != 4 || !"pbkdf2".equals(partes[0])) {
      return false;
    }
    int iteraciones = Integer.parseInt(partes[1]);
    byte[] sal = Base64.getDecoder().decode(partes[2]);
    byte[] hashEsperado = Base64.getDecoder().decode(partes[3]);
    byte[] hashCalculado = calcularHash(contrasena.toCharArray(), sal, iteraciones);
    return MessageDigest.isEqual(hashEsperado, hashCalculado);
  }

  private static byte[] calcularHash(char[] contrasena, byte[] sal, int iteraciones) {
    PBEKeySpec especificacion = new PBEKeySpec(contrasena, sal, iteraciones, LONGITUD_HASH_BITS);
    try {
      return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacion).getEncoded();
    } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
      throw new IllegalStateException("No se pudo cifrar la contraseña.", e);
    } finally {
      especificacion.clearPassword();
    }
  }
}
