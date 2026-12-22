package ca.uqam.info.inf5153.externe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ancien calendrier du Registrariat.
 *
 * <p>Code existant qu'on ne peut pas modifier. Les dates sont des chaines
 * AAAA-MM-JJ et un trimestre s'ecrit A2026, H2027 ou E2027.</p>
 */
public class CalendrierRegistrariat {
    private final Map<String, String> debuts = new HashMap<>();
    private final Map<String, String> fins = new HashMap<>();

    /**
     * Cree un calendrier vide.
     */
    public CalendrierRegistrariat() {
    }

    /**
     * Ajoute un trimestre au calendrier.
     *
     * @param trimestre code du trimestre (ex. A2026)
     * @param debut date de debut (AAAA-MM-JJ)
     * @param fin date de fin (AAAA-MM-JJ)
     */
    public void publierTrimestre(String trimestre, String debut, String fin) {
        debuts.put(trimestre, debut);
        fins.put(trimestre, fin);
    }

    /**
     * Donne le trimestre actif a une date.
     *
     * @param date date (AAAA-MM-JJ)
     * @return le code du trimestre, ou null si aucun
     */
    public String trimestreActif(String date) {
        for (String t : debuts.keySet()) {
            if (date.compareTo(debuts.get(t)) >= 0 && date.compareTo(fins.get(t)) <= 0) {
                return t;
            }
        }
        return null;
    }

    /**
     * Donne la date de debut d'un trimestre.
     *
     * @param trimestre code du trimestre
     * @return la date de debut, ou null si le trimestre n'existe pas
     */
    public String debutTrimestre(String trimestre) {
        return debuts.get(trimestre);
    }

    /**
     * Donne la date de fin d'un trimestre.
     *
     * @param trimestre code du trimestre
     * @return la date de fin, ou null si le trimestre n'existe pas
     */
    public String finTrimestre(String trimestre) {
        return fins.get(trimestre);
    }

    /**
     * Donne les trimestres d'une annee scolaire (ex. 2026-2027 : A2026, H2027, E2027).
     *
     * @param anneeDebut annee de l'automne (ex. 2026)
     * @return les codes des trimestres publies
     */
    public List<String> trimestresAnnee(int anneeDebut) {
        List<String> liste = new ArrayList<>();
        String[] codes = {"A" + anneeDebut, "H" + (anneeDebut + 1), "E" + (anneeDebut + 1)};
        for (String code : codes) {
            if (debuts.containsKey(code)) {
                liste.add(code);
            }
        }
        return liste;
    }
}
