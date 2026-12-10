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
}
