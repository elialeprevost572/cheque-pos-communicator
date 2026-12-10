package fr.efrei.numeration;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NumberToFrenchTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "0, zéro",
            "1, un",
            "2, deux",
            "3, trois",
            "4, quatre",
            "5, cinq",
            "6, six",
            "7, sept",
            "8, huit",
            "9, neuf",
            "10, dix",
            "11, onze",
            "12, douze",
            "13, treize",
            "14, quatorze",
            "15, quinze",
            "16, seize"
    })
    void zeroToSixteen(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "17, dix-sept",
            "18, dix-huit",
            "19, dix-neuf"
    })
    void seventeenToNineteen(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "20, vingt",
            "30, trente",
            "40, quarante",
            "50, cinquante",
            "60, soixante",
            "70, septante",
            "80, huitante",
            "90, nonante"
    })
    void roundTens(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number));
    }
}
