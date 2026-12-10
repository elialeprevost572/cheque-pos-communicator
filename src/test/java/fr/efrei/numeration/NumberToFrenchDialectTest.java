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
}
