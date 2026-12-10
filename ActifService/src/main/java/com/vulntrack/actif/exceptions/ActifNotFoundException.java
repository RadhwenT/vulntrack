package com.vulntrack.actif.exceptions;

/**
 * Exception personnalisée n°1 : l'actif demandé n'existe pas.
 * Elle hérite de RuntimeException (exception non vérifiée) : pas besoin de "throws" partout.
 * C'est GlobalHandlerException qui la transforme en réponse HTTP 404.
 */
public class ActifNotFoundException extends RuntimeException {

	public ActifNotFoundException(Long id) {
		super("Aucun actif trouvé avec l'id " + id);
	}

}
