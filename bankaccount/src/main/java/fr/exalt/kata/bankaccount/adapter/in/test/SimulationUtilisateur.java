package fr.exalt.kata.bankaccount.adapter.in.test;

import java.math.BigDecimal;

import fr.exalt.kata.bankaccount.adapter.out.persistence.InMemoryCompteBancaireRepository;
import fr.exalt.kata.bankaccount.application.service.CompteBancaireService;
import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;
import fr.exalt.kata.bankaccount.domain.model.CompteLivret;

/**
 * Simulation d'un utilisateur interagissant avec le système de compte bancaire.
 * Cette classe est destinée à des fins de test et de démonstration.
 */
public class SimulationUtilisateur {

    public static void main(String[] args) {

        InMemoryCompteBancaireRepository repo = new InMemoryCompteBancaireRepository();

        // Compte courant avec découvert
        CompteBancaire compte = new CompteBancaire("ACC-001", new BigDecimal("1000.00"), new BigDecimal("500.00"));
        repo.save(compte);

        // Livret d'épargne avec plafond
        CompteLivret livret = new CompteLivret("LIV-001", new BigDecimal("5000.00"));
        repo.save(livret);

        CompteBancaireService service = new CompteBancaireService(repo);

        // Simulation Compte Courant
        service.deposer("ACC-001", new BigDecimal("500"));
        service.retirer("ACC-001", new BigDecimal("200"));
        
        CompteBancaire result = repo.findByNumeroCompte("ACC-001")
                .orElseThrow(() -> new RuntimeException("Compte non trouvé"));
        System.out.println("Solde: " + result.getSolde());
        System.out.println("Découvert autorisé: " + result.getMontantDecouvertAutoriser());

        // Simulation Livret d'Épargne
        service.deposer("LIV-001", new BigDecimal("2000"));
        service.retirer("LIV-001", new BigDecimal("500"));
        
        CompteLivret resultLivret = (CompteLivret) repo.findByNumeroCompte("LIV-001")
                .orElseThrow(() -> new RuntimeException("Livret non trouvé"));
        System.out.println("Solde: " + resultLivret.getSolde());
        System.out.println("Plafond: " + resultLivret.getPlafondDepot());
        System.out.println("Espace disponible: " + resultLivret.getEspaceDisponible());
    }
}
