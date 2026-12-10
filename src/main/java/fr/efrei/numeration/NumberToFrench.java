package fr.efrei.numeration;

/**
 * Transcrit un nombre entier en toutes lettres, en français.
 */
public final class NumberToFrench {

    /** Noms des nombres de 0 à 16, qui n'ont pas de règle de formation. */
    private static final String[] SMALL_NUMBERS = {
            "zéro", "un", "deux", "trois", "quatre", "cinq", "six", "sept", "huit", "neuf",
            "dix", "onze", "douze", "treize", "quatorze", "quinze", "seize"
    };

    private NumberToFrench() {
    }

    public static String toWords(int number) {
        if (number <= 16) {
            return SMALL_NUMBERS[number];
        }
        return "dix-" + SMALL_NUMBERS[number - 10];
    }
}
