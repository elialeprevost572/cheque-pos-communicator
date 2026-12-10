package fr.efrei.numeration;

/**
 * Transcrit un nombre entier en toutes lettres, en français.
 */
public final class NumberToFrench {

    private static final String[] UP_TO_SIXTEEN = {
            "zéro", "un", "deux", "trois", "quatre", "cinq", "six", "sept", "huit", "neuf",
            "dix", "onze", "douze", "treize", "quatorze", "quinze", "seize"
    };

    private NumberToFrench() {
    }

    public static String toWords(int number) {
        return UP_TO_SIXTEEN[number];
    }
}
