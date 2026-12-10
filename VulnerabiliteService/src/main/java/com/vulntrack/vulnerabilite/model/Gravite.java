package com.vulntrack.vulnerabilite.model;

/**
 * Gravité d'une vulnérabilité, déduite du score CVSS (échelle officielle CVSS v3 : 0 à 10).
 * Chaque gravité a un délai maximal de correction (politique de sécurité de l'entreprise).
 */
public enum Gravite {
	FAIBLE(180), MOYENNE(90), ELEVEE(30), CRITIQUE(7);

	private final int delaiJours;

	Gravite(int delaiJours) {
		this.delaiJours = delaiJours;
	}

	public int getDelaiJours() {
		return delaiJours;
	}

	/** Règle métier : score CVSS -> gravité (seuils officiels CVSS v3). */
	public static Gravite depuisScore(double score) {
		if (score >= 9.0) return CRITIQUE;
		if (score >= 7.0) return ELEVEE;
		if (score >= 4.0) return MOYENNE;
		return FAIBLE;
	}
}
