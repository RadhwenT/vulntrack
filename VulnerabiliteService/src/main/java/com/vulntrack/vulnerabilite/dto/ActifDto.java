package com.vulntrack.vulnerabilite.dto;

/**
 * DTO : les seuls champs d'un actif dont VulnerabiliteService a besoin.
 * Les autres champs du JSON (adresseIp, responsable...) sont ignorés par Jackson.
 * environnement est un String ("PROD", "TEST", "DEV") : pas de dépendance au code d'ActifService.
 */
public class ActifDto {

	private Long id;
	private String nom;
	private String type;
	private String environnement;

	public ActifDto() {
		super();
	}

	/** Règle métier : un actif en production impose un délai de correction réduit de moitié. */
	public boolean estEnProduction() {
		return "PROD".equals(environnement);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getEnvironnement() {
		return environnement;
	}

	public void setEnvironnement(String environnement) {
		this.environnement = environnement;
	}

}
