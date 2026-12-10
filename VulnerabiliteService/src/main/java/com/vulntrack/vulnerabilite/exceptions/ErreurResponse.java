package com.vulntrack.vulnerabilite.exceptions;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Corps JSON renvoyé au client en cas d'erreur (au lieu d'une simple chaîne comme en TP).
 * "record" (Java 16+) = classe immuable avec constructeur, getters, equals/toString générés.
 *
 * Exemple :
 * { "timestamp": "...", "status": 404, "erreur": "Not Found",
 *   "message": "Aucune vulnérabilité trouvée avec l'id 123", "chemin": "/api/vulnerabilites/123", "details": null }
 */
public record ErreurResponse(
		LocalDateTime timestamp,
		int status,
		String erreur,
		String message,
		String chemin,
		Map<String, String> details // erreurs de validation champ par champ (sinon null)
) {
}
