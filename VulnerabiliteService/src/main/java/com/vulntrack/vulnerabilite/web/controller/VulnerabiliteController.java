package com.vulntrack.vulnerabilite.web.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vulntrack.vulnerabilite.dto.ActifClient;
import com.vulntrack.vulnerabilite.dto.ActifDto;
import com.vulntrack.vulnerabilite.dto.VulnerabiliteDetailsResponse;
import com.vulntrack.vulnerabilite.exceptions.ActifIntrouvableException;
import com.vulntrack.vulnerabilite.exceptions.CveDejaOuverteException;
import com.vulntrack.vulnerabilite.exceptions.ServiceIndisponibleException;
import com.vulntrack.vulnerabilite.exceptions.TransitionStatutInvalideException;
import com.vulntrack.vulnerabilite.exceptions.VulnerabiliteNotFoundException;
import com.vulntrack.vulnerabilite.model.Gravite;
import com.vulntrack.vulnerabilite.model.Statut;
import com.vulntrack.vulnerabilite.model.Vulnerabilite;
import com.vulntrack.vulnerabilite.repositories.VulnerabiliteRepository;

import feign.FeignException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Controller REST des vulnérabilités.
 * Préfixe /api/vulnerabilites = celui de la route explicite de la Gateway.
 */
@RestController
@RequestMapping("/api/vulnerabilites")
@Tag(name = "Vulnérabilités", description = "Suivi des failles de sécurité (CVE) détectées sur les actifs")
public class VulnerabiliteController {

	final VulnerabiliteRepository repo;
	final ActifClient actifClient; // client OpenFeign vers ActifService

	VulnerabiliteController(VulnerabiliteRepository repo, ActifClient actifClient) {
		this.repo = repo;
		this.actifClient = actifClient;
	}

	/**
	 * Appel OpenFeign commun : récupère l'actif auprès d'ActifService et traduit les erreurs
	 * techniques de Feign en exceptions métier claires.
	 * - FeignException.NotFound : ActifService a répondu 404 -> l'actif n'existe pas
	 * - autre FeignException     : service arrêté, absent d'Eureka, erreur réseau -> 503
	 */
	private ActifDto recupererActif(Long actifId) {
		try {
			return actifClient.actifParId(actifId); // <-- appel HTTP vers ActifService
		} catch (FeignException.NotFound e) {
			throw new ActifIntrouvableException(actifId);
		} catch (FeignException e) {
			throw new ServiceIndisponibleException("ActifService");
		}
	}

	// ---------------------------------------------------------------- LECTURE

	@Operation(summary = "Lister toutes les vulnérabilités")
	@GetMapping
	public List<Vulnerabilite> lister() {
		return repo.findAll();
	}

