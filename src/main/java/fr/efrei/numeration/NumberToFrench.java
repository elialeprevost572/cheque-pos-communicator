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

    private static final String SOIXANTE = "soixante";
    private static final String QUATRE_VINGT = "quatre-vingt";

    private static final int MAX_VALUE = 999_999;

    private NumberToFrench() {
    }

    /**
     * Écrit en toutes lettres un nombre de 0 à 999 999 (formulation suisse : septante, huitante, nonante).
     */
    public static String toWords(int number) {
        return toWords(number, Dialect.SWISS);
    }

    /**
     * Écrit en toutes lettres un nombre de 0 à 999 999, selon la formulation d'un dialecte.
     */
    public static String toWords(int number, Dialect dialect) {
        if (number < 0 || number > MAX_VALUE) {
            throw new IllegalArgumentException("Nombre hors de l'intervalle 0.." + MAX_VALUE + " : " + number);
        }
        int thousands = number / 1000;
        int rest = number % 1000;
        if (thousands == 0) {
            return belowThousand(number, true, dialect);
        }
        // Les milliers réutilisent les règles des centaines et dizaines ; "cent" n'y prend jamais de "s"
        String thousandsWords = thousands == 1 ? "mille" : belowThousand(thousands, false, dialect) + " mille";
        return rest == 0 ? thousandsWords : thousandsWords + " " + belowThousand(rest, true, dialect);
    }

    /**
     * @param terminal {@code true} si ces centaines terminent le nombre : seul cas où "cent" s'accorde
     *                 (deux cents, mais deux cent un et deux cent mille)
     */
    private static String belowThousand(int number, boolean terminal, Dialect dialect) {
        int hundreds = number / 100;
        int rest = number % 100;
        if (hundreds == 0) {
            return belowHundred(rest, terminal, dialect);
        }
        String hundredsWord = hundreds == 1 ? "cent" : SMALL_NUMBERS[hundreds] + " cent";
        if (rest != 0) {
            return hundredsWord + " " + belowHundred(rest, terminal, dialect);
        }
        // "cent" ne prend un "s" que s'il est multiplié et qu'aucun nombre ne le suit
        return hundreds == 1 || !terminal ? hundredsWord : hundredsWord + "s";
    }

    private static String belowHundred(int number, boolean terminal, Dialect dialect) {
        if (number <= 16) {
            return SMALL_NUMBERS[number];
        }
        int tens = number / 10;
        int units = number % 10;
        if (tens == 7 && !dialect.septante()) {
            return SOIXANTE + joiner(units) + belowHundred(10 + units, terminal, dialect);
        }
        if (tens == 8 && !dialect.huitante()) {
            return quatreVingt(units, terminal);
        }
        if (tens == 9 && !dialect.nonante()) {
            return QUATRE_VINGT + "-" + belowHundred(10 + units, terminal, dialect);
        }
        return units == 0 ? TENS[tens] : TENS[tens] + joiner(units) + SMALL_NUMBERS[units];
    }

    /** 80 à 89 : seul "quatre-vingts" prend un "s", et jamais de "-et-" (quatre-vingt-un). */
    private static String quatreVingt(int units, boolean terminal) {
        if (units != 0) {
            return QUATRE_VINGT + "-" + SMALL_NUMBERS[units];
        }
        return terminal ? QUATRE_VINGT + "s" : QUATRE_VINGT;
    }

    /** "-et-" devant "un" (vingt-et-un), "-" sinon (vingt-deux, dix-sept). */
    private static String joiner(int units) {
        return units == 1 ? "-et-" : "-";
    }
}
