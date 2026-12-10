package com.vulntrack.vulnerabilite.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Document MongoDB : chaque objet = un document JSON dans la collection "vulnerabilites".
 *
 * Différences avec une entité JPA :
 * - @Document au lieu de @Entity ; pas de table, pas de colonnes fixes (schemaless) ;
 * - @Id vient de org.springframework.data.annotation (et non jakarta.persistence) ;
 * - l'id est un String : MongoDB génère un ObjectId (ex. "674dcb2f9a1e3b5c7d8e9f01") ;
 * - on peut stocker directement une LISTE (references) dans le document, sans table de jointure.
 *
 * Relation 1-n : "actifId" contient l'id de l'actif (stocké dans MySQL par ActifService).
 */
@Document(collection = "vulnerabilites")
public class Vulnerabilite {

	@Id
	private String id;

	// Format officiel : CVE-ANNÉE-NUMÉRO (ex. CVE-2021-44228)
	@NotBlank(message = "L'identifiant CVE est obligatoire")
	@Pattern(regexp = "^CVE-\\d{4}-\\d{4,}$", message = "Format attendu : CVE-AAAA-NNNN (ex. CVE-2021-44228)")
	private String cveId;

	@NotBlank(message = "Le titre est obligatoire")
	private String titre;

	@NotNull(message = "Le score CVSS est obligatoire")
	@DecimalMin(value = "0.0", message = "Le score CVSS est compris entre 0 et 10")
	@DecimalMax(value = "10.0", message = "Le score CVSS est compris entre 0 et 10")
	private Double scoreCvss;

	private Gravite gravite;              // calculée automatiquement (jamais envoyée par le client)
	private Statut statut;                // OUVERTE à la création
	private LocalDate dateDetection;      // aujourd'hui par défaut
	private LocalDate dateLimiteCorrection; // calculée : dateDetection + délai selon la gravité
	private LocalDate dateCorrection;     // remplie quand le statut passe à CORRIGEE

	@NotNull(message = "L'id de l'actif concerné est obligatoire")
	private Long actifId;                 // <-- clé de la relation 1-n vers ActifService

	private List<String> references = new ArrayList<>(); // liens (avis éditeur, NVD...) : liste stockée dans le document

	public Vulnerabilite() {
		super();
	}

	public Vulnerabilite(String cveId, String titre, Double scoreCvss, Long actifId, LocalDate dateDetection) {
		super();
		this.cveId = cveId;
		this.titre = titre;
		this.scoreCvss = scoreCvss;
		this.actifId = actifId;
		this.dateDetection = dateDetection;
	}

	/**
	 * Règles métier appliquées à la création :
	 * 1) gravité déduite du score CVSS ;
	 * 2) date limite = date de détection + délai de la gravité,
	 *    DIVISÉ PAR 2 si l'actif est en production (information fournie par ActifService à l'étape 4).
	 */
	public void calculerGraviteEtEcheance(boolean actifEnProduction) {
		this.gravite = Gravite.depuisScore(scoreCvss);
		int delai = gravite.getDelaiJours();
		if (actifEnProduction) {
			delai = delai / 2;
		}
		this.dateLimiteCorrection = dateDetection.plusDays(delai);
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCveId() {
		return cveId;
	}

	public void setCveId(String cveId) {
		this.cveId = cveId;
	}

	public String getTitre() {
		return titre;
	}

	public void setTitre(String titre) {
		this.titre = titre;
	}

	public Double getScoreCvss() {
		return scoreCvss;
	}

	public void setScoreCvss(Double scoreCvss) {
		this.scoreCvss = scoreCvss;
	}

	public Gravite getGravite() {
		return gravite;
	}

	public void setGravite(Gravite gravite) {
		this.gravite = gravite;
	}

	public Statut getStatut() {
		return statut;
	}

	public void setStatut(Statut statut) {
		this.statut = statut;
	}

	public LocalDate getDateDetection() {
		return dateDetection;
	}

	public void setDateDetection(LocalDate dateDetection) {
		this.dateDetection = dateDetection;
	}

	public LocalDate getDateLimiteCorrection() {
		return dateLimiteCorrection;
	}

	public void setDateLimiteCorrection(LocalDate dateLimiteCorrection) {
		this.dateLimiteCorrection = dateLimiteCorrection;
	}

	public LocalDate getDateCorrection() {
		return dateCorrection;
	}

	public void setDateCorrection(LocalDate dateCorrection) {
		this.dateCorrection = dateCorrection;
	}

	public Long getActifId() {
		return actifId;
	}

	public void setActifId(Long actifId) {
		this.actifId = actifId;
	}

	public List<String> getReferences() {
		return references;
	}

	public void setReferences(List<String> references) {
		this.references = references;
	}

}
