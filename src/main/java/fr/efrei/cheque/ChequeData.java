package fr.efrei.cheque;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Données d'un chèque reçues de la caisse enregistreuse.
 *
 * @param date    date d'émission du chèque
 * @param montant montant du chèque (strictement positif, 2 décimales maximum)
 */
public record ChequeData(LocalDate date, BigDecimal montant) {
}
