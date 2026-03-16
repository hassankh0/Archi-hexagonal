package fr.exalt.kata.bankaccount.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Relevé mensuel d'un compte bancaire sur une période glissante.
 */
public class Releve {
    private final String typeCompte;
    private final String numeroCompte;
    private final BigDecimal solde;
    private final LocalDateTime dateEmission;
    private final List<Operation> operations;

    public Releve(String typeCompte, String numeroCompte, BigDecimal solde, LocalDateTime dateEmission, List<Operation> operations) {
        this.typeCompte = typeCompte;
        this.numeroCompte = numeroCompte;
        this.solde = solde;
        this.dateEmission = dateEmission;
        this.operations = new ArrayList<>(operations);
    }

    public String getTypeCompte() {
        return typeCompte;
    }

    public String getNumeroCompte() {
        return numeroCompte;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public LocalDateTime getDateEmission() {
        return dateEmission;
    }

    public List<Operation> getOperations() {
        return new ArrayList<>(operations);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RELEVÉ MENSUEL ===\n");
        sb.append(String.format("Type de compte: %s\n", typeCompte));
        sb.append(String.format("Numéro: %s\n", numeroCompte));
        sb.append(String.format("Date d'émission: %s\n", dateEmission));
        sb.append(String.format("Solde: %s\n", solde));
        sb.append("\nOpérations :\n");
        
        if (operations.isEmpty()) {
            sb.append("  Aucune opération\n");
        } else {
            for (Operation op : operations) {
                sb.append(String.format("  %s\n", op));
            }
        }
        
        return sb.toString();
    }
}
