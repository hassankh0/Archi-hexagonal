package fr.exalt.kata.bankaccount.adapter.in.rest.controller;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import fr.exalt.kata.bankaccount.application.port.in.CompteBancaireUserCase;

@SpringBootTest
@AutoConfigureMockMvc
class CompteBancaireControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CompteBancaireUserCase compteBancaireService;

    @Test
    void deposer_should_return_ok_on_success() throws Exception {
        String numeroCompte = "ACC-001";
        BigDecimal montant = new BigDecimal("50.00");

        doNothing().when(compteBancaireService).deposer(numeroCompte, montant);

        mockMvc.perform(post("/accounts/deposer")
                .param("numeroCompte", numeroCompte)
                .param("montant", montant.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string("Dépôt de " + montant + " effectué avec succès"));
    }

    @Test
    void deposer_should_return_bad_request_when_account_not_found() throws Exception {
        String numeroCompte = "ACC-404";
        BigDecimal montant = new BigDecimal("50.00");

        doThrow(new IllegalArgumentException("Compte bancaire non trouvé"))
                .when(compteBancaireService).deposer(numeroCompte, montant);

        mockMvc.perform(post("/accounts/deposer")
                .param("numeroCompte", numeroCompte)
                .param("montant", montant.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Erreur lors du dépôt: Compte bancaire non trouvé"));
    }

    @Test
    void deposer_should_return_bad_request_when_amount_invalid() throws Exception {
        String numeroCompte = "ACC-001";
        BigDecimal montant = new BigDecimal("-10.00");

        doThrow(new IllegalArgumentException("Montant invalide"))
                .when(compteBancaireService).deposer(numeroCompte, montant);

        mockMvc.perform(post("/accounts/deposer")
                .param("numeroCompte", numeroCompte)
                .param("montant", montant.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Erreur lors du dépôt: Montant invalide"));
    }

    @Test
    void retirer_should_return_ok_on_success() throws Exception {
        String numeroCompte = "ACC-001";
        BigDecimal montant = new BigDecimal("30.00");

        doNothing().when(compteBancaireService).retirer(numeroCompte, montant);

        mockMvc.perform(post("/accounts/retirer")
                .param("numeroCompte", numeroCompte)
                .param("montant", montant.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string("Retrait de " + montant + " effectué avec succès"));
    }

    @Test
    void retirer_should_return_bad_request_when_account_not_found() throws Exception {
        String numeroCompte = "ACC-404";
        BigDecimal montant = new BigDecimal("30.00");

        doThrow(new IllegalArgumentException("Compte bancaire non trouvé"))
                .when(compteBancaireService).retirer(numeroCompte, montant);

        mockMvc.perform(post("/accounts/retirer")
                .param("numeroCompte", numeroCompte)
                .param("montant", montant.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Erreur lors du retrait: Compte bancaire non trouvé"));
    }

    @Test
    void retirer_should_return_bad_request_when_balance_insufficient() throws Exception {
        String numeroCompte = "ACC-001";
        BigDecimal montant = new BigDecimal("1000.00");

        doThrow(new IllegalArgumentException("Solde insuffisant"))
                .when(compteBancaireService).retirer(numeroCompte, montant);

        mockMvc.perform(post("/accounts/retirer")
                .param("numeroCompte", numeroCompte)
                .param("montant", montant.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Erreur lors du retrait: Solde insuffisant"));
    }

    @Test
    void retirer_should_return_bad_request_when_amount_invalid() throws Exception {
        String numeroCompte = "ACC-001";
        BigDecimal montant = new BigDecimal("-10.00");

        doThrow(new IllegalArgumentException("Montant invalide"))
                .when(compteBancaireService).retirer(numeroCompte, montant);

        mockMvc.perform(post("/accounts/retirer")
                .param("numeroCompte", numeroCompte)
                .param("montant", montant.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Erreur lors du retrait: Montant invalide"));
    }
}
