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
        if (number >= 100) {
            int hundreds = number / 100;
            int rest = number % 100;
            String prefix = hundreds == 1 ? "cent" : SMALL_NUMBERS[hundreds] + " cent";
            if (rest == 0) {
                return hundreds == 1 ? prefix : prefix + "s";
            }
            return prefix + " " + belowHundred(rest);
        }
        return belowHundred(number);
    }

    private static String belowHundred(int number) {
        if (number <= 16) {
            return SMALL_NUMBERS[number];
        }
        int tens = number / 10;
        int units = number % 10;
        if (units == 0) {
            return TENS[tens];
        }
        return TENS[tens] + joiner(units) + SMALL_NUMBERS[units];
    }

    /** "-et-" devant "un" (vingt-et-un), "-" sinon (vingt-deux, dix-sept). */
    private static String joiner(int units) {
        return units == 1 ? "-et-" : "-";
    }
}
