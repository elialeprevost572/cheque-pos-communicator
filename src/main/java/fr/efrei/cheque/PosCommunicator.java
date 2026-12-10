package fr.efrei.cheque;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Communique avec la caisse enregistreuse (POS) via une liaison série virtuelle
 * pour récupérer les données d'un chèque à remplir.
 *
 * <p>Protocole :
 * <ul>
 *   <li>Requête : {@code GET_CHEQUE_DATA\n}</li>
 *   <li>Réponse nominale : {@code OK;YYYY-MM-DD;MONTANT\n}</li>
 *   <li>Erreurs : {@code ERR_NO_TRANSACTION\n}, {@code ERR_BUSY\n}, trame malformée,
 *       réponse vide ou timeout</li>
 * </ul>
 */
public class PosCommunicator {

    private static final String REQUEST = "GET_CHEQUE_DATA\n";
    private static final int MAX_FRAME_LENGTH = 128;

    private final PosChannel channel;
    private final Clock clock;
    private final int timeoutMs;

    /**
     * @param channel   canal de communication avec la caisse (injecté)
     * @param clock     horloge utilisée pour le timeout et la validation de la date (injectée)
     * @param timeoutMs délai maximal d'attente de la réponse, en millisecondes
     */
    public PosCommunicator(PosChannel channel, Clock clock, int timeoutMs) {
        this.channel = channel;
        this.clock = clock;
        this.timeoutMs = timeoutMs;
    }

    /**
     * Envoie la commande à la caisse, lit et valide la réponse.
     *
     * @return les données du chèque validées
     * @throws PosException en cas d'erreur de la caisse, de timeout, de trame invalide
     *                      ou de données invalides
     */
    public ChequeData fetch_cheque_data() throws PosException {
        if (!channel.open()) {
            throw new PosException("ERR_PORT", "Impossible d'ouvrir le canal de communication");
        }
        try {
            channel.write(REQUEST.getBytes(StandardCharsets.US_ASCII));

            String line = readLine();
            return parse(line);
        } catch (IOException e) {
            throw new PosException("ERR_IO", "Erreur d'entrée/sortie : " + e.getMessage(), e);
        } finally {
            channel.close();
        }
    }

    private String readLine() throws IOException, PosException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        long deadline = clock.millis() + timeoutMs;
        while (clock.millis() < deadline) {
            int b = channel.read();
            if (b == -1) {
                continue;
            }
            if (b == '\n') {
                return buffer.toString(StandardCharsets.US_ASCII);
            }
            buffer.write(b);
            if (buffer.size() > MAX_FRAME_LENGTH) {
                throw new PosException("ERR_MALFORMED", "Trame trop longue");
            }
        }
        throw new PosException("ERR_TIMEOUT", "Aucune réponse de la caisse");
    }

    private ChequeData parse(String line) throws PosException {
        if (line == null || line.isEmpty()) {
            throw new PosException("ERR_MALFORMED", "Réponse vide");
        }
        if (line.equals("ERR_NO_TRANSACTION")) {
            throw new PosException("ERR_NO_TRANSACTION", "Aucun paiement par chèque en cours");
        }
        if (line.equals("ERR_BUSY")) {
            throw new PosException("ERR_BUSY", "Caisse occupée");
        }

        String[] parts = line.split(";");
        if (parts.length != 3 || !parts[0].equals("OK")) {
            throw new PosException("ERR_MALFORMED", "Trame malformée : " + line);
        }

        LocalDate date;
        try {
            date = LocalDate.parse(parts[1]);
        } catch (DateTimeParseException e) {
            throw new PosException("ERR_INVALID_DATE", "Date invalide : " + parts[1], e);
        }
        if (date.isAfter(LocalDate.now(clock))) {
            throw new PosException("ERR_INVALID_DATE", "Date dans le futur : " + parts[1]);
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(parts[2]);
        } catch (NumberFormatException e) {
            throw new PosException("ERR_INVALID_AMOUNT", "Montant invalide : " + parts[2], e);
        }
        if (amount.signum() <= 0 || amount.scale() > 2) {
            throw new PosException("ERR_INVALID_AMOUNT", "Montant hors limites : " + parts[2]);
        }

        return new ChequeData(date, amount);
    }
}
