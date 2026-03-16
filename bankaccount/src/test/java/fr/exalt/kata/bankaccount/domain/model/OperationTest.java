package fr.exalt.kata.bankaccount.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests du modèle Operation")
class OperationTest {

    @Test
    @DisplayName("Doit enregistrer le type d'opération (DEPOT/RETRAIT)")
    void operation_should_store_type() {
        LocalDateTime date = LocalDateTime.now();
        Operation operation = new Operation(Operation.Type.DEPOT, new BigDecimal("100.00"), date);

        assertEquals(Operation.Type.DEPOT, operation.getType());
    }

    @Test
    @DisplayName("Doit enregistrer le montant de l'opération")
    void operation_should_store_montant() {
        LocalDateTime date = LocalDateTime.now();
        Operation operation = new Operation(Operation.Type.RETRAIT, new BigDecimal("50.00"), date);

        assertEquals(new BigDecimal("50.00"), operation.getMontant());
    }

    @Test
    @DisplayName("Doit enregistrer la date et l'heure de l'opération")
    void operation_should_store_date() {
        LocalDateTime date = LocalDateTime.now();
        Operation operation = new Operation(Operation.Type.DEPOT, new BigDecimal("100.00"), date);

        assertEquals(date, operation.getDate());
    }

    @Test
    @DisplayName("Doit formater les détails de l'opération dans toString")
    void operation_toString_should_contain_type_montant_and_date() {
        LocalDateTime date = LocalDateTime.of(2026, 3, 16, 10, 30);
        Operation operation = new Operation(Operation.Type.DEPOT, new BigDecimal("100.00"), date);

        String result = operation.toString();

        assertNotNull(result);
        assertEquals("2026-03-16T10:30 - DEPOT - 100.00", result);
    }
}
