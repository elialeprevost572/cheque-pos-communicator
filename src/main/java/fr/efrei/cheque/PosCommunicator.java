package fr.efrei.cheque;

import com.fazecast.jSerialComm.SerialPort;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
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

    private final String portName;
    private final int baudRate;
    private final int timeoutMs;

    /**
     * @param portName  nom du port série (ex: "COM3" ou "/dev/ttyUSB0")
     * @param baudRate  débit en bauds
     * @param timeoutMs délai maximal d'attente de la réponse, en millisecondes
     */
    public PosCommunicator(String portName, int baudRate, int timeoutMs) {
        this.portName = portName;
        this.baudRate = baudRate;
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
        SerialPort port = SerialPort.getCommPort(portName);
        port.setBaudRate(baudRate);
        port.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, timeoutMs, timeoutMs);

        if (!port.openPort()) {
            throw new PosException("ERR_PORT", "Impossible d'ouvrir le port " + portName);
        }
        try {
            OutputStream out = port.getOutputStream();
            out.write(REQUEST.getBytes(StandardCharsets.US_ASCII));
            out.flush();

            String line = readLine(port.getInputStream());
            return parse(line);
        } catch (IOException e) {
            throw new PosException("ERR_IO", "Erreur d'entrée/sortie : " + e.getMessage(), e);
        } finally {
            port.closePort();
        }
    }

    private String readLine(InputStream in) throws IOException, PosException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            int b = in.read();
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
        if (date.isAfter(LocalDate.now())) {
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
