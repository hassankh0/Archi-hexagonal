package fr.exalt.kata.bankaccount.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests du modèle Relevé (Relevé mensuel)")
class ReleveTest {

    @Test
    @DisplayName("Doit enregistrer le type de compte dans le relevé")
    void releve_should_store_type_compte() {
        List<Operation> operations = new ArrayList<>();
        Releve releve = new Releve("Compte Courant", "ACC-001", new BigDecimal("1000.00"), 
                LocalDateTime.now(), operations);

        assertEquals("Compte Courant", releve.getTypeCompte());
    }

    @Test
    @DisplayName("Doit enregistrer le numéro de compte dans le relevé")
    void releve_should_store_numero_compte() {
        List<Operation> operations = new ArrayList<>();
        Releve releve = new Releve("Compte Courant", "ACC-001", new BigDecimal("1000.00"), 
                LocalDateTime.now(), operations);

        assertEquals("ACC-001", releve.getNumeroCompte());
    }

    @Test
    @DisplayName("Doit enregistrer le solde du compte dans le relevé")
    void releve_should_store_solde() {
        List<Operation> operations = new ArrayList<>();
        BigDecimal solde = new BigDecimal("1500.00");
        Releve releve = new Releve("Compte Courant", "ACC-001", solde, 
                LocalDateTime.now(), operations);

        assertEquals(0, solde.compareTo(releve.getSolde()));
    }

    @Test
    @DisplayName("Doit enregistrer la date d'émission du relevé")
    void releve_should_store_date_emission() {
        LocalDateTime dateEmission = LocalDateTime.of(2026, 3, 16, 10, 30);
        List<Operation> operations = new ArrayList<>();
        Releve releve = new Releve("Compte Courant", "ACC-001", new BigDecimal("1000.00"), 
                dateEmission, operations);

        assertEquals(dateEmission, releve.getDateEmission());
    }

    @Test
    @DisplayName("Doit enregistrer la liste des opérations dans le relevé")
    void releve_should_store_operations() {
        LocalDateTime date = LocalDateTime.now();
        List<Operation> operations = new ArrayList<>();
        operations.add(new Operation(Operation.Type.DEPOT, new BigDecimal("100.00"), date));
        operations.add(new Operation(Operation.Type.RETRAIT, new BigDecimal("50.00"), date));

        Releve releve = new Releve("Compte Courant", "ACC-001", new BigDecimal("1000.00"), 
                date, operations);

        assertEquals(2, releve.getOperations().size());
    }

    @Test
    @DisplayName("Doit retourner une copie de la liste des opérations, pas une référence")
    void releve_getOperations_should_return_copy_not_reference() {
        LocalDateTime date = LocalDateTime.now();
        List<Operation> operations = new ArrayList<>();
        operations.add(new Operation(Operation.Type.DEPOT, new BigDecimal("100.00"), date));

        Releve releve = new Releve("Compte Courant", "ACC-001", new BigDecimal("1000.00"), 
                date, operations);

        List<Operation> retrieved = releve.getOperations();
        retrieved.clear();

        assertEquals(1, releve.getOperations().size());
    }

    @Test
    @DisplayName("Doit formater les détails du relevé dans toString")
    void releve_toString_should_contain_type_and_numero() {
        LocalDateTime date = LocalDateTime.now();
        List<Operation> operations = new ArrayList<>();
        Releve releve = new Releve("Compte Courant", "ACC-001", new BigDecimal("1000.00"), 
                date, operations);

        String result = releve.toString();

        assertNotNull(result);
        assertTrue(result.contains("Compte Courant"));
        assertTrue(result.contains("ACC-001"));
    }
}
