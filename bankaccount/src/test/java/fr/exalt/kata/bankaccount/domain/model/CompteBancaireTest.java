package fr.exalt.kata.bankaccount.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Tests du modèle CompteBancaire")
class CompteBancaireTest {

    @Nested
    @DisplayName("Fonctionnalité de dépôt")
    class DepositTests {
        @Test
        @DisplayName("Doit augmenter le solde du montant du dépôt")
        void deposer_should_increase_balance_when_amount_is_positive() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

            compteBancaire.deposer(new BigDecimal("25.50"));

            assertEquals(new BigDecimal("125.50"), compteBancaire.getSolde());
        }

        @Test
        @DisplayName("Doit garder le solde inchangé quand le montant est zéro")
        void deposer_should_keep_balance_unchanged_when_amount_is_zero() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

            compteBancaire.deposer(BigDecimal.ZERO);

            assertEquals(new BigDecimal("100.00"), compteBancaire.getSolde());
        }

        @Test
        @DisplayName("Doit lever une exception si le montant est négatif")
        void deposer_should_throw_when_amount_is_negative() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> compteBancaire.deposer(new BigDecimal("-1.00")));

            assertEquals("Montant invalide", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Retrait sans découvert autorisé")
    class WithdrawalWithoutOverdraftTests {
        @Test
        @DisplayName("Doit diminuer le solde quand le montant est disponible")
        void retirer_should_decrease_balance_when_amount_is_available_without_overdraft() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

            compteBancaire.retirer(new BigDecimal("40.00"));

            assertEquals(new BigDecimal("60.00"), compteBancaire.getSolde());
        }

        @Test
        @DisplayName("Doit lever une exception si le montant est négatif")
        void retirer_should_throw_when_amount_is_negative_without_overdraft() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> compteBancaire.retirer(new BigDecimal("-1.00")));

            assertEquals("Montant invalide", exception.getMessage());
        }

        @Test
        @DisplayName("Doit lever une exception si le solde est insuffisant sans découvert")
        void retirer_should_throw_when_balance_is_insufficient_without_overdraft() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> compteBancaire.retirer(new BigDecimal("150.00")));

            assertEquals("Solde insuffisant", exception.getMessage());
        }

        @Test
        @DisplayName("Doit lever une exception lors de retraits excessifs multiples")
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

    @Nested
    @DisplayName("Retrait avec découvert autorisé")
    class WithdrawalWithOverdraftTests {
        @Test
        @DisplayName("Doit permettre un retrait sous zéro jusqu'à la limite de découvert")
        void retirer_should_decrease_balance_when_amount_is_available_with_overdraft() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"), new BigDecimal("50.00"));

            compteBancaire.retirer(new BigDecimal("140.00"));

            assertEquals(new BigDecimal("-40.00"), compteBancaire.getSolde());
        }

        @Test
        @DisplayName("Doit lever une exception si le montant est négatif avec découvert")
        void retirer_should_throw_when_amount_is_negative_with_overdraft() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"), new BigDecimal("50.00"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> compteBancaire.retirer(new BigDecimal("-1.00")));

            assertEquals("Montant invalide", exception.getMessage());
        }

        @Test
        @DisplayName("Doit lever une exception en cas de dépassement de limite de découvert")
        void retirer_should_throw_when_balance_is_insufficient_with_overdraft() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"), new BigDecimal("50.00"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> compteBancaire.retirer(new BigDecimal("160.00")));

            assertEquals("Solde insuffisant", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Type de compte et relevés mensuel")
    class AccountTypeAndStatementTests {
        @Test
        @DisplayName("Doit retourner 'Compte Courant' comme type de compte")
        void getTypeCompte_should_return_compte_courant() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));

            assertEquals("Compte Courant", compteBancaire.getTypeCompte());
        }

        @Test
        @DisplayName("Doit générer un relevé avec les informations du compte")
        void genererReleve_should_return_releve_with_account_info() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("1000.00"));

            Releve releve = compteBancaire.genererReleve();

            assertNotNull(releve);
            assertEquals("Compte Courant", releve.getTypeCompte());
            assertEquals("ACC-001", releve.getNumeroCompte());
            assertEquals(0, new BigDecimal("1000.00").compareTo(releve.getSolde()));
        }

        @Test
        @DisplayName("Doit enregistrer les opérations dans le relevé généré")
        void genererReleve_should_track_operations() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("1000.00"));

            compteBancaire.deposer(new BigDecimal("500.00"));
            compteBancaire.retirer(new BigDecimal("200.00"));

            Releve releve = compteBancaire.genererReleve();

            assertEquals(2, releve.getOperations().size());
        }

        @Test
        @DisplayName("Doit lister les opérations en ordre antéchronologique")
        void genererReleve_operations_should_be_in_antichronological_order() throws InterruptedException {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("1000.00"));

            compteBancaire.deposer(new BigDecimal("100.00"));
            Thread.sleep(100); // Attendre pour garantir des timestamps différents
            compteBancaire.retirer(new BigDecimal("50.00"));

            Releve releve = compteBancaire.genererReleve();

            assertEquals(Operation.Type.RETRAIT, releve.getOperations().get(0).getType());
            assertEquals(Operation.Type.DEPOT, releve.getOperations().get(1).getType());
        }
    }
}