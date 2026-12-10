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

    /** Noms des dizaines, indexés par le chiffre des dizaines (formes suisse/belge). */
    private static final String[] TENS = {
            "", "dix", "vingt", "trente", "quarante", "cinquante", "soixante", "septante", "huitante", "nonante"
    };

    private NumberToFrench() {
    }

    public static String toWords(int number) {
        if (number <= 16) {
            return SMALL_NUMBERS[number];
        }
        if (number < 20) {
            return TENS[1] + "-" + SMALL_NUMBERS[number - 10];
        }
        if (number % 10 == 0) {
            return TENS[number / 10];
        }
        return TENS[number / 10] + "-" + SMALL_NUMBERS[number % 10];
    }
}
