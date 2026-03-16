package fr.exalt.kata.bankaccount.application.port.in;

import java.math.BigDecimal;

public interface CompteBancaireUserCase {

    void deposer(String numeroCompte, BigDecimal montant);

    void retirer(String numeroCompte, BigDecimal montant);

}