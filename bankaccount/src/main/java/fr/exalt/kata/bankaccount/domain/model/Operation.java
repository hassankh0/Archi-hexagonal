package fr.exalt.kata.bankaccount.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Représente une opération bancaire.
 */
public class Operation {
    public enum Type {
        DEPOT, RETRAIT
    }

    private final Type type;
    private final BigDecimal montant;
    private final LocalDateTime date;

    public Operation(Type type, BigDecimal montant, LocalDateTime date) {
        this.type = type;
        this.montant = montant;
        this.date = date;
    }

    public Type getType() {
        return type;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public LocalDateTime getDate() {
        return date;
    }

    @Override
    public String toString() {
        return String.format("%s - %s - %s", date, type, montant);
    }
}
