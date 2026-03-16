package fr.exalt.kata.bankaccount.application.port.in;

import java.math.BigDecimal;

import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;

public interface CompteBancaireUserCase {

    void deposer(String numeroCompte, BigDecimal montant);

    void retirer(String numeroCompte, BigDecimal montant);

    CompteBancaire creerCompteCourant(String numeroCompte, BigDecimal solde, BigDecimal montantDecouvert);

    CompteBancaire creerLivret(String numeroCompte, BigDecimal plafondDepot);

}