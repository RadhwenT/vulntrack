package com.vulntrack.actif.dto;

import java.util.List;

import com.vulntrack.actif.model.Actif;

/**
 * Réponse agrégée (comme CommandeResponse dans le TP) : combine des données des DEUX services.
 * - actif : vient de MySQL (ActifService)
 * - vulnerabilites + statistiques : viennent de MongoDB (VulnerabiliteService, via OpenFeign)
 */
public class ActifRapportResponse {

	private Actif actif;
	private int nombreTotal;
	private int nombreNonCorrigees;
	private int nombreEnRetard;
	private double scoreRisqueMax;  // CVSS le plus élevé parmi les failles non corrigées
	private String niveauRisque;    // AUCUN, FAIBLE, MOYEN, ELEVE ou CRITIQUE
	private List<VulnerabiliteDto> vulnerabilites;

	public ActifRapportResponse(Actif actif, int nombreTotal, int nombreNonCorrigees, int nombreEnRetard,
			double scoreRisqueMax, String niveauRisque, List<VulnerabiliteDto> vulnerabilites) {
		super();
		this.actif = actif;
		this.nombreTotal = nombreTotal;
		this.nombreNonCorrigees = nombreNonCorrigees;
		this.nombreEnRetard = nombreEnRetard;
		this.scoreRisqueMax = scoreRisqueMax;
		this.niveauRisque = niveauRisque;
		this.vulnerabilites = vulnerabilites;
	}

	public Actif getActif() {
		return actif;
	}

	public int getNombreTotal() {
		return nombreTotal;
	}

	public int getNombreNonCorrigees() {
		return nombreNonCorrigees;
	}

	public int getNombreEnRetard() {
		return nombreEnRetard;
	}

	public double getScoreRisqueMax() {
		return scoreRisqueMax;
	}

	public String getNiveauRisque() {
		return niveauRisque;
	}

	public List<VulnerabiliteDto> getVulnerabilites() {
		return vulnerabilites;
	}

}
