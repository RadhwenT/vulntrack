package com.vulntrack.actif.web.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vulntrack.actif.dto.ActifRapportResponse;
import com.vulntrack.actif.dto.VulnerabiliteClient;
import com.vulntrack.actif.dto.VulnerabiliteDto;
import com.vulntrack.actif.exceptions.ActifDejaExistantException;
import com.vulntrack.actif.exceptions.ActifNotFoundException;
import com.vulntrack.actif.exceptions.ActifSuppressionImpossibleException;
import com.vulntrack.actif.exceptions.ServiceIndisponibleException;
import com.vulntrack.actif.model.Actif;
import com.vulntrack.actif.model.Environnement;
import com.vulntrack.actif.model.TypeActif;
import com.vulntrack.actif.repositories.ActifRepository;

import feign.FeignException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Controller REST des actifs.
 * @RequestMapping("/api/actifs") : préfixe commun à toutes les routes de la classe.
 * C'est aussi le préfixe utilisé par la route explicite de la Gateway (Path=/api/actifs/**).
 */
@RestController
@RequestMapping("/api/actifs")
@Tag(name = "Actifs", description = "Gestion du parc informatique (serveurs, postes, applications, réseau)")
public class ActifController {

	final ActifRepository repo;
	final VulnerabiliteClient vulnerabiliteClient; // client OpenFeign vers VulnerabiliteService

	// Injection par constructeur (comme en TP) : Spring fournit le repository ET le client Feign
	ActifController(ActifRepository repo, VulnerabiliteClient vulnerabiliteClient) {
		this.repo = repo;
		this.vulnerabiliteClient = vulnerabiliteClient;
	}

	// ---------------------------------------------------------------- LECTURE

	@Operation(summary = "Lister tous les actifs")
	@GetMapping
	public List<Actif> listerActifs() {
		return repo.findAll();
	}

