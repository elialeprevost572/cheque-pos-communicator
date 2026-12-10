package fr.efrei.cheque;

import java.io.IOException;

/**
 * Canal de communication octet par octet avec la caisse (abstraction du port série).
 * Permet de remplacer le port physique par un stub ou un mock dans les tests.
 */
public interface PosChannel {

    /**
     * Ouvre le canal.
     *
     * @return {@code true} si le canal est ouvert
     */
    boolean open();

    /** Écrit et envoie les octets sur le canal. */
    void write(byte[] data) throws IOException;

    /**
     * Lit un octet.
     *
     * @return l'octet lu (0-255), ou -1 si aucun octet n'est disponible avant le timeout du canal
     */
    int read() throws IOException;

    /** Ferme le canal. */
    void close();
}
