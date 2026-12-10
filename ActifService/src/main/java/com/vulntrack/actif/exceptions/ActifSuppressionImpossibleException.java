package com.vulntrack.actif.exceptions;

/**
 * Exception personnalisée n°3 : on refuse de supprimer un actif qui a encore des failles
 * non corrigées (information obtenue auprès de VulnerabiliteService via OpenFeign) -> HTTP 409.
 */
public class ActifSuppressionImpossibleException extends RuntimeException {

	public ActifSuppressionImpossibleException(Long id, long nombre) {
		super("Impossible de supprimer l'actif " + id + " : " + nombre
				+ " vulnérabilité(s) non corrigée(s). Corrigez-les d'abord.");
	}

}
