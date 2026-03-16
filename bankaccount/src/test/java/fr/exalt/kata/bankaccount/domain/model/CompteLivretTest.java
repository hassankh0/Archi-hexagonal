package fr.exalt.kata.bankaccount.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Tests du modèle CompteLivret (Compte Épargne)")
class CompteLivretTest {

    @Nested
    @DisplayName("Validation du constructeur")
    class ConstructorValidationTests {
        @Test
        @DisplayName("Doit créer un compte épargne avec un plafond valide")
        void constructor_should_create_savings_account_with_ceiling() {
            BigDecimal ceiling = new BigDecimal("22950.00");
            CompteLivret livret = new CompteLivret("LIVRET-001", ceiling);

            assertEquals("LIVRET-001", livret.getNumeroCompte());
            assertEquals(ceiling, livret.getPlafondDepot());
            assertEquals(BigDecimal.ZERO, livret.getSolde());
            assertEquals(BigDecimal.ZERO, livret.getMontantDecouvertAutoriser());
        }

        @Test
        @DisplayName("Doit lever une exception si le plafond est null")
        void constructor_should_throw_when_ceiling_is_null() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new CompteLivret("LIVRET-001", null));

            assertEquals("Plafond de dépôt invalide", exception.getMessage());
        }

        @Test
        @DisplayName("Doit lever une exception si le plafond est zéro")
        void constructor_should_throw_when_ceiling_is_zero() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new CompteLivret("LIVRET-001", BigDecimal.ZERO));

            assertEquals("Plafond de dépôt invalide", exception.getMessage());
        }

        @Test
        @DisplayName("Doit lever une exception si le plafond est négatif")
        void constructor_should_throw_when_ceiling_is_negative() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new CompteLivret("LIVRET-001", new BigDecimal("-1000.00")));

            assertEquals("Plafond de dépôt invalide", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Fonctionnalité de dépôt")
    class DepositTests {
        @Test
        @DisplayName("Doit augmenter le solde si le montant est dans le plafond")
        void deposer_should_increase_balance_when_within_ceiling() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));

            livret.deposer(new BigDecimal("800.00"));

            assertEquals(new BigDecimal("800.00"), livret.getSolde());
        }

        @Test
        @DisplayName("Doit permettre un dépôt atteignant exactement le plafond")
        void deposer_should_succeed_when_reaching_ceiling_exactly() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));

            livret.deposer(new BigDecimal("1000.00"));

            assertEquals(new BigDecimal("1000.00"), livret.getSolde());
        }

        @Test
        @DisplayName("Doit permettre un dépôt après un retrait")
        void deposer_should_succeed_after_withdrawal() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            
            livret.deposer(new BigDecimal("500.00"));
            livret.retirer(new BigDecimal("300.00"));
            livret.deposer(new BigDecimal("400.00"));

            assertEquals(new BigDecimal("600.00"), livret.getSolde());
        }

        @Test
        @DisplayName("Doit garder le solde inchangé si le montant est zéro")
        void deposer_zero_should_not_change_balance() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));

            livret.deposer(BigDecimal.ZERO);

            assertEquals(BigDecimal.ZERO, livret.getSolde());
        }

        @Test
        @DisplayName("Doit lever une exception en cas de dépassement du plafond")
        void deposer_should_fail_when_exceeding_ceiling() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            livret.deposer(new BigDecimal("800.00"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> livret.deposer(new BigDecimal("300.00")));

            assertEquals("Dépôt non autorisé", exception.getMessage());
            assertEquals(new BigDecimal("800.00"), livret.getSolde());
        }

        @Test
        @DisplayName("Doit lever une exception si le montant est négatif")
        void deposer_should_fail_when_amount_is_negative() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> livret.deposer(new BigDecimal("-50.00")));

            assertEquals("Montant invalide", exception.getMessage());
        }

        @Test
        @DisplayName("Doit lever une exception en dépassant le plafond d'un centime")
        void deposer_should_fail_exactly_one_cent_over_ceiling() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            livret.deposer(new BigDecimal("999.99"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> livret.deposer(new BigDecimal("0.02")));

            assertEquals("Dépôt non autorisé", exception.getMessage());
        }

        @Test
        @DisplayName("Doit gérer plusieurs dépôts respectant le plafond")
        void multiple_deposits_should_respect_ceiling() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));

            livret.deposer(new BigDecimal("300.00"));
            livret.deposer(new BigDecimal("300.00"));
            livret.deposer(new BigDecimal("300.00"));

            assertEquals(new BigDecimal("900.00"), livret.getSolde());

            // Tentative de dépôt supplémentaire
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> livret.deposer(new BigDecimal("200.00")));

            assertEquals("Dépôt non autorisé", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Fonctionnalité de retrait")
    class WithdrawalTests {
        @Test
        @DisplayName("Doit diminuer le solde si le montant est disponible")
        void withdraw_should_decrease_balance() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            livret.deposer(new BigDecimal("500.00"));

            livret.retirer(new BigDecimal("200.00"));

            assertEquals(new BigDecimal("300.00"), livret.getSolde());
        }

        @Test
        @DisplayName("Doit permettre un retrait vidant complètement le compte")
        void withdraw_should_succeed_when_emptying_account() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            livret.deposer(new BigDecimal("500.00"));

            livret.retirer(new BigDecimal("500.00"));

            assertEquals(0, livret.getSolde().compareTo(BigDecimal.ZERO));
        }

        @Test
        @DisplayName("Doit garder le solde inchangé si le montant est zéro")
        void withdraw_zero_should_not_change_balance() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            livret.deposer(new BigDecimal("500.00"));

            livret.retirer(BigDecimal.ZERO);

            assertEquals(new BigDecimal("500.00"), livret.getSolde());
        }

        @Test
        @DisplayName("Doit lever une exception en cas de solde insuffisant sans découvert")
        void withdraw_should_fail_when_exceeding_balance_no_overdraft() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            livret.deposer(new BigDecimal("100.00"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> livret.retirer(new BigDecimal("150.00")));

            assertEquals("Solde insuffisant", exception.getMessage());
            assertEquals(new BigDecimal("100.00"), livret.getSolde());
        }

        @Test
        @DisplayName("Doit lever une exception lors d'un retrait d'un compte vide")
        void withdraw_should_fail_from_empty_account() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> livret.retirer(new BigDecimal("1.00")));

            assertEquals("Solde insuffisant", exception.getMessage());
        }

        @Test
        @DisplayName("Doit lever une exception si le montant est négatif")
        void withdraw_should_fail_when_amount_is_negative() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            livret.deposer(new BigDecimal("500.00"));

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> livret.retirer(new BigDecimal("-50.00")));

            assertEquals("Montant invalide", exception.getMessage());
        }

        @Test
        @DisplayName("Doit gérer plusieurs retraits successifs")
        void multiple_withdrawals_should_work() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            livret.deposer(new BigDecimal("1000.00"));

            livret.retirer(new BigDecimal("100.00"));
            livret.retirer(new BigDecimal("200.00"));
            livret.retirer(new BigDecimal("50.00"));

            assertEquals(new BigDecimal("650.00"), livret.getSolde());
        }
    }

    @Nested
    @DisplayName("Gestion de l'espace de dépôt disponible")
    class AvailableSpaceTests {
        @Test
        @DisplayName("Doit calculer correctement l'espace de dépôt restant")
        void getEspaceDisponible_should_calculate_remaining_space() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            livret.deposer(new BigDecimal("300.00"));

            assertEquals(new BigDecimal("700.00"), livret.getEspaceDisponible());
        }

        @Test
        @DisplayName("Doit afficher le plafond complet si le compte est vide")
        void getEspaceDisponible_should_show_full_ceiling_when_empty() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));

            assertEquals(new BigDecimal("1000.00"), livret.getEspaceDisponible());
        }

        @Test
        @DisplayName("Doit être zéro si le compte est au plafond")
        void getEspaceDisponible_should_be_zero_when_at_ceiling() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));
            livret.deposer(new BigDecimal("1000.00"));

            assertEquals(0, livret.getEspaceDisponible().compareTo(BigDecimal.ZERO));
        }
    }

    @Nested
    @DisplayName("Caractéristiques du compte")
    class AccountCharacteristicsTests {
        @Test
        @DisplayName("Doit toujours avoir une limite de découvert de zéro")
        void decouvert_should_always_be_zero() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));

            assertEquals(BigDecimal.ZERO, livret.getMontantDecouvertAutoriser());
        }

        @Test
        @DisplayName("Doit retourner 'Livret d'Épargne' comme type de compte")
        void getTypeCompte_should_return_livret_d_epargne() {
            CompteLivret livret = new CompteLivret("LIVRET-001", new BigDecimal("1000.00"));

            assertEquals("Livret d'Épargne", livret.getTypeCompte());
        }
    }
}
