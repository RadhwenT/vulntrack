package com.vulntrack.vulnerabilite.exceptions;

/**
 * Exception personnalisée n°4 : l'actif référencé par actifId n'existe pas dans ActifService
 * (réponse 404 reçue via OpenFeign). On refuse de créer une vulnérabilité "orpheline" -> HTTP 404.
 */
public class ActifIntrouvableException extends RuntimeException {

	public ActifIntrouvableException(Long actifId) {
		super("L'actif " + actifId + " n'existe pas dans ActifService : impossible d'y rattacher une vulnérabilité");
	}

}
