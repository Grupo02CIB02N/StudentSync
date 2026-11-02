package edu.uni.studentsync.seguridad;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * Derivación de contraseñas con PBKDF2-HMAC-SHA256 y sal aleatoria
 * (OWASP, semana 12). Nunca se guarda la contraseña en texto plano.
 */
public final class Seguridad {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 120_000;
    private static final int BITS_CLAVE = 256;
    private static final int BYTES_SAL = 16;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Seguridad() { }

    /** Genera una sal aleatoria codificada en Base64. */
    public static String generarSal() {
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal);
    }

    /** Calcula el hash Base64 de la contraseña con la sal indicada. */
    public static String hashClave(char[] clave, String salBase64) {
        PBEKeySpec spec = new PBEKeySpec(clave, Base64.getDecoder().decode(salBase64), ITERACIONES, BITS_CLAVE);
        try {
            byte[] hash = SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo derivar la clave", ex);
        } finally {
            spec.clearPassword();
        }
    }

    /** Compara en tiempo constante la contraseña ingresada con el hash guardado. */
    public static boolean verificarClave(char[] clave, String salBase64, String hashGuardado) {
        byte[] calculado = Base64.getDecoder().decode(hashClave(clave, salBase64));
        byte[] guardado = Base64.getDecoder().decode(hashGuardado);
        boolean iguales = MessageDigest.isEqual(calculado, guardado);
        Arrays.fill(calculado, (byte) 0);
        return iguales;
    }
}
