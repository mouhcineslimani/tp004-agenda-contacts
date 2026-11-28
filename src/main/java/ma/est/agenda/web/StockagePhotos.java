package ma.est.agenda.web;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;
import ma.est.agenda.exception.ValidationException;

/** Enregistre les photos sur le disque (hors de l'application, elles survivent au redéploiement). */
public class StockagePhotos {

    public static final long TAILLE_MAX = 2 * 1024 * 1024; // 2 Mo

    /** Nom généré par nous : uuid + extension. Sert aussi à refuser tout autre nom (sécurité). */
    private static final Pattern NOM_VALIDE =
            Pattern.compile("[0-9a-f]{32}\\.(jpg|png|gif|webp)");

    private final Path dossier;

    public StockagePhotos(Path dossier) {
        this.dossier = dossier;
        try {
            Files.createDirectories(dossier);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de créer le dossier " + dossier, e);
        }
    }

    /**
     * Enregistre la photo envoyée par le formulaire (champ "photo").
     *
     * @return le nom du fichier créé, ou null si aucun fichier n'a été choisi
     * @throws ValidationException si ce n'est pas une image JPEG/PNG/GIF/WebP ou si elle dépasse 2 Mo
     */
    public String enregistrer(HttpServletRequest req) throws ValidationException, IOException {
        String type = req.getContentType();
        if (type == null || !type.toLowerCase().startsWith("multipart/")) {
            return null;
        }
        Part part;
        try {
            part = req.getPart("photo");
        } catch (IllegalStateException e) { // taille maximale dépassée
            throw new ValidationException("Image trop grande (2 Mo maximum).");
        } catch (ServletException e) {
            throw new IOException(e);
        }
        if (part == null || part.getSize() == 0) {
            return null;
        }
        if (part.getSize() > TAILLE_MAX) {
            throw new ValidationException("Image trop grande (2 Mo maximum).");
        }
        byte[] octets;
        try (InputStream in = part.getInputStream()) {
            octets = in.readAllBytes();
        }
        String extension = extension(octets);
        if (extension == null) {
            throw new ValidationException("Format d'image non supporté (JPEG, PNG, GIF ou WebP).");
        }
        String nom = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Files.write(dossier.resolve(nom), octets);
        return nom;
    }

    /** Chemin du fichier, ou null si le nom n'est pas un nom valide généré par nous. */
    public Path chemin(String nom) {
        if (nom == null || !NOM_VALIDE.matcher(nom).matches()) {
            return null;
        }
        return dossier.resolve(nom);
    }

    /** Supprime le fichier s'il existe (sans erreur sinon). */
    public void supprimer(String nom) {
        Path p = chemin(nom);
        if (p != null) {
            try {
                Files.deleteIfExists(p);
            } catch (IOException e) {
                // pas grave : un fichier orphelin reste sur le disque
            }
        }
    }

    public static String typeMime(String nom) {
        if (nom.endsWith(".png")) {
            return "image/png";
        }
        if (nom.endsWith(".gif")) {
            return "image/gif";
        }
        if (nom.endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }

    /** Détermine le format d'après les premiers octets (et non d'après le nom envoyé par le client). */
    private static String extension(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (b.length >= 4 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "png";
        }
        if (b.length >= 4 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') {
            return "gif";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "webp";
        }
        return null;
    }
}