	@Operation(summary = "Récupérer un actif par son id",
			description = "Utilisé aussi par VulnerabiliteService via OpenFeign pour vérifier qu'un actif existe")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Actif trouvé"),
			@ApiResponse(responseCode = "404", description = "Actif introuvable (ActifNotFoundException)") })
	@GetMapping("/{id}")
	public Actif afficherUnActif(@PathVariable Long id) {
		// orElseThrow : si l'Optional est vide, on lance notre exception personnalisée
		return repo.findById(id).orElseThrow(() -> new ActifNotFoundException(id));
	}

	@Operation(summary = "Lister les actifs d'un environnement", description = "PROD, TEST ou DEV")
	@GetMapping("/environnement/{environnement}")
	public List<Actif> parEnvironnement(@PathVariable Environnement environnement) {
		return repo.findByEnvironnement(environnement);
	}

	@Operation(summary = "Lister les actifs d'un type", description = "SERVEUR, POSTE, APPLICATION ou RESEAU")
	@GetMapping("/type/{type}")
	public List<Actif> parType(@PathVariable TypeActif type) {
		return repo.findByType(type);
	}

	@Operation(summary = "Rechercher des actifs par nom",
			description = "Recherche partielle, insensible à la casse (ex. ?nom=web trouve srv-web-01)")
	@GetMapping("/recherche")
	public List<Actif> rechercher(@RequestParam String nom) {
		return repo.findByNomContainingIgnoreCase(nom);
	}

	// ---------------------------------------------------------------- ÉCRITURE

	@Operation(summary = "Ajouter un actif")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Actif créé"),
			@ApiResponse(responseCode = "400", description = "Données invalides (validation)"),
			@ApiResponse(responseCode = "409", description = "Nom déjà utilisé (ActifDejaExistantException)") })
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED) // 201 au lieu de 200 : convention REST pour une création
	public Actif ajouterActif(@Valid @RequestBody Actif actif) { // @Valid déclenche les contrôles @NotBlank...
		if (repo.existsByNom(actif.getNom())) {
			throw new ActifDejaExistantException(actif.getNom());
		}
		actif.setId(null); // on ignore un id éventuellement envoyé : c'est MySQL qui le génère
		return repo.save(actif);
	}

	@Operation(summary = "Modifier un actif")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Actif modifié"),
			@ApiResponse(responseCode = "400", description = "Données invalides (validation)"),
			@ApiResponse(responseCode = "404", description = "Actif introuvable"),
			@ApiResponse(responseCode = "409", description = "Nom déjà utilisé par un autre actif") })
	@PutMapping("/{id}")
	public Actif modifierActif(@PathVariable Long id, @Valid @RequestBody Actif actif) {
		if (!repo.existsById(id)) {
			throw new ActifNotFoundException(id);
		}
		if (repo.existsByNomAndIdNot(actif.getNom(), id)) {
			throw new ActifDejaExistantException(actif.getNom());
		}
		actif.setId(id); // save() avec un id existant = UPDATE (sans id = INSERT)
		return repo.save(actif);
	}

	/*
	 * SUPPRESSION D'UN ACTIF : 2 appels OpenFeign vers VulnerabiliteService
	 *
	 * SCÉNARIO OPENFEIGN n°3 : combien de failles NON corrigées ? S'il en reste -> refus (409).
	 * SCÉNARIO OPENFEIGN n°5 : sinon, suppression EN CASCADE de l'historique des failles
	 *                          corrigées, pour ne laisser aucune vulnérabilité "orpheline"
	 *                          (actifId pointant vers un actif qui n'existe plus).
	 * Ordre volontaire : on supprime l'historique AVANT l'actif. Si VulnerabiliteService
	 * tombe entre-temps, l'actif n'est pas supprimé (503) et les données restent cohérentes.
	 */
	@Operation(summary = "Supprimer un actif (et l'historique de ses failles corrigées)",
			description = "Refusé si l'actif a encore des vulnérabilités non corrigées. Sinon, les failles corrigées "
					+ "sont supprimées en cascade dans VulnerabiliteService (OpenFeign), puis l'actif")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Actif supprimé (message avec le nombre de failles supprimées)"),
			@ApiResponse(responseCode = "404", description = "Actif introuvable"),
			@ApiResponse(responseCode = "409", description = "Failles non corrigées (ActifSuppressionImpossibleException)"),
			@ApiResponse(responseCode = "503", description = "VulnerabiliteService indisponible") })
	@DeleteMapping("/{id}")
	public String supprimerActif(@PathVariable Long id) {
		if (!repo.existsById(id)) {
			throw new ActifNotFoundException(id);
		}
		long historiqueSupprime;
		try {
			// Appel Feign n°1 : vérification
			long nonCorrigees = vulnerabiliteClient.nombreNonCorrigees(id);
			if (nonCorrigees > 0) {
				throw new ActifSuppressionImpossibleException(id, nonCorrigees);
			}
			// Appel Feign n°2 : suppression en cascade de l'historique
			historiqueSupprime = vulnerabiliteClient.supprimerHistoriqueCorrigees(id);
		} catch (FeignException e) {
			// Service arrêté ou absent d'Eureka : par prudence, on NE supprime PAS l'actif
			throw new ServiceIndisponibleException("VulnerabiliteService");
		}
		repo.deleteById(id);
		// Message lisible, comme le "n commande(s) supprimée(s)" du TP Commande
		return "Actif " + id + " supprimé, ainsi que " + historiqueSupprime + " vulnérabilité(s) corrigée(s) de son historique";
	}

	// ---------------------------------------------------------------- AGRÉGATION (OpenFeign)

	/*
	 * SCÉNARIO OPENFEIGN n°4 (ActifService -> VulnerabiliteService)
	 * Rapport de sécurité d'un actif : l'actif (MySQL) + ses vulnérabilités (MongoDB)
	 * + des statistiques calculées ici. Équivalent du "détails d'une commande" du TP.
	 */
	@Operation(summary = "Rapport de sécurité d'un actif",
			description = "Actif + ses vulnérabilités (récupérées via OpenFeign) + niveau de risque")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Rapport généré"),
			@ApiResponse(responseCode = "404", description = "Actif introuvable"),
			@ApiResponse(responseCode = "503", description = "VulnerabiliteService indisponible") })
	@GetMapping("/{id}/rapport")
	public ActifRapportResponse rapport(@PathVariable Long id) {
		Actif actif = repo.findById(id).orElseThrow(() -> new ActifNotFoundException(id));

		List<VulnerabiliteDto> vulns;
		try {
			vulns = vulnerabiliteClient.vulnerabilitesDeLActif(id); // <-- appel HTTP via Feign
		} catch (FeignException e) {
			throw new ServiceIndisponibleException("VulnerabiliteService");
		}

		// Statistiques calculées avec les Streams Java
		List<VulnerabiliteDto> nonCorrigees = vulns.stream()
				.filter(v -> !"CORRIGEE".equals(v.getStatut()))
				.toList();
		int enRetard = (int) nonCorrigees.stream()
				.filter(v -> v.getDateLimiteCorrection() != null && v.getDateLimiteCorrection().isBefore(LocalDate.now()))
				.count();
		double scoreMax = nonCorrigees.stream()
				.mapToDouble(VulnerabiliteDto::getScoreCvss)
				.max()
				.orElse(0.0); // aucune faille ouverte -> 0

		return new ActifRapportResponse(actif, vulns.size(), nonCorrigees.size(), enRetard, scoreMax,
				niveauRisque(nonCorrigees.isEmpty(), scoreMax), vulns);
	}

	// Niveau de risque global de l'actif (mêmes seuils que la gravité CVSS)
	private String niveauRisque(boolean aucuneFaille, double scoreMax) {
		if (aucuneFaille) return "AUCUN";
		if (scoreMax >= 9.0) return "CRITIQUE";
		if (scoreMax >= 7.0) return "ELEVE";
		if (scoreMax >= 4.0) return "MOYEN";
		return "FAIBLE";
	}
}
