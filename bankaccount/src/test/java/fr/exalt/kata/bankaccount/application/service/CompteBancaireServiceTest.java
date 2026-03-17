package fr.exalt.kata.bankaccount.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.exalt.kata.bankaccount.application.port.out.CompteBancaireRepository;
import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;
import fr.exalt.kata.bankaccount.domain.model.Releve;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du service CompteBancaire")
class CompteBancaireServiceTest {

    @Mock
    private CompteBancaireRepository compteBancaireRepository;

    @InjectMocks
    private CompteBancaireService compteBancaireService;

    @Nested
    @DisplayName("Opérations de dépôt")
    class DeposerTests {
        @Test
        @DisplayName("Doit mettre à jour le solde et enregistrer le compte lors d'un dépôt")
        void deposer_should_update_balance_and_save_account() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));
            when(compteBancaireRepository.findByNumeroCompte("ACC-001")).thenReturn(Optional.of(compteBancaire));

            compteBancaireService.deposer("ACC-001", new BigDecimal("50.00"));

            assertEquals(new BigDecimal("150.00"), compteBancaire.getSolde());
            verify(compteBancaireRepository).save(compteBancaire);
        }

        @Test
        @DisplayName("Doit lever une exception si le compte n'existe pas")
        void deposer_should_throw_when_account_is_not_found() {
            when(compteBancaireRepository.findByNumeroCompte("ACC-404")).thenReturn(Optional.empty());

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> compteBancaireService.deposer("ACC-404", new BigDecimal("50.00")));

            assertEquals("Compte bancaire non trouvé", exception.getMessage());
            verify(compteBancaireRepository, never()).save(ArgumentMatchers.any());
        }
    }

    @Nested
    @DisplayName("Opérations de retrait")
    class RetirerTests {
        @Test
        @DisplayName("Doit mettre à jour le solde et enregistrer le compte lors d'un retrait")
        void retirer_should_update_balance_and_save_account() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));
            when(compteBancaireRepository.findByNumeroCompte("ACC-001")).thenReturn(Optional.of(compteBancaire));

            compteBancaireService.retirer("ACC-001", new BigDecimal("30.00"));

            assertEquals(new BigDecimal("70.00"), compteBancaire.getSolde());
            verify(compteBancaireRepository).save(compteBancaire);
        }

        @Test
        @DisplayName("Doit lever une exception si le compte n'existe pas")
        void retirer_should_throw_when_account_is_not_found() {
            when(compteBancaireRepository.findByNumeroCompte("ACC-404")).thenReturn(Optional.empty());

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> compteBancaireService.retirer("ACC-404", new BigDecimal("30.00")));

            assertEquals("Compte bancaire non trouvé", exception.getMessage());
            verify(compteBancaireRepository, never()).save(ArgumentMatchers.any());
        }
    }

    @Nested
    @DisplayName("Récupération du relevé")
    class ObtenirReleveTests {
        @Test
        @DisplayName("Doit retourner le relevé du compte")
        void obtenirReleve_should_return_releve() {
            CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("1000.00"));
            when(compteBancaireRepository.findByNumeroCompte("ACC-001")).thenReturn(Optional.of(compteBancaire));

            Releve releve = compteBancaireService.obtenirReleve("ACC-001");

            assertEquals("ACC-001", releve.getNumeroCompte());
            assertEquals(new BigDecimal("1000.00"), releve.getSolde());
            assertEquals("Compte Courant", releve.getTypeCompte());
        }

        @Test
        @DisplayName("Doit lever une exception si le compte n'existe pas")
        void obtenirReleve_should_throw_when_account_is_not_found() {
            when(compteBancaireRepository.findByNumeroCompte("ACC-404")).thenReturn(Optional.empty());

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> compteBancaireService.obtenirReleve("ACC-404"));

            assertEquals("Compte bancaire non trouvé", exception.getMessage());
        }
    }
}