package com.vulntrack.vulnerabilite.exceptions;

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
 * Gestion centralisée des exceptions de VulnerabiliteService (même principe que dans ActifService).
 * Chaque exception personnalisée est associée à un code HTTP précis.
 */
@ControllerAdvice
public class GlobalHandlerException extends ResponseEntityExceptionHandler {

	@ExceptionHandler(VulnerabiliteNotFoundException.class)
	public ResponseEntity<ErreurResponse> handleNotFound(VulnerabiliteNotFoundException ex,
			HttpServletRequest request) {
		return construire(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
	}

	@ExceptionHandler(CveDejaOuverteException.class)
	public ResponseEntity<ErreurResponse> handleCveDejaOuverte(CveDejaOuverteException ex,
			HttpServletRequest request) {
		return construire(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI());
	}

	@ExceptionHandler(TransitionStatutInvalideException.class)
	public ResponseEntity<ErreurResponse> handleTransition(TransitionStatutInvalideException ex,
			HttpServletRequest request) {
		return construire(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
	}

	// Étape 4 (OpenFeign) : actif inexistant dans ActifService -> 404
	@ExceptionHandler(ActifIntrouvableException.class)
	public ResponseEntity<ErreurResponse> handleActifIntrouvable(ActifIntrouvableException ex,
			HttpServletRequest request) {
		return construire(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
	}

	// Étape 4 (OpenFeign) : ActifService ne répond pas -> 503
	@ExceptionHandler(ServiceIndisponibleException.class)
	public ResponseEntity<ErreurResponse> handleIndisponible(ServiceIndisponibleException ex,
			HttpServletRequest request) {
		return construire(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request.getRequestURI());
	}

	// Erreurs de validation (@NotBlank, @Pattern, @DecimalMin...) -> 400 avec le détail par champ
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

	private ResponseEntity<ErreurResponse> construire(HttpStatus status, String message, String chemin) {
		return ResponseEntity.status(status).body(new ErreurResponse(LocalDateTime.now(), status.value(),
				status.getReasonPhrase(), message, chemin, null));
	}
}
