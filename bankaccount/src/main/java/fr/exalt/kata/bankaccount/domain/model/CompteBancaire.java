package fr.exalt.kata.bankaccount.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CompteBancaire {
    private String numeroCompte;
    private BigDecimal solde;
    private BigDecimal montantDecouvertAutoriser;
    private List<Operation> operations;

    public CompteBancaire(String numeroCompte, BigDecimal solde) {
        this.numeroCompte = numeroCompte;
        this.solde = solde;
        this.montantDecouvertAutoriser = BigDecimal.ZERO;
        this.operations = new ArrayList<>();
    }

    public CompteBancaire(String numeroCompte, BigDecimal solde, BigDecimal montantDecouvertAutoriser) {
        this.numeroCompte = numeroCompte;
        this.solde = solde;
        this.montantDecouvertAutoriser = montantDecouvertAutoriser;
        this.operations = new ArrayList<>();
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

    protected String getTypeCompte() {
        return "Compte Courant";
    }

    public Releve genererReleve() {
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime dateDebut = maintenant.minusMonths(1);
        
        List<Operation> operationsMois = operations.stream()
                .filter(op -> op.getDate().isAfter(dateDebut) && op.getDate().isBefore(maintenant) || op.getDate().isEqual(maintenant))
                .sorted((op1, op2) -> op2.getDate().compareTo(op1.getDate()))
                .collect(Collectors.toList());
        
        String typeCompte = getTypeCompte();
        return new Releve(typeCompte, numeroCompte, solde, maintenant, operationsMois);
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
            operations.add(new Operation(Operation.Type.DEPOT, montant, LocalDateTime.now()));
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
            operations.add(new Operation(Operation.Type.RETRAIT, montant, LocalDateTime.now()));
        }
    }
}
