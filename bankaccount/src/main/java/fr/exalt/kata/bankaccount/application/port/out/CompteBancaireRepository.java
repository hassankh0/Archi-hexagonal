package fr.exalt.kata.bankaccount.application.port.out;

import java.util.Optional;

import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;

public interface CompteBancaireRepository {

    Optional<CompteBancaire> findByNumeroCompte(String numeroCompte);

    void save(CompteBancaire compteBancaire);

}
