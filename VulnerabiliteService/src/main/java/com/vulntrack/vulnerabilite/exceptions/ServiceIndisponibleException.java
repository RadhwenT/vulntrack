package com.vulntrack.vulnerabilite.exceptions;

/**
 * Exception personnalisée n°5 : ActifService ne répond pas (arrêté ou absent d'Eureka) -> HTTP 503.
 * Démo : arrêter ActifService puis essayer de créer une vulnérabilité.
 */
public class ServiceIndisponibleException extends RuntimeException {

	public ServiceIndisponibleException(String service) {
		super("Le service " + service + " est momentanément indisponible. Réessayez plus tard.");
	}

}
