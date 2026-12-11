package fr.formation.selenium.core;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/** Navigateurs pris en charge par la {@link DriverFactory}. */
public enum Browser {
    CHROME,
    FIREFOX,
    EDGE;

    /** Convertit « chrome », « Firefox », « EDGE »... en valeur de l'énumération. */
    public static Browser from(String valeur) {
        try {
            return valueOf(valeur.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            String valeursPossibles = Arrays.stream(values())
                    .map(b -> b.name().toLowerCase(Locale.ROOT))
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException(
                    "Navigateur inconnu : '" + valeur + "'. Valeurs possibles : " + valeursPossibles, e);
        }
    }
}
