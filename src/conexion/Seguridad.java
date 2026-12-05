/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package conexion;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Seguridad {

    private static final int ITERACIONES = 120000;
    private static final int LONGITUD_CLAVE = 256;

    // Generar contraseña cifrada
    public static String generarHash(char[] contrasena)
            throws Exception {

        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);

        PBEKeySpec spec = new PBEKeySpec(
            contrasena,
            sal,
            ITERACIONES,
            LONGITUD_CLAVE
        );

        byte[] hash = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .getEncoded();

        spec.clearPassword();

        return "pbkdf2$"
                + ITERACIONES + "$"
                + Base64.getEncoder().encodeToString(sal) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    // Verificar contraseña
    public static boolean verificar(
            char[] contrasena,
            String hashGuardado) {

        PBEKeySpec spec = null;

        try {

            String[] partes = hashGuardado.split("\\$");

            if (partes.length != 4 ||
                    !partes[0].equals("pbkdf2")) {
                return false;
            }

            int iteraciones = Integer.parseInt(partes[1]);

            byte[] sal = Base64.getDecoder()
                    .decode(partes[2]);

            byte[] hashEsperado = Base64.getDecoder()
                    .decode(partes[3]);

            spec = new PBEKeySpec(
                contrasena,
                sal,
                iteraciones,
                hashEsperado.length * 8
            );

            byte[] hashCalculado = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .getEncoded();

            return MessageDigest.isEqual(
                hashEsperado,
                hashCalculado
            );

        } catch (Exception e) {

            return false;

        } finally {

            if (spec != null) {
                spec.clearPassword();
            }
        }
    }
}
