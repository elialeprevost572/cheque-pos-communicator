package fr.efrei.cheque;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PosCommunicatorTest {

    /** "Aujourd'hui" pour tous les tests : 2026-12-10. */
    private static final Instant NOW = Instant.parse("2026-12-10T10:00:00Z");
    private static final int TIMEOUT_MS = 1000;

    /** Horloge qui avance de 1 ms à chaque lecture, pour simuler l'écoulement du temps. */
    private static final class TickingClock extends Clock {
        private long millis = NOW.toEpochMilli();

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return Instant.ofEpochMilli(millis++);
        }
    }

    private PosChannel channel;
    private PosCommunicator communicator;

    @BeforeEach
    void setUp() {
        channel = mock(PosChannel.class);
        when(channel.open()).thenReturn(true);
        communicator = new PosCommunicator(channel, new TickingClock(), TIMEOUT_MS);
    }

    /** Programme le canal : renvoie les octets de la trame, puis -1 (rien à lire) indéfiniment. */
    private void respondWith(String frame) throws IOException {
        byte[] bytes = frame.getBytes(StandardCharsets.US_ASCII);
        Integer[] values = new Integer[bytes.length + 1];
        for (int i = 0; i < bytes.length; i++) {
            values[i] = (int) bytes[i];
        }
        values[bytes.length] = -1;
        when(channel.read()).thenReturn(values[0], java.util.Arrays.copyOfRange(values, 1, values.length));
    }

    private PosException fetchExpectingError() {
        return assertThrows(PosException.class, () -> communicator.fetch_cheque_data());
    }

    // ---------- Cas nominaux ----------

    @Test
    void nominalFrameReturnsChequeData() throws Exception {
        respondWith("OK;2026-11-16;145.50\n");

        ChequeData data = communicator.fetch_cheque_data();

        assertEquals(LocalDate.of(2026, 11, 16), data.date());
        assertEquals(new BigDecimal("145.50"), data.montant());
    }

    @Test
    void sendsExactRequestThenClosesChannelInOrder() throws Exception {
        respondWith("OK;2026-11-16;145.50\n");

        communicator.fetch_cheque_data();

        InOrder order = inOrder(channel);
        order.verify(channel).open();
        order.verify(channel).write("GET_CHEQUE_DATA\n".getBytes(StandardCharsets.US_ASCII));
        order.verify(channel, org.mockito.Mockito.atLeastOnce()).read();
        order.verify(channel).close();
    }

    @Test
    void stopsReadingAtNewline() throws Exception {
        respondWith("OK;2026-11-16;145.50\nGARBAGE");

        ChequeData data = communicator.fetch_cheque_data();

        assertEquals(new BigDecimal("145.50"), data.montant());
        // 20 caractères + '\n' = 21 lectures, aucune de plus
        verify(channel, times(21)).read();
    }

    @Test
    void acceptsFrameAfterSomeEmptyReads() throws Exception {
        byte[] frame = "OK;2026-11-16;10.00\n".getBytes(StandardCharsets.US_ASCII);
        Integer[] rest = new Integer[frame.length + 2];
        rest[0] = -1;
        rest[1] = -1;
        for (int i = 0; i < frame.length; i++) {
            rest[i + 2] = (int) frame[i];
        }
        when(channel.read()).thenReturn(-1, rest);

        assertEquals(new BigDecimal("10.00"), communicator.fetch_cheque_data().montant());
    }

    // ---------- Montants ----------

    @ParameterizedTest
    @CsvSource({"0.01", "1", "1.5", "99999.99", "145.50"})
    void validAmountsAreAccepted(String amount) throws Exception {
        respondWith("OK;2026-11-16;" + amount + "\n");

        assertEquals(new BigDecimal(amount), communicator.fetch_cheque_data().montant());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-1.00", "-0.01"})
    void nonPositiveAmountIsRejected(String amount) throws Exception {
        respondWith("OK;2026-11-16;" + amount + "\n");

        PosException e = fetchExpectingError();

        assertEquals("ERR_INVALID_AMOUNT", e.getCode());
        assertTrue(e.getMessage().contains("hors limites"));
    }

    @Test
    void amountWithMoreThanTwoDecimalsIsRejected() throws Exception {
        respondWith("OK;2026-11-16;1.234\n");

        assertEquals("ERR_INVALID_AMOUNT", fetchExpectingError().getCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "145,50", "12.5.0", " ", "NaN", "1 000"})
    void nonNumericAmountIsRejected(String amount) throws Exception {
        respondWith("OK;2026-11-16;" + amount + "\n");

        PosException e = fetchExpectingError();

        assertEquals("ERR_INVALID_AMOUNT", e.getCode());
        assertTrue(e.getMessage().contains("Montant invalide"));
        assertInstanceOf(NumberFormatException.class, e.getCause());
    }

    // ---------- Dates ----------

    @ParameterizedTest
    @ValueSource(strings = {"2024-02-29", "2026-12-09", "2026-12-10", "2000-01-01", "1999-12-31"})
    void validDatesAreAccepted(String date) throws Exception {
        respondWith("OK;" + date + ";10.00\n");

        assertEquals(LocalDate.parse(date), communicator.fetch_cheque_data().date());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2025-02-29", "2026-02-30", "2026-04-31", "2026-13-01", "2026-00-10",
            "2026-11-00", "2026-11-32", "26-11-16", "2026-1-5", "16/11/2026", "20261116", "hier", " "})
    void invalidCalendarDatesAreRejected(String date) throws Exception {
        respondWith("OK;" + date + ";10.00\n");

        PosException e = fetchExpectingError();

        assertEquals("ERR_INVALID_DATE", e.getCode());
        assertTrue(e.getMessage().contains("Date invalide"));
        assertInstanceOf(java.time.format.DateTimeParseException.class, e.getCause());
    }

    @Test
    void tomorrowIsRejectedAsFutureDate() throws Exception {
        respondWith("OK;2026-12-11;10.00\n");

        PosException e = fetchExpectingError();

        assertEquals("ERR_INVALID_DATE", e.getCode());
        assertTrue(e.getMessage().contains("futur"));
    }

    @Test
    void farFutureDateIsRejected() throws Exception {
        respondWith("OK;9999-12-31;10.00\n");

        assertEquals("ERR_INVALID_DATE", fetchExpectingError().getCode());
    }

    @Test
    void dateIsValidatedBeforeAmount() throws Exception {
        respondWith("OK;2026-13-01;abc\n");

        assertEquals("ERR_INVALID_DATE", fetchExpectingError().getCode());
    }

    // ---------- Erreurs de la caisse ----------

    @Test
    void noTransactionError() throws Exception {
        respondWith("ERR_NO_TRANSACTION\n");

        PosException e = fetchExpectingError();

        assertEquals("ERR_NO_TRANSACTION", e.getCode());
        assertTrue(e.getMessage().contains("Aucun paiement"));
    }

    @Test
    void busyError() throws Exception {
        respondWith("ERR_BUSY\n");

        PosException e = fetchExpectingError();

        assertEquals("ERR_BUSY", e.getCode());
        assertTrue(e.getMessage().contains("occup"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ERR_BUSY \n", "err_busy\n", "ERR_BUSY;1\n", "ERR_NO_TRANSACTION;\n",
            "ERR_UNKNOWN\n", "ERR_NO\n"})
    void unknownOrAlteredErrorFramesAreMalformed(String frame) throws Exception {
        respondWith(frame);

        assertEquals("ERR_MALFORMED", fetchExpectingError().getCode());
    }

    // ---------- Trames corrompues ----------

    @Test
    void emptyLineIsRejected() throws Exception {
        respondWith("\n");

        PosException e = fetchExpectingError();

        assertEquals("ERR_MALFORMED", e.getCode());
        assertTrue(e.getMessage().contains("vide"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "OK\n",
            "OK;\n",
            "OK;2026-11-16\n",
            "OK;2026-11-16;\n",
            "OK;;\n",
            "OK;;;\n",
            "OK;2026-11-16;145.50;EXTRA\n",
            "KO;2026-11-16;145.50\n",
            "ok;2026-11-16;145.50\n",
            " OK;2026-11-16;145.50\n",
            "2026-11-16;145.50\n",
            "OK,2026-11-16,145.50\n",
            "GET_CHEQUE_DATA\n",
            ";\n",
            "garbage\n"})
    void malformedFramesAreRejected(String frame) throws Exception {
        respondWith(frame);

        PosException e = fetchExpectingError();

        assertEquals("ERR_MALFORMED", e.getCode());
        assertTrue(e.getMessage().startsWith("Trame malform"));
    }

    @Test
    void carriageReturnLeftInFrameCorruptsTheAmount() throws Exception {
        respondWith("OK;2026-11-16;145.50\r\n");

        assertEquals("ERR_INVALID_AMOUNT", fetchExpectingError().getCode());
    }

    @Test
    void overlongFrameIsRejected() throws Exception {
        respondWith("OK;2026-11-16;" + "9".repeat(200) + "\n");

        PosException e = fetchExpectingError();

        assertEquals("ERR_MALFORMED", e.getCode());
        assertTrue(e.getMessage().contains("trop longue"));
    }

    @Test
    void frameOfMaximumLengthIsStillParsed() throws Exception {
        // 128 caractères exactement : "OK;2026-11-16;" (14) + 113 chiffres + "x" -> montant invalide, mais pas "trop longue"
        respondWith("OK;2026-11-16;" + "9".repeat(113) + "x\n");

        PosException e = fetchExpectingError();

        assertEquals("ERR_INVALID_AMOUNT", e.getCode());
    }

    @Test
    void frameOneByteOverMaximumLengthIsTooLong() throws Exception {
        respondWith("OK;2026-11-16;" + "9".repeat(115) + "\n");

        PosException e = fetchExpectingError();

        assertEquals("ERR_MALFORMED", e.getCode());
        assertTrue(e.getMessage().contains("trop longue"));
    }

    // ---------- Timeout ----------

    @Test
    void noResponseTimesOut() throws Exception {
        when(channel.read()).thenReturn(-1);

        PosException e = fetchExpectingError();

        assertEquals("ERR_TIMEOUT", e.getCode());
        assertTrue(e.getMessage().contains("Aucune réponse"));
    }

    @Test
    void partialFrameWithoutNewlineTimesOut() throws Exception {
        byte[] partial = "OK;2026-11-16;14".getBytes(StandardCharsets.US_ASCII);
        Integer[] rest = new Integer[partial.length];
        for (int i = 1; i < partial.length; i++) {
            rest[i - 1] = (int) partial[i];
        }
        rest[partial.length - 1] = -1;
        when(channel.read()).thenReturn((int) partial[0], rest);

        assertEquals("ERR_TIMEOUT", fetchExpectingError().getCode());
    }

    @Test
    void timeoutIsReachedExactlyAtDeadlineWithoutReadingTheChannel() throws Exception {
        long start = NOW.toEpochMilli();
        // 1er appel : calcul de l'échéance ; 2e appel : l'heure vaut exactement l'échéance
        long[] times = {start, start + TIMEOUT_MS};
        int[] calls = {0};
        Clock fixedStepClock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return Instant.ofEpochMilli(times[Math.min(calls[0]++, times.length - 1)]);
            }
        };
        respondWith("OK;2026-11-16;145.50\n");
        communicator = new PosCommunicator(channel, fixedStepClock, TIMEOUT_MS);

        PosException e = fetchExpectingError();

        assertEquals("ERR_TIMEOUT", e.getCode());
        verify(channel, never()).read();
    }

    @Test
    void timeoutDoesNotWaitForeverEvenWithoutData() throws Exception {
        when(channel.read()).thenReturn(-1);

        fetchExpectingError();

        // l'horloge avance de 1 ms à chaque lecture de l'heure (2 par tour de boucle) :
        // environ TIMEOUT_MS / 2 lectures vides, ni 0 ni une boucle infinie
        verify(channel, org.mockito.Mockito.atMost(TIMEOUT_MS)).read();
        verify(channel, org.mockito.Mockito.atLeast(TIMEOUT_MS / 4)).read();
    }

    // ---------- Pannes du canal ----------

    @Test
    void openFailureIsReportedWithoutSendingAnything() throws Exception {
        when(channel.open()).thenReturn(false);

        PosException e = fetchExpectingError();

        assertEquals("ERR_PORT", e.getCode());
        verify(channel, never()).write(any());
        verify(channel, never()).read();
    }

    @Test
    void writeFailureIsReportedAndChannelClosed() throws Exception {
        IOException cause = new IOException("port débranché");
        org.mockito.Mockito.doThrow(cause).when(channel).write(any());

        PosException e = fetchExpectingError();

        assertEquals("ERR_IO", e.getCode());
        assertTrue(e.getMessage().contains("port débranché"));
        assertEquals(cause, e.getCause());
        verify(channel).close();
        verify(channel, never()).read();
    }

    @Test
    void readFailureIsReportedAndChannelClosed() throws Exception {
        when(channel.read()).thenThrow(new IOException("lecture impossible"));

        PosException e = fetchExpectingError();

        assertEquals("ERR_IO", e.getCode());
        verify(channel).close();
    }

    // ---------- Fermeture du canal ----------

    @Test
    void channelIsClosedExactlyOnceOnSuccess() throws Exception {
        respondWith("OK;2026-11-16;145.50\n");

        communicator.fetch_cheque_data();

        verify(channel, times(1)).close();
    }

    @Test
    void channelIsClosedExactlyOnceOnBusinessError() throws Exception {
        respondWith("ERR_BUSY\n");

        fetchExpectingError();

        verify(channel, times(1)).close();
    }

    @Test
    void communicatorCanBeReusedForSeveralFetches() throws Exception {
        respondWith("OK;2026-11-16;145.50\n");
        communicator.fetch_cheque_data();
        respondWith("OK;2026-11-17;20.00\n");

        ChequeData second = communicator.fetch_cheque_data();

        assertEquals(LocalDate.of(2026, 11, 17), second.date());
        verify(channel, times(2)).open();
        verify(channel, times(2)).close();
    }

    // ---------- PosException ----------

    @Test
    void posExceptionExposesCodeAndMessage() {
        PosException e = new PosException("ERR_X", "message");

        assertEquals("ERR_X", e.getCode());
        assertEquals("message", e.getMessage());
        assertEquals(null, e.getCause());
    }
}
