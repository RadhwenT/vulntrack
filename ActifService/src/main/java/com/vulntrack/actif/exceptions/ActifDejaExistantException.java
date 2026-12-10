package com.vulntrack.actif.exceptions;

/**
 * Exception personnalisée n°2 : un actif porte déjà ce nom (le nom est unique).
 * Transformée en HTTP 409 Conflict par GlobalHandlerException.
 */
public class ActifDejaExistantException extends RuntimeException {

	public ActifDejaExistantException(String nom) {
		super("Un actif nommé '" + nom + "' existe déjà");
	}

}
