package com.vulntrack.actif.exceptions;

/**
 * Exception personnalisée n°4 : VulnerabiliteService ne répond pas (arrêté, ou absent d'Eureka).
 * Au lieu d'une erreur 500 illisible, on renvoie un 503 Service Unavailable clair.
 * Démo : arrêter VulnerabiliteService puis appeler /api/actifs/1/rapport.
 */
public class ServiceIndisponibleException extends RuntimeException {

	public ServiceIndisponibleException(String service) {
		super("Le service " + service + " est momentanément indisponible. Réessayez plus tard.");
	}

}
