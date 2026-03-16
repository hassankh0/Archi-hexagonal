package fr.exalt.kata.bankaccount.adapter.out.persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import fr.exalt.kata.bankaccount.application.port.out.CompteBancaireRepository;
import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;

@Component
public class InMemoryCompteBancaireRepository implements CompteBancaireRepository {

    private final Map<String, CompteBancaire> database = new HashMap<>();
    
    @Override
    public Optional<CompteBancaire> findByNumeroCompte(String numeroCompte) {
        return Optional.ofNullable(database.get(numeroCompte));
    }

    @Override
    public void save(CompteBancaire compteBancaire) {
        database.put(compteBancaire.getNumeroCompte(), compteBancaire);
    }
}