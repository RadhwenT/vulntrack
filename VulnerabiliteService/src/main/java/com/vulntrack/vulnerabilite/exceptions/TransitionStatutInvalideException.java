package com.vulntrack.vulnerabilite.exceptions;

import com.vulntrack.vulnerabilite.model.Statut;

/**
 * Exception personnalisée n°3 : changement de statut interdit
 * (ex. OUVERTE -> CORRIGEE sans passer par EN_COURS) -> HTTP 400 Bad Request.
 */
public class TransitionStatutInvalideException extends RuntimeException {

	public TransitionStatutInvalideException(Statut actuel, Statut demande) {
		super("Transition interdite : " + actuel + " -> " + demande
				+ " (cycle autorisé : OUVERTE -> EN_COURS -> CORRIGEE)");
	}

}
