package com.vulntrack.actif.dto;

import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) : copie SIMPLIFIÉE d'une vulnérabilité, juste pour recevoir le JSON
 * renvoyé par VulnerabiliteService (comme ProductDto dans le TP Commande).
 *
 * Pourquoi ne pas réutiliser la classe Vulnerabilite ? Parce que chaque micro-service est
 * INDÉPENDANT : ActifService ne doit pas dépendre du code (ni des annotations MongoDB) de l'autre.
 * gravite et statut sont des String : pas besoin de recopier les enums de l'autre service.
 * Les champs absents du DTO sont simplement ignorés par Jackson.
 */
public class VulnerabiliteDto {

	private String id;
	private String cveId;
	private String titre;
	private Double scoreCvss;
	private String gravite;
	private String statut;
	private LocalDate dateLimiteCorrection;

	public VulnerabiliteDto() {
		super();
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

	public String getGravite() {
		return gravite;
	}

	public void setGravite(String gravite) {
		this.gravite = gravite;
	}

	public String getStatut() {
		return statut;
	}

	public void setStatut(String statut) {
		this.statut = statut;
	}

	public LocalDate getDateLimiteCorrection() {
		return dateLimiteCorrection;
	}

	public void setDateLimiteCorrection(LocalDate dateLimiteCorrection) {
		this.dateLimiteCorrection = dateLimiteCorrection;
	}

}
