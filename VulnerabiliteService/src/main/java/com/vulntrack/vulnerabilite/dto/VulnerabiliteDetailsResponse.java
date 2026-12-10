package com.vulntrack.vulnerabilite.dto;

import com.vulntrack.vulnerabilite.model.Vulnerabilite;

/**
 * Réponse enrichie (comme CommandeResponse du TP) : la vulnérabilité (MongoDB)
 * + les informations de l'actif concerné (MySQL, récupérées via OpenFeign).
 */
public class VulnerabiliteDetailsResponse {

	private Vulnerabilite vulnerabilite;
	private ActifDto actif;

	public VulnerabiliteDetailsResponse(Vulnerabilite vulnerabilite, ActifDto actif) {
		super();
		this.vulnerabilite = vulnerabilite;
		this.actif = actif;
	}

	public Vulnerabilite getVulnerabilite() {
		return vulnerabilite;
	}

	public ActifDto getActif() {
		return actif;
	}

}
