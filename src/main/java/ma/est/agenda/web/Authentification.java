package ma.est.agenda.web;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.est.agenda.service.UtilisateurService;

/**
 * Authentification par session + cookies, sans bibliothèque.
 *
 * <ul>
 *   <li><b>Session</b> : après connexion, la session contient l'attribut "utilisateur" (le login).
 *       Le cookie JSESSIONID (géré par Tomcat) l'identifie.</li>
 *   <li><b>Cookie "souvenir"</b> (facultatif) : « login:expiration:signature », signé avec HMAC-SHA256.
 *       Si la session a expiré, un cookie valide ouvre une nouvelle session sans redemander le mot de passe.</li>
 * </ul>
 */
public class Authentification {

    public static final String SESSION = "utilisateur";
    private static final String COOKIE = "souvenir";
    private static final int JOURS = 14;

    private final UtilisateurService service;
    private final byte[] secret;

    public Authentification(UtilisateurService service, byte[] secret) {
        this.service = service;
        this.secret = secret;
    }

    /** Le login de l'utilisateur connecté (session, sinon cookie "souvenir"), ou null. */
    public String courant(HttpServletRequest req) throws SQLException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(SESSION) != null) {
            return (String) session.getAttribute(SESSION);
        }
        String login = loginDuCookie(req);
        if (login != null && service.existe(login)) {
            ouvrirSession(req, login);
            return login;
        }
        return null;
    }

    /** Ouvre la session (nouvel identifiant) et, si demandé, pose le cookie "souvenir". */
    public void connecter(HttpServletRequest req, HttpServletResponse resp, String login, boolean souvenir) {
        ouvrirSession(req, login);
        if (souvenir) {
            long expiration = System.currentTimeMillis() / 1000 + JOURS * 24L * 3600;
            String valeur = login + ":" + expiration + ":" + signer(login + ":" + expiration);
            poserCookie(req, resp, valeur, JOURS * 24 * 3600);
        }
    }

    /** Détruit la session et efface le cookie "souvenir". */
    public void deconnecter(HttpServletRequest req, HttpServletResponse resp) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        poserCookie(req, resp, "", 0);
    }

    private void ouvrirSession(HttpServletRequest req, String login) {
        if (req.getSession(false) != null) {
            req.changeSessionId(); // nouvel identifiant à la connexion : empêche la fixation de session
        }
        req.getSession(true).setAttribute(SESSION, login);
    }

    /** Login contenu dans le cookie s'il est authentique et non expiré, sinon null. */
    private String loginDuCookie(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie c : cookies) {
            if (!COOKIE.equals(c.getName())) {
                continue;
            }
            String v = c.getValue();
            int derniere = v.lastIndexOf(':');
            int premiere = v.indexOf(':');
            if (premiere <= 0 || derniere == premiere) {
                return null;
            }
            String donnees = v.substring(0, derniere);
            String signature = v.substring(derniere + 1);
            boolean authentique = MessageDigest.isEqual(
                    signer(donnees).getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8));
            if (!authentique) {
                return null;
            }
            try {
                long expiration = Long.parseLong(donnees.substring(donnees.lastIndexOf(':') + 1));
                return expiration > System.currentTimeMillis() / 1000
                        ? donnees.substring(0, donnees.lastIndexOf(':')) : null;
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /** Set-Cookie écrit à la main pour ajouter SameSite=Lax (absent de l'API Servlet 5). */
    private void poserCookie(HttpServletRequest req, HttpServletResponse resp, String valeur, int dureeSecondes) {
        String chemin = req.getContextPath().isEmpty() ? "/" : req.getContextPath();
        resp.addHeader("Set-Cookie", COOKIE + "=" + valeur + "; Max-Age=" + dureeSecondes
                + "; Path=" + chemin + "; HttpOnly; SameSite=Lax" + (req.isSecure() ? "; Secure" : ""));
    }

    private String signer(String donnees) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(donnees.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
