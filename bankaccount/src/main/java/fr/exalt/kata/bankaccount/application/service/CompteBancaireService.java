package fr.exalt.kata.bankaccount.application.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import fr.exalt.kata.bankaccount.application.port.in.CompteBancaireUseCase;
import fr.exalt.kata.bankaccount.application.port.out.CompteBancaireRepository;
import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;
import fr.exalt.kata.bankaccount.domain.model.CompteLivret;
import fr.exalt.kata.bankaccount.domain.model.Releve;

@Service
public class CompteBancaireService implements CompteBancaireUseCase {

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

    @Override
    public CompteBancaire creerCompteCourant(String numeroCompte, BigDecimal solde, BigDecimal montantDecouvert) {
        CompteBancaire compte = new CompteBancaire(numeroCompte, solde, montantDecouvert);
        compteBancaireRepository.save(compte);
        return compte;
    }

    @Override
    public CompteBancaire creerLivret(String numeroCompte, BigDecimal plafondDepot) {
        CompteLivret livret = new CompteLivret(numeroCompte, plafondDepot);
        compteBancaireRepository.save(livret);
        return livret;
    }

    @Override
    public Releve obtenirReleve(String numeroCompte) {
        CompteBancaire compteBancaire = compteBancaireRepository.findByNumeroCompte(numeroCompte)
                .orElseThrow(() -> new IllegalArgumentException("Compte bancaire non trouvé"));
        return compteBancaire.genererReleve();
    }
}
