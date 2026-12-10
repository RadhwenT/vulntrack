package com.vulntrack.vulnerabilite.exceptions;

/** Exception personnalisée n°1 : vulnérabilité introuvable -> HTTP 404. */
public class VulnerabiliteNotFoundException extends RuntimeException {

	public VulnerabiliteNotFoundException(String id) {
		super("Aucune vulnérabilité trouvée avec l'id " + id);
	}

}
