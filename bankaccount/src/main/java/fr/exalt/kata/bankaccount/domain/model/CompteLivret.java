package fr.exalt.kata.bankaccount.domain.model;

import java.math.BigDecimal;

/**
 * Livret d'épargne - compte bancaire avec plafond de dépôt et sans découvert.
 */
public class CompteLivret extends CompteBancaire {
    private final BigDecimal plafondDepot;

    public CompteLivret(String numeroCompte, BigDecimal plafondDepot) {
        super(numeroCompte, BigDecimal.ZERO); // Pas de découvert
        
        if (plafondDepot == null || plafondDepot.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Plafond de dépôt invalide");
        }
        
        this.plafondDepot = plafondDepot;
    }

    public BigDecimal getPlafondDepot() {
        return plafondDepot;
    }

    public BigDecimal getEspaceDisponible() {
        return plafondDepot.subtract(getSolde());
    }

    @Override
    protected String getTypeCompte() {
        return "Livret d'Épargne";
    }

    @Override
    protected boolean canDeposer(BigDecimal montant) {
        return plafondDepot.compareTo(getSolde().add(montant)) >= 0;
    }

    @Override
    protected boolean canRetirer(BigDecimal montant) {
        return montant.compareTo(getSolde()) <= 0;
    }
}
