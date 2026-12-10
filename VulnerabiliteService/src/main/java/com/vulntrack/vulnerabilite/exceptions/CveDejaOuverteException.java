package com.vulntrack.vulnerabilite.exceptions;

/**
 * Exception personnalisée n°2 : la même CVE est déjà signalée (et non corrigée) sur cet actif.
 * Évite les doublons -> HTTP 409 Conflict.
 */
public class CveDejaOuverteException extends RuntimeException {

	public CveDejaOuverteException(String cveId, Long actifId) {
		super("La faille " + cveId + " est déjà signalée et non corrigée sur l'actif " + actifId);
	}

}
