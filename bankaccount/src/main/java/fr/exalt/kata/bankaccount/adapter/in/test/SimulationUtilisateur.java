package fr.exalt.kata.bankaccount.adapter.in.test;

import java.math.BigDecimal;

import fr.exalt.kata.bankaccount.adapter.out.persistence.InMemoryCompteBancaireRepository;
import fr.exalt.kata.bankaccount.application.service.CompteBancaireService;
import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;

/**
 * Simulation d'un utilisateur interagissant avec le système de compte bancaire.
 * Cette classe est destinée à des fins de test et de démonstration.
 */
public class SimulationUtilisateur {

    public static void main(String[] args) {

        InMemoryCompteBancaireRepository repo = new InMemoryCompteBancaireRepository();

        CompteBancaire compte = new CompteBancaire("ACC-001", new BigDecimal("1000.00"));
        repo.save(compte);

        CompteBancaireService service = new CompteBancaireService(repo);

        service.deposer("ACC-001", new BigDecimal("500"));
        service.retirer("ACC-001", new BigDecimal("200"));

        System.out.println(
                repo.findByNumeroCompte("ACC-001")
                        .orElseThrow(() -> new RuntimeException("Compte non trouvé"))
                        .getSolde());
    }
}
