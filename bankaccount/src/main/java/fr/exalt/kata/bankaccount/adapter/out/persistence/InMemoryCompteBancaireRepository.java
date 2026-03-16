package fr.exalt.kata.bankaccount.adapter.out.persistence;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import fr.exalt.kata.bankaccount.application.port.out.CompteBancaireRepository;
import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;

@Component
public class InMemoryCompteBancaireRepository implements CompteBancaireRepository {

    private final Map<String, CompteBancaire> database = new HashMap<>();

    // Controlleur pour test des API REST sans bdd (à supprimer en production)
    public InMemoryCompteBancaireRepository() {
        database.put("ACC-002", new CompteBancaire("ACC-002", new BigDecimal("1000.00")));
    }

    @Override
    public Optional<CompteBancaire> findByNumeroCompte(String numeroCompte) {
        return Optional.ofNullable(database.get(numeroCompte));
    }

    @Override
    public void save(CompteBancaire compteBancaire) {
        database.put(compteBancaire.getNumeroCompte(), compteBancaire);
    }
}