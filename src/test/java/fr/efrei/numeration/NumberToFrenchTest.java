package fr.efrei.numeration;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "22, vingt-deux",
            "29, vingt-neuf",
            "34, trente-quatre",
            "47, quarante-sept",
            "56, cinquante-six",
            "69, soixante-neuf",
            "72, septante-deux",
            "88, huitante-huit",
            "99, nonante-neuf"
    })
    void tensWithUnits(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "21, vingt-et-un",
            "31, trente-et-un",
            "41, quarante-et-un",
            "51, cinquante-et-un",
            "61, soixante-et-un",
            "71, septante-et-un",
            "81, huitante-et-un",
            "91, nonante-et-un"
    })
    void etUn(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "100, cent",
            "101, cent un",
            "110, cent dix",
            "111, cent onze",
            "117, cent dix-sept",
            "121, cent vingt-et-un",
            "142, cent quarante-deux",
            "199, cent nonante-neuf"
    })
    void oneHundredToOneHundredNinetyNine(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "200, deux cents",
            "300, trois cents",
            "500, cinq cents",
            "900, neuf cents",
            "201, deux cent un",
            "250, deux cent cinquante",
            "321, trois cent vingt-et-un",
            "580, cinq cent huitante",
            "999, neuf cent nonante-neuf"
    })
    void otherHundreds(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "1000, mille",
            "1001, mille un",
            "1100, mille cent",
            "1999, mille neuf cent nonante-neuf",
            "2000, deux mille",
            "2021, deux mille vingt-et-un",
            "2200, deux mille deux cents",
            "5300, cinq mille trois cents",
            "9000, neuf mille",
            "9999, neuf mille neuf cent nonante-neuf"
    })
    void thousands(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "10000, dix mille",
            "11000, onze mille",
            "21000, vingt-et-un mille",
            "42000, quarante-deux mille",
            "81000, huitante-et-un mille",
            "99999, nonante-neuf mille neuf cent nonante-neuf",
            "100000, cent mille",
            "100001, cent mille un",
            "200000, deux cent mille",
            "300500, trois cent mille cinq cents",
            "321000, trois cent vingt-et-un mille",
            "999999, neuf cent nonante-neuf mille neuf cent nonante-neuf"
    })
    void tensAndHundredsOfThousands(int number, String expected) {
        assertEquals(expected, NumberToFrench.toWords(number));
    }

    @ParameterizedTest(name = "{0} est refusé")
    @ValueSource(ints = {-1, 1_000_000, Integer.MAX_VALUE, Integer.MIN_VALUE})
    void outOfRangeIsRejected(int number) {
        assertThrows(IllegalArgumentException.class, () -> NumberToFrench.toWords(number));
    }
}
