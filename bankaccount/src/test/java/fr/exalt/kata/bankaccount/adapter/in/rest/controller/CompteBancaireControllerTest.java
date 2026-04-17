package fr.exalt.kata.bankaccount.adapter.in.rest.controller;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import fr.exalt.kata.bankaccount.application.port.in.CompteBancaireUseCase;
import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;
import fr.exalt.kata.bankaccount.domain.model.Releve;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Endpoint API REST CompteBancaire")
class CompteBancaireControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CompteBancaireUseCase compteBancaireService;

    @Nested
    @DisplayName("POST /comptebancaire/{numeroCompte}/deposer")
    class DeposerEndpointTests {
        @Test
        @DisplayName("Doit retourner 200 Ok lors d'un dépôt réussi")
        void deposer_should_return_ok_on_success() throws Exception {
            String numeroCompte = "ACC-001";
            BigDecimal montant = new BigDecimal("50.00");

            doNothing().when(compteBancaireService).deposer(numeroCompte, montant);

            mockMvc.perform(post("/comptebancaire/{numeroCompte}/deposer", numeroCompte)
                    .param("montant", montant.toString()))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Dépôt de " + montant + " effectué avec succès"));
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le compte n'existe pas")
        void deposer_should_return_bad_request_when_account_not_found() throws Exception {
            String numeroCompte = "ACC-404";
            BigDecimal montant = new BigDecimal("50.00");

            doThrow(new IllegalArgumentException("Compte bancaire non trouvé"))
                    .when(compteBancaireService).deposer(numeroCompte, montant);

            mockMvc.perform(post("/comptebancaire/{numeroCompte}/deposer", numeroCompte)
                    .param("montant", montant.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Erreur lors du dépôt: Compte bancaire non trouvé"));
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le montant est négatif")
        void deposer_should_return_bad_request_when_amount_invalid() throws Exception {
            String numeroCompte = "ACC-001";
            BigDecimal montant = new BigDecimal("-10.00");

            mockMvc.perform(post("/comptebancaire/{numeroCompte}/deposer", numeroCompte)
                    .param("montant", montant.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Le montant doit être supérieur à zéro"));
        }
    }

    @Nested
    @DisplayName("POST /comptebancaire/{numeroCompte}/retirer")
    class RetirerEndpointTests {
        @Test
        @DisplayName("Doit retourner 200 Ok lors d'un retrait réussi")
        void retirer_should_return_ok_on_success() throws Exception {
            String numeroCompte = "ACC-001";
            BigDecimal montant = new BigDecimal("30.00");

            doNothing().when(compteBancaireService).retirer(numeroCompte, montant);

            mockMvc.perform(post("/comptebancaire/{numeroCompte}/retirer", numeroCompte)
                    .param("montant", montant.toString()))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Retrait de " + montant + " effectué avec succès"));
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le compte n'existe pas")
        void retirer_should_return_bad_request_when_account_not_found() throws Exception {
            String numeroCompte = "ACC-404";
            BigDecimal montant = new BigDecimal("30.00");

            doThrow(new IllegalArgumentException("Compte bancaire non trouvé"))
                    .when(compteBancaireService).retirer(numeroCompte, montant);

            mockMvc.perform(post("/comptebancaire/{numeroCompte}/retirer", numeroCompte)
                    .param("montant", montant.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Erreur lors du retrait: Compte bancaire non trouvé"));
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le solde est insuffisant")
        void retirer_should_return_bad_request_when_balance_insufficient() throws Exception {
            String numeroCompte = "ACC-001";
            BigDecimal montant = new BigDecimal("1000.00");

            doThrow(new IllegalArgumentException("Solde insuffisant"))
                    .when(compteBancaireService).retirer(numeroCompte, montant);

            mockMvc.perform(post("/comptebancaire/{numeroCompte}/retirer", numeroCompte)
                    .param("montant", montant.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Erreur lors du retrait: Solde insuffisant"));
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le montant est négatif")
        void retirer_should_return_bad_request_when_amount_invalid() throws Exception {
            String numeroCompte = "ACC-001";
            BigDecimal montant = new BigDecimal("-10.00");

            mockMvc.perform(post("/comptebancaire/{numeroCompte}/retirer", numeroCompte)
                    .param("montant", montant.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Le montant doit être supérieur à zéro"));
        }
    }

    @Nested
    @DisplayName("POST /comptebancaire/creer/courant")
    class CreerCompteCourantTests {
        @Test
        @DisplayName("Doit retourner 200 Ok avec le compte créé")
        void creerCompteCourant_should_return_ok_on_success() throws Exception {
            BigDecimal solde = new BigDecimal("1000.00");
            BigDecimal montantDecouvert = new BigDecimal("500.00");
            CompteBancaire compteBancaire = new CompteBancaire("ACC-12345678", solde, montantDecouvert);

            when(compteBancaireService.creerCompteCourant("ACC-12345678", solde, montantDecouvert))
                    .thenReturn(compteBancaire);

            mockMvc.perform(post("/comptebancaire/creer/courant")
                    .param("solde", solde.toString())
                    .param("montantDecouvert", montantDecouvert.toString()))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le solde initial manque")
        void creerCompteCourant_should_return_bad_request_when_solde_null() throws Exception {
            BigDecimal montantDecouvert = new BigDecimal("500.00");

            mockMvc.perform(post("/comptebancaire/creer/courant")
                    .param("montantDecouvert", montantDecouvert.toString()))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le solde initial est négatif")
        void creerCompteCourant_should_return_bad_request_when_solde_negative() throws Exception {
            BigDecimal solde = new BigDecimal("-100.00");
            BigDecimal montantDecouvert = new BigDecimal("500.00");

            mockMvc.perform(post("/comptebancaire/creer/courant")
                    .param("solde", solde.toString())
                    .param("montantDecouvert", montantDecouvert.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Le solde ne doit pas être négatif"));
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si la limite de découvert manque")
        void creerCompteCourant_should_return_bad_request_when_montantDecouvert_null() throws Exception {
            BigDecimal solde = new BigDecimal("1000.00");

            mockMvc.perform(post("/comptebancaire/creer/courant")
                    .param("solde", solde.toString()))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si la limite de découvert est négative")
        void creerCompteCourant_should_return_bad_request_when_montantDecouvert_negative() throws Exception {
            BigDecimal solde = new BigDecimal("1000.00");
            BigDecimal montantDecouvert = new BigDecimal("-100.00");

            mockMvc.perform(post("/comptebancaire/creer/courant")
                    .param("solde", solde.toString())
                    .param("montantDecouvert", montantDecouvert.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Le montant découvert ne doit pas être négatif"));
        }
    }

    @Nested
    @DisplayName("POST /comptebancaire/creer/livret")
    class CreerLivretTests {
        @Test
        @DisplayName("Doit retourner 200 Ok avec le compte épargne créé")
        void creerLivret_should_return_ok_on_success() throws Exception {
            BigDecimal plafondDepot = new BigDecimal("5000.00");
            CompteBancaire livret = new CompteBancaire("LIV-12345678", BigDecimal.ZERO, BigDecimal.ZERO);

            when(compteBancaireService.creerLivret("LIV-12345678", plafondDepot))
                    .thenReturn(livret);

            mockMvc.perform(post("/comptebancaire/creer/livret")
                    .param("plafondDepot", plafondDepot.toString()))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le plafond manque")
        void creerLivret_should_return_bad_request_when_plafond_null() throws Exception {
            mockMvc.perform(post("/comptebancaire/creer/livret"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le plafond est zéro")
        void creerLivret_should_return_bad_request_when_plafond_zero() throws Exception {
            BigDecimal plafondDepot = BigDecimal.ZERO;

            mockMvc.perform(post("/comptebancaire/creer/livret")
                    .param("plafondDepot", plafondDepot.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Le plafond doit être supérieur à zéro"));
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le plafond est négatif")
        void creerLivret_should_return_bad_request_when_plafond_negative() throws Exception {
            BigDecimal plafondDepot = new BigDecimal("-500.00");

            mockMvc.perform(post("/comptebancaire/creer/livret")
                    .param("plafondDepot", plafondDepot.toString()))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Le plafond doit être supérieur à zéro"));
        }
    }

    @Nested
    @DisplayName("GET /comptebancaire/{numeroCompte}/releve")
    class ObtenirReleveTests {
        @Test
        @DisplayName("Doit retourner 200 Ok avec le relevé du compte")
        void obtenirReleve_should_return_ok_on_success() throws Exception {
            String numeroCompte = "ACC-001";
            Releve releve = new Releve("Compte Courant", numeroCompte, new BigDecimal("1000.00"), 
                    LocalDateTime.now(), new java.util.ArrayList<>());

            when(compteBancaireService.obtenirReleve(numeroCompte))
                    .thenReturn(releve);

            mockMvc.perform(get("/comptebancaire/{numeroCompte}/releve", numeroCompte))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le compte n'existe pas")
        void obtenirReleve_should_return_bad_request_when_account_not_found() throws Exception {
            String numeroCompte = "ACC-404";

            doThrow(new IllegalArgumentException("Compte bancaire non trouvé"))
                    .when(compteBancaireService).obtenirReleve(numeroCompte);

            mockMvc.perform(get("/comptebancaire/{numeroCompte}/releve", numeroCompte))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Erreur lors de la récupération du relevé: Compte bancaire non trouvé"));
        }

        @Test
        @DisplayName("Doit retourner 400 Bad Request si le numéro de compte est vide")
        void obtenirReleve_should_return_bad_request_when_numero_compte_empty() throws Exception {
            mockMvc.perform(get("/comptebancaire/ /releve"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Le numéro de compte ne doit pas être vide"));
        }
    }
}
