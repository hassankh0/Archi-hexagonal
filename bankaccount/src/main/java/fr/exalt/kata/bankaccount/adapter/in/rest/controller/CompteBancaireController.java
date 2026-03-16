package fr.exalt.kata.bankaccount.adapter.in.rest.controller;

import java.math.BigDecimal;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.exalt.kata.bankaccount.application.port.in.CompteBancaireUserCase;

@RestController
@RequestMapping("/comptebancaire")
public class CompteBancaireController {

    private final CompteBancaireUserCase compteBancaireService;

    public CompteBancaireController(CompteBancaireUserCase compteBancaireService) {
        this.compteBancaireService = compteBancaireService;
    }

    /**
     * Effectue un dépôt d'un montant spécifié sur le compte bancaire identifié par
     * son numéro.
     *
     * @param numeroCompte le numéro du compte bancaire à créditer
     * @param montant      le montant à déposer (doit être supérieur à zéro)
     * @return une réponse HTTP indiquant le succès ou l'échec de l'opération
     *
     *         <p>
     *         Codes de réponse possibles :
     *         <ul>
     *         <li>200 OK : Dépôt effectué avec succès</li>
     *         <li>400 Bad Request : Montant invalide ou erreur lors du dépôt</li>
     *         </ul>
     *         </p>
     */
    @PostMapping("/{numeroCompte}/deposer")
    public ResponseEntity<String> deposer(
            @PathVariable String numeroCompte,
            @RequestParam BigDecimal montant) {

        if (numeroCompte == null || numeroCompte.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Le numéro de compte ne doit pas être vide");
        }
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Le montant doit être supérieur à zéro");
        }
        try {
            compteBancaireService.deposer(numeroCompte, montant);
            return ResponseEntity.ok("Dépôt de " + montant + " effectué avec succès");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Erreur lors du dépôt: " + e.getMessage());
        }
    }

    /**
     * Effectue un retrait d'un montant spécifié depuis le compte bancaire identifié
     * par son numéro.
     *
     * @param numeroCompte le numéro du compte bancaire à débiter
     * @param montant      le montant à retirer (doit être supérieur à zéro)
     * @return une réponse HTTP indiquant le succès ou l'échec de l'opération
     *
     *         <p>
     *         Codes de réponse possibles :
     *         <ul>
     *         <li>200 OK : Retrait effectué avec succès</li>
     *         <li>400 Bad Request : Montant invalide ou erreur lors du retrait</li>
     *         </ul>
     *         </p>
     */
    @PostMapping("/{numeroCompte}/retirer")
    public ResponseEntity<String> retirer(
            @PathVariable String numeroCompte,
            @RequestParam BigDecimal montant) {
        if (numeroCompte == null || numeroCompte.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Le numéro de compte ne doit pas être vide");
        }
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Le montant doit être supérieur à zéro");
        }
        try {
            compteBancaireService.retirer(numeroCompte, montant);
            return ResponseEntity.ok("Retrait de " + montant + " effectué avec succès");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Erreur lors du retrait: " + e.getMessage());
        }
    }
}