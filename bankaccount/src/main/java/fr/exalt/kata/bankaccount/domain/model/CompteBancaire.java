package fr.exalt.kata.bankaccount.domain.model;

import java.math.BigDecimal;

public class CompteBancaire {
    private String numeroCompte;
    private BigDecimal solde;
    private BigDecimal montantDecouvertAutoriser;

    public CompteBancaire(String numeroCompte, BigDecimal solde) {
        this.numeroCompte = numeroCompte;
        this.solde = solde;
        this.montantDecouvertAutoriser = BigDecimal.ZERO;
    }

    public CompteBancaire(String numeroCompte, BigDecimal solde, BigDecimal montantDecouvertAutoriser) {
        this.numeroCompte = numeroCompte;
        this.solde = solde;
        this.montantDecouvertAutoriser = montantDecouvertAutoriser;
    }

    public String getNumeroCompte() {
        return numeroCompte;
    }

    public BigDecimal getMontantDecouvertAutoriser() {
        return montantDecouvertAutoriser;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    protected boolean canDeposer(BigDecimal montant) {
        return montant.compareTo(BigDecimal.ZERO) > 0;
    }

    protected boolean canRetirer(BigDecimal montant) {
        return montant.compareTo(solde.add(montantDecouvertAutoriser)) <= 0;
    }

    public void deposer(BigDecimal montant) {
        if (montant.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Montant invalide");
        }
        if (montant.compareTo(BigDecimal.ZERO) > 0 && !canDeposer(montant)) {
            throw new IllegalArgumentException("Dépôt non autorisé");
        }
        if (montant.compareTo(BigDecimal.ZERO) > 0) {
            solde = solde.add(montant);
        }
    }

    public void retirer(BigDecimal montant) {
        if (montant.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Montant invalide");
        }
        if (montant.compareTo(BigDecimal.ZERO) > 0 && !canRetirer(montant)) {
            throw new IllegalArgumentException("Solde insuffisant");
        }
        if (montant.compareTo(BigDecimal.ZERO) > 0) {
            solde = solde.subtract(montant);
        }
    }
}