	@Operation(summary = "Récupérer une vulnérabilité par son id (ObjectId MongoDB)")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Vulnérabilité trouvée"),
			@ApiResponse(responseCode = "404", description = "Introuvable (VulnerabiliteNotFoundException)") })
	@GetMapping("/{id}")
	public Vulnerabilite afficherUne(@PathVariable String id) {
		return repo.findById(id).orElseThrow(() -> new VulnerabiliteNotFoundException(id));
	}

	@Operation(summary = "Lister les vulnérabilités d'un actif",
			description = "Le côté « n » de la relation 1-n. Appelé par ActifService via OpenFeign (étape 4)")
	@GetMapping("/actif/{actifId}")
	public List<Vulnerabilite> parActif(@PathVariable Long actifId) {
		return repo.findByActifId(actifId);
	}

	@Operation(summary = "Compter les vulnérabilités non corrigées d'un actif",
			description = "Utilisé par ActifService (OpenFeign) avant de supprimer un actif")
	@GetMapping("/actif/{actifId}/non-corrigees/count")
	public long nombreNonCorrigees(@PathVariable Long actifId) {
		return repo.countByActifIdAndStatutNot(actifId, Statut.CORRIGEE);
	}

	/*
	 * SCÉNARIO OPENFEIGN n°2 (VulnerabiliteService -> ActifService)
	 * Détails d'une vulnérabilité enrichis avec les informations de son actif.
	 */
	@Operation(summary = "Détails d'une vulnérabilité avec son actif",
			description = "La vulnérabilité (MongoDB) + l'actif concerné récupéré auprès d'ActifService via OpenFeign")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Détails renvoyés"),
			@ApiResponse(responseCode = "404", description = "Vulnérabilité ou actif introuvable"),
			@ApiResponse(responseCode = "503", description = "ActifService indisponible") })
	@GetMapping("/{id}/details")
	public VulnerabiliteDetailsResponse details(@PathVariable String id) {
		Vulnerabilite v = repo.findById(id).orElseThrow(() -> new VulnerabiliteNotFoundException(id));
		ActifDto actif = recupererActif(v.getActifId());
		return new VulnerabiliteDetailsResponse(v, actif);
	}

	@Operation(summary = "Lister par statut", description = "OUVERTE, EN_COURS ou CORRIGEE")
	@GetMapping("/statut/{statut}")
	public List<Vulnerabilite> parStatut(@PathVariable Statut statut) {
		return repo.findByStatut(statut);
	}

	@Operation(summary = "Lister par gravité", description = "FAIBLE, MOYENNE, ELEVEE ou CRITIQUE")
	@GetMapping("/gravite/{gravite}")
	public List<Vulnerabilite> parGravite(@PathVariable Gravite gravite) {
		return repo.findByGravite(gravite);
	}

	@Operation(summary = "Lister les vulnérabilités en retard",
			description = "Non corrigées et dont la date limite de correction est dépassée")
	@GetMapping("/en-retard")
	public List<Vulnerabilite> enRetard() {
		return repo.findByStatutNotAndDateLimiteCorrectionBefore(Statut.CORRIGEE, LocalDate.now());
	}

	// ---------------------------------------------------------------- ÉCRITURE

	/*
	 * SCÉNARIO OPENFEIGN n°1 (VulnerabiliteService -> ActifService)
	 * Avant d'enregistrer une faille, on interroge ActifService :
	 *  a) l'actif existe-t-il ? sinon 404 (ActifIntrouvableException)
	 *  b) est-il en PROD ? si oui, le délai de correction est divisé par 2
	 */
	@Operation(summary = "Signaler une nouvelle vulnérabilité sur un actif",
			description = "Vérifie l'actif via OpenFeign ; gravité, statut (OUVERTE) et date limite calculés automatiquement "
					+ "(délai divisé par 2 si l'actif est en PROD)")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Vulnérabilité créée"),
			@ApiResponse(responseCode = "400", description = "Données invalides (validation)"),
			@ApiResponse(responseCode = "404", description = "Actif inexistant (ActifIntrouvableException)"),
			@ApiResponse(responseCode = "503", description = "ActifService indisponible"),
			@ApiResponse(responseCode = "409", description = "CVE déjà ouverte sur cet actif (CveDejaOuverteException)") })
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Vulnerabilite signaler(@Valid @RequestBody Vulnerabilite v) {
		// a) + b) : appel OpenFeign (lance 404 ou 503 si problème)
		ActifDto actif = recupererActif(v.getActifId());

		// Règle : pas de doublon d'une CVE non corrigée sur le même actif
		if (repo.existsByActifIdAndCveIdAndStatutNot(v.getActifId(), v.getCveId(), Statut.CORRIGEE)) {
			throw new CveDejaOuverteException(v.getCveId(), v.getActifId());
		}
		v.setId(null);               // l'id est généré par MongoDB
		v.setStatut(Statut.OUVERTE); // toute nouvelle faille commence OUVERTE
		v.setDateCorrection(null);
		if (v.getDateDetection() == null) {
			v.setDateDetection(LocalDate.now());
		}
		// Règle inter-services : délai réduit de moitié si l'actif est en production
		v.calculerGraviteEtEcheance(actif.estEnProduction());
		return repo.save(v);
	}

	@Operation(summary = "Faire avancer le statut d'une vulnérabilité",
			description = "Seules les transitions OUVERTE -> EN_COURS -> CORRIGEE sont autorisées. "
					+ "Exemple : PATCH /api/vulnerabilites/{id}/statut?nouveau=EN_COURS")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Statut modifié"),
			@ApiResponse(responseCode = "400", description = "Transition interdite (TransitionStatutInvalideException)"),
			@ApiResponse(responseCode = "404", description = "Vulnérabilité introuvable") })
	@PatchMapping("/{id}/statut") // PATCH = modification PARTIELLE (un seul champ), contrairement à PUT
	public Vulnerabilite changerStatut(@PathVariable String id, @RequestParam Statut nouveau) {
		Vulnerabilite v = repo.findById(id).orElseThrow(() -> new VulnerabiliteNotFoundException(id));
		if (!v.getStatut().peutPasserA(nouveau)) {
			throw new TransitionStatutInvalideException(v.getStatut(), nouveau);
		}
		v.setStatut(nouveau);
		if (nouveau == Statut.CORRIGEE) {
			v.setDateCorrection(LocalDate.now()); // date de correction remplie automatiquement
		}
		return repo.save(v); // save() avec un id existant = mise à jour du document
	}

	/*
	 * Utilisé par ActifService (SCÉNARIO OPENFEIGN n°5) lors de la suppression d'un actif :
	 * supprime l'HISTORIQUE des failles corrigées de cet actif.
	 * Par sécurité, seules les failles CORRIGEE sont supprimées : même appelé seul,
	 * cet endpoint ne peut jamais effacer une faille encore ouverte.
	 */
	@Operation(summary = "Supprimer l'historique des failles corrigées d'un actif",
			description = "Appelé par ActifService via OpenFeign avant la suppression d'un actif. "
					+ "Ne supprime QUE les failles au statut CORRIGEE ; renvoie le nombre supprimé")
	@DeleteMapping("/actif/{actifId}/corrigees")
	public long supprimerCorrigeesDeLActif(@PathVariable Long actifId) {
		return repo.deleteByActifIdAndStatut(actifId, Statut.CORRIGEE);
	}

	@Operation(summary = "Supprimer une vulnérabilité")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Supprimée"),
			@ApiResponse(responseCode = "404", description = "Introuvable") })
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void supprimer(@PathVariable String id) {
		if (!repo.existsById(id)) {
			throw new VulnerabiliteNotFoundException(id);
		}
		repo.deleteById(id);
	}
}
