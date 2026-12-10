package com.vulntrack.vulnerabilite.model;

/**
 * Cycle de vie d'une vulnérabilité : OUVERTE -> EN_COURS -> CORRIGEE.
 * Toute autre transition (ex. CORRIGEE -> OUVERTE, OUVERTE -> CORRIGEE) est refusée.
 */
public enum Statut {
	OUVERTE, EN_COURS, CORRIGEE;

	/** Règle métier : une seule transition autorisée à partir de chaque statut. */
	public boolean peutPasserA(Statut nouveau) {
		return (this == OUVERTE && nouveau == EN_COURS)
				|| (this == EN_COURS && nouveau == CORRIGEE);
	}
}
