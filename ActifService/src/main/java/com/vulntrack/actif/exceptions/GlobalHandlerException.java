package com.vulntrack.actif.exceptions;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Gestion CENTRALISÉE des exceptions (même principe que le TP4 - Exception).
 *
 * @ControllerAdvice : cette classe "écoute" les exceptions levées par TOUS les controllers.
 * Quand un controller lance ActifNotFoundException, Spring cherche ici la méthode
 * @ExceptionHandler correspondante et renvoie sa réponse au client.
 * => Les controllers restent simples : ils lancent l'exception, sans gérer le code HTTP.
 *
 * ResponseEntityExceptionHandler (classe Spring) gère déjà les erreurs standards
 * (JSON mal formé, mauvais type de paramètre...).
 */
@ControllerAdvice
public class GlobalHandlerException extends ResponseEntityExceptionHandler {

	// Exception personnalisée n°1 -> 404 Not Found
	@ExceptionHandler(ActifNotFoundException.class)
	public ResponseEntity<ErreurResponse> handleNotFound(ActifNotFoundException ex, HttpServletRequest request) {
		return construire(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), null);
	}

	// Exception personnalisée n°2 -> 409 Conflict
	@ExceptionHandler(ActifDejaExistantException.class)
	public ResponseEntity<ErreurResponse> handleDejaExistant(ActifDejaExistantException ex,
			HttpServletRequest request) {
		return construire(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), null);
	}

	// Exception personnalisée n°3 (étape 4, OpenFeign) -> 409 Conflict
	@ExceptionHandler(ActifSuppressionImpossibleException.class)
	public ResponseEntity<ErreurResponse> handleSuppressionImpossible(ActifSuppressionImpossibleException ex,
			HttpServletRequest request) {
		return construire(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), null);
	}

	// Exception personnalisée n°4 (étape 4, OpenFeign) -> 503 Service Unavailable
	@ExceptionHandler(ServiceIndisponibleException.class)
	public ResponseEntity<ErreurResponse> handleIndisponible(ServiceIndisponibleException ex,
			HttpServletRequest request) {
		return construire(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request.getRequestURI(), null);
	}

	/**
	 * Erreurs de validation (@NotBlank, @Pattern... avec @Valid dans le controller) -> 400 Bad Request.
	 * On REDÉFINIT (@Override) la méthode de ResponseEntityExceptionHandler, car elle gère déjà
	 * cette exception : ajouter un @ExceptionHandler dessus provoquerait un conflit au démarrage.
	 */
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> details = new HashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(e -> details.put(e.getField(), e.getDefaultMessage()));
		String chemin = ((ServletWebRequest) request).getRequest().getRequestURI();
		return ResponseEntity.badRequest().body(new ErreurResponse(LocalDateTime.now(), 400, "Bad Request",
				"Données invalides", chemin, details));
	}

	// Méthode utilitaire : construit la réponse JSON d'erreur
	private ResponseEntity<ErreurResponse> construire(HttpStatus status, String message, String chemin,
			Map<String, String> details) {
		ErreurResponse body = new ErreurResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(),
				message, chemin, details);
		return ResponseEntity.status(status).body(body);
	}
}
