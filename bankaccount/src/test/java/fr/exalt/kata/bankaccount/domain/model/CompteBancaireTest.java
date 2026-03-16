package fr.exalt.kata.bankaccount.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class CompteBancaireTest {

    @Test
    void deposer_should_increase_balance_when_amount_is_positive() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

        compteBancaire.deposer(new BigDecimal("25.50"));

        assertEquals(new BigDecimal("125.50"), compteBancaire.getSolde());
    }

    @Test
    void deposer_should_keep_balance_unchanged_when_amount_is_zero() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

        compteBancaire.deposer(BigDecimal.ZERO);

        assertEquals(new BigDecimal("100.00"), compteBancaire.getSolde());
    }

    @Test
    void deposer_should_throw_when_amount_is_negative() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> compteBancaire.deposer(new BigDecimal("-1.00")));

        assertEquals("Montant invalide", exception.getMessage());
    }

    @Test
    void retirer_should_decrease_balance_when_amount_is_available_without_overdraft() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

        compteBancaire.retirer(new BigDecimal("40.00"));

        assertEquals(new BigDecimal("60.00"), compteBancaire.getSolde());
    }

    @Test
    void retirer_should_throw_when_amount_is_negative_without_overdraft() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> compteBancaire.retirer(new BigDecimal("-1.00")));

        assertEquals("Montant invalide", exception.getMessage());
    }

    @Test
    void retirer_should_throw_when_balance_is_insufficient_without_overdraft() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> compteBancaire.retirer(new BigDecimal("150.00")));

        assertEquals("Solde insuffisant", exception.getMessage());
    }

        @Test
    void retirer_should_decrease_balance_when_amount_is_available_with_overdraft() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"), new BigDecimal("50.00"));

        compteBancaire.retirer(new BigDecimal("140.00"));

        assertEquals(new BigDecimal("-40.00"), compteBancaire.getSolde());
    }

    @Test
    void retirer_should_throw_when_amount_is_negative_with_overdraft() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"), new BigDecimal("50.00"));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> compteBancaire.retirer(new BigDecimal("-1.00")));

        assertEquals("Montant invalide", exception.getMessage());
    }

    @Test
    void retirer_should_throw_when_balance_is_insufficient_with_overdraft() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"), new BigDecimal("50.00"));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> compteBancaire.retirer(new BigDecimal("160.00")));

        assertEquals("Solde insuffisant", exception.getMessage());
    }

    @Test
    void retirer_multiple_times_should_not_exceed_overdraft_limit() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"), new BigDecimal("50.00"));

        compteBancaire.retirer(new BigDecimal("60.00"));
        assertEquals(new BigDecimal("40.00"), compteBancaire.getSolde());

        compteBancaire.retirer(new BigDecimal("60.00"));
        assertEquals(new BigDecimal("-20.00"), compteBancaire.getSolde());

        compteBancaire.retirer(new BigDecimal("30.00"));
        assertEquals(new BigDecimal("-50.00"), compteBancaire.getSolde());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> compteBancaire.retirer(new BigDecimal("1.00")));

        assertEquals("Solde insuffisant", exception.getMessage());
        assertEquals(new BigDecimal("-50.00"), compteBancaire.getSolde());
    }
}
