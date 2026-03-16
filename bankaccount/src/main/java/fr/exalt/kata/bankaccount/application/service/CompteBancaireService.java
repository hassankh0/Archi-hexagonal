package fr.exalt.kata.bankaccount.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import fr.exalt.kata.bankaccount.application.port.in.CompteBancaireUserCase;
import fr.exalt.kata.bankaccount.application.port.out.CompteBancaireRepository;
import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;

@Service
public class CompteBancaireService implements CompteBancaireUserCase {

    private final CompteBancaireRepository compteBancaireRepository;

    public CompteBancaireService(CompteBancaireRepository compteBancaireRepository) {
        this.compteBancaireRepository = compteBancaireRepository;
    }

    @Override
    public void deposer(String numeroCompte, BigDecimal montant) {
        CompteBancaire compteBancaire = compteBancaireRepository.findByNumeroCompte(numeroCompte)
                .orElseThrow(() -> new IllegalArgumentException("Compte bancaire non trouvé"));
        compteBancaire.deposer(montant);
        compteBancaireRepository.save(compteBancaire);
    }

    @Override
    public void retirer(String numeroCompte, BigDecimal montant) {
        CompteBancaire compteBancaire = compteBancaireRepository.findByNumeroCompte(numeroCompte)
                .orElseThrow(() -> new IllegalArgumentException("Compte bancaire non trouvé"));
        compteBancaire.retirer(montant);
        compteBancaireRepository.save(compteBancaire);
    }
}
