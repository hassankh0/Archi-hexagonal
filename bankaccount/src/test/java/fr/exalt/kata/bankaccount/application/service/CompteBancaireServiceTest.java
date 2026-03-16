package fr.exalt.kata.bankaccount.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.exalt.kata.bankaccount.application.port.out.CompteBancaireRepository;
import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;

@ExtendWith(MockitoExtension.class)
class CompteBancaireServiceTest {

    @Mock
    private CompteBancaireRepository compteBancaireRepository;

    @InjectMocks
    private CompteBancaireService compteBancaireService;

    @Test
    void deposer_should_update_balance_and_save_account() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));
        when(compteBancaireRepository.findByNumeroCompte("ACC-001")).thenReturn(Optional.of(compteBancaire));

        compteBancaireService.deposer("ACC-001", new BigDecimal("50.00"));

        assertEquals(new BigDecimal("150.00"), compteBancaire.getSolde());
        verify(compteBancaireRepository).save(compteBancaire);
    }

    @Test
    void deposer_should_throw_when_account_is_not_found() {
        when(compteBancaireRepository.findByNumeroCompte("ACC-404")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> compteBancaireService.deposer("ACC-404", new BigDecimal("50.00")));

        assertEquals("Compte bancaire non trouvé", exception.getMessage());
        verify(compteBancaireRepository, never()).save(ArgumentMatchers.any());
    }

    @Test
    void retirer_should_update_balance_and_save_account() {
        CompteBancaire compteBancaire = new CompteBancaire("ACC-001", new BigDecimal("100.00"));
        when(compteBancaireRepository.findByNumeroCompte("ACC-001")).thenReturn(Optional.of(compteBancaire));

        compteBancaireService.retirer("ACC-001", new BigDecimal("30.00"));

        assertEquals(new BigDecimal("70.00"), compteBancaire.getSolde());
        verify(compteBancaireRepository).save(compteBancaire);
    }

    @Test
    void retirer_should_throw_when_account_is_not_found() {
        when(compteBancaireRepository.findByNumeroCompte("ACC-404")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> compteBancaireService.retirer("ACC-404", new BigDecimal("30.00")));

        assertEquals("Compte bancaire non trouvé", exception.getMessage());
        verify(compteBancaireRepository, never()).save(ArgumentMatchers.any());
    }
}