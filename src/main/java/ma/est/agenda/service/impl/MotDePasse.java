package ma.est.agenda.service.impl;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Empreinte de mot de passe PBKDF2-HMAC-SHA256 avec sel aléatoire : "itérations:sel:empreinte". */
final class MotDePasse {

    private static final int ITERATIONS = 120_000;
    private static final int OCTETS_EMPREINTE = 32;
    private static final SecureRandom ALEA = new SecureRandom();

    private MotDePasse() {
    }

    static String hacher(String motDePasse) {
        byte[] sel = new byte[16];
        ALEA.nextBytes(sel);
        byte[] empreinte = pbkdf2(motDePasse, sel, ITERATIONS);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(sel)
                + ":" + Base64.getEncoder().encodeToString(empreinte);
    }

    static boolean verifier(String motDePasse, String stocke) {
        String[] p = stocke.split(":");
        if (p.length != 3) {
            return false;
        }
        byte[] sel = Base64.getDecoder().decode(p[1]);
        byte[] attendu = Base64.getDecoder().decode(p[2]);
        byte[] calcule = pbkdf2(motDePasse, sel, Integer.parseInt(p[0]));
        return MessageDigest.isEqual(attendu, calcule); // comparaison en temps constant
    }

    private static byte[] pbkdf2(String motDePasse, byte[] sel, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(motDePasse.toCharArray(), sel, iterations, OCTETS_EMPREINTE * 8);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
