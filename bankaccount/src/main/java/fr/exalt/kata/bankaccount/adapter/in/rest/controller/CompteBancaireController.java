package fr.exalt.kata.bankaccount.adapter.in.rest.controller;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.exalt.kata.bankaccount.application.port.in.CompteBancaireUseCase;
import fr.exalt.kata.bankaccount.domain.model.CompteBancaire;
import fr.exalt.kata.bankaccount.domain.model.Releve;

@RestController
@RequestMapping("/comptebancaire")
public class CompteBancaireController {

    private final CompteBancaireUseCase compteBancaireService;

    public CompteBancaireController(CompteBancaireUseCase compteBancaireService) {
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

    /**
     * Crée un compte courant avec un solde initial et un montant de découvert
     * autorisé.
     * 
     * @param solde            le solde initial du compte (doit être supérieur ou
     *                         égal à zéro)
     * @param montantDecouvert le montant de découvert autorisé (doit être supérieur
     *                         ou égal à zéro)
     * @return une réponse HTTP contenant les détails du compte créé ou un message
     *         d'erreur
     * 
     *         <p>
     *         Codes de réponse possibles :
     *         <ul>
     *         <li>200 OK : Compte courant créé avec succès</li>
     *         <li>400 Bad Request : Solde ou montant de découvert invalide</li>
     *         </ul>
     *         </p>
     * 
     */
    @PostMapping("/creer/courant")
    public ResponseEntity<?> creerCompteCourant(
            @RequestParam BigDecimal solde,
            @RequestParam BigDecimal montantDecouvert) {
        if (solde == null || solde.compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.badRequest().body("Le solde ne doit pas être négatif");
        }
        if (montantDecouvert == null || montantDecouvert.compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.badRequest().body("Le montant découvert ne doit pas être négatif");
        }
        try {
            String numeroCompte = "ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            CompteBancaire resultat = compteBancaireService.creerCompteCourant(numeroCompte, solde, montantDecouvert);
            return ResponseEntity.ok(resultat);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }

    /**
     * Crée un livret avec un plafond de dépôt spécifié.
     * 
     * @param plafondDepot le plafond de dépôt (doit être supérieur à zéro)
     * @return une réponse HTTP contenant les détails du livret créé ou un message
     *         d'erreur
     * 
     *         <p>
     *         Codes de réponse possibles :
     *         <ul>
     *         <li>200 OK : Livret créé avec succès</li>
     *         <li>400 Bad Request : Plafond de dépôt invalide</li>
     *         </ul>
     *         </p>
     */
    @PostMapping("/creer/livret")
    public ResponseEntity<?> creerLivret(@RequestParam BigDecimal plafondDepot) {
        if (plafondDepot == null || plafondDepot.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Le plafond doit être supérieur à zéro");
        }
        try {
            String numeroCompte = "LIV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            CompteBancaire resultat = compteBancaireService.creerLivret(numeroCompte, plafondDepot);
            return ResponseEntity.ok(resultat);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }

    /**
     * Récupère le relevé mensuel d'un compte bancaire identifié par son numéro.
     *
     * @param numeroCompte le numéro du compte bancaire
     * @return une réponse HTTP contenant le relevé du compte
     *
     *         <p>
     *         Codes de réponse possibles :
     *         <ul>
     *         <li>200 OK : Relevé récupéré avec succès</li>
     *         <li>400 Bad Request : Numéro de compte invalide ou compte non
     *         trouvé</li>
     *         </ul>
     *         </p>
     */
    @GetMapping("/{numeroCompte}/releve")
    public ResponseEntity<?> obtenirReleve(@PathVariable String numeroCompte) {
        if (numeroCompte == null || numeroCompte.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Le numéro de compte ne doit pas être vide");
        }
        try {
            Releve releve = compteBancaireService.obtenirReleve(numeroCompte);
            return ResponseEntity.ok(releve);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Erreur lors de la récupération du relevé: " + e.getMessage());
        }
    }
}