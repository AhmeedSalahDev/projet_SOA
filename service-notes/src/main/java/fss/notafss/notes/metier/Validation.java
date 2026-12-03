package fss.notafss.notes.metier;

import fss.notafss.notes.exception.ApiException;

import java.util.List;
import java.util.regex.Pattern;

/** Règles de validation des entrées : toute violation donne une erreur 400 avec un message clair. */
public final class Validation {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern MATRICULE = Pattern.compile("^[0-9]{8}$");
    private static final Pattern CODE_MATIERE = Pattern.compile("^[A-Z]{3}[0-9]{3}$");

    private Validation() {
    }

    public static String obligatoire(String champ, String valeur) {
        if (valeur == null || valeur.isBlank()) {
            throw new ApiException(400, "Le champ « " + champ + " » est obligatoire.");
        }
        return valeur.trim();
    }

    public static void email(String email) {
        if (email == null || !EMAIL.matcher(email).matches()) {
            throw new ApiException(400, "Email invalide : " + email);
        }
    }

    public static void matricule(String matricule) {
        if (matricule == null || !MATRICULE.matcher(matricule).matches()) {
            throw new ApiException(400, "Le matricule doit contenir exactement 8 chiffres.");
        }
    }

    public static void codeMatiere(String code) {
        if (code == null || !CODE_MATIERE.matcher(code).matches()) {
            throw new ApiException(400, "Code matière invalide (format attendu : 3 lettres majuscules + 3 chiffres, ex. SOA301).");
        }
    }

    public static void coefficient(double coefficient) {
        if (coefficient < 1 || coefficient > 5) {
            throw new ApiException(400, "Le coefficient doit être compris entre 1 et 5.");
        }
    }

    public static void note(Double valeur) {
        if (valeur == null) {
            throw new ApiException(400, "La valeur de la note est obligatoire.");
        }
        if (valeur.isNaN() || valeur < 0 || valeur > 20) {
            throw new ApiException(400, "La note doit être comprise entre 0 et 20 (reçu : " + valeur + ").");
        }
    }

    /** Niveaux du Cadre européen commun de référence pour les langues, du plus faible au plus fort. */
    public static final List<String> NIVEAUX_CECRL = List.of("A1", "A2", "B1", "B2", "C1", "C2");

    /** Renvoie le niveau normalisé (majuscules) ou lève 400 s'il n'est pas dans A1..C2. */
    public static String niveauCecrl(String niveau) {
        String n = niveau == null ? "" : niveau.trim().toUpperCase();
        if (!NIVEAUX_CECRL.contains(n)) {
            throw new ApiException(400, "Niveau de langue invalide : « " + niveau + " » (A1, A2, B1, B2, C1 ou C2).");
        }
        return n;
    }

    /** Deux noms de langue désignent la même langue (casse et espaces ignorés). */
    public static boolean memeLangue(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }
}
