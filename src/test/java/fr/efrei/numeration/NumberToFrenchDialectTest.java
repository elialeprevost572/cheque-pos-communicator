package fr.efrei.numeration;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NumberToFrenchDialectTest {

    @ParameterizedTest(name = "France {0} -> {1}")
    @CsvSource({
            "70, soixante-dix",
            "71, soixante-et-onze",
            "72, soixante-douze",
            "76, soixante-seize",
            "77, soixante-dix-sept",
            "79, soixante-dix-neuf",
            "60, soixante",
            "61, soixante-et-un",
            "69, soixante-neuf"
    })
    void francePrefersSoixanteDixForSeventies(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number, Dialect.FRANCE));
    }

    @ParameterizedTest(name = "France {0} -> {1}")
    @CsvSource({
            "90, quatre-vingt-dix",
            "91, quatre-vingt-onze",
            "92, quatre-vingt-douze",
            "97, quatre-vingt-dix-sept",
            "99, quatre-vingt-dix-neuf"
    })
    void franceUsesQuatreVingtDixForNineties(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number, Dialect.FRANCE));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "80, quatre-vingts",
            "81, quatre-vingt-un",
            "82, quatre-vingt-deux",
            "88, quatre-vingt-huit",
            "89, quatre-vingt-neuf",
            "180, cent quatre-vingts",
            "280, deux cent quatre-vingts",
            "1080, mille quatre-vingts",
            "80000, quatre-vingt mille",
            "81000, quatre-vingt-un mille",
            "280000, deux cent quatre-vingt mille",
            "80080, quatre-vingt mille quatre-vingts"
    })
    void quatreVingtTakesAnSOnlyWhenItEndsTheNumber(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number, Dialect.FRANCE));
        assertEquals(expected, NumberToFrench.toWords(number, Dialect.BELGIAN));
    }
}
