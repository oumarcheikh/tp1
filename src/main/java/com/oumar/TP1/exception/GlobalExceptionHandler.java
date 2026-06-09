package com.oumar.TP1.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import jakarta.validation.ConstraintViolationException;

/**
 * Gestion centralisée des erreurs de toute l'API REST.
 *
 * <p>Deux types d'erreurs de validation Jakarta Bean Validation sont distingués :</p>
 * <ul>
 *   <li>{@link MethodArgumentNotValidException} : levée par {@code @Valid} sur un
 *       {@code @RequestBody} ou {@code @ModelAttribute}. Contient le détail par champ.</li>
 *   <li>{@link ConstraintViolationException} : levée par {@code @Validated} sur un
 *       paramètre scalaire ({@code @PathVariable}, {@code @RequestParam}). Les
 *       violations sont extraites du {@code ConstraintViolation} set.</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = Logger.getLogger(GlobalExceptionHandler.class.getName());

    /** Ressource inexistante → 404 Not Found. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
        log.warning("Ressource introuvable : " + ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, null);
    }

    /**
     * Échec de validation sur un objet ({@code @Valid @RequestBody} ou
     * {@code @Valid @ModelAttribute}) → 400 Bad Request.
     * Le détail par champ est renvoyé dans {@code fieldErrors}.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        log.warning("Validation échouée (objet) : " + fieldErrors);
        return build(HttpStatus.BAD_REQUEST, "Un ou plusieurs champs sont invalides", request, fieldErrors);
    }

    /**
     * Échec de validation sur un paramètre scalaire ({@code @Positive @PathVariable},
     * {@code @NotBlank @RequestParam}…) → 400 Bad Request.
     * Nécessite {@code @Validated} sur la classe controller.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException ex, WebRequest request) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getConstraintViolations().forEach(cv -> {
            // Le chemin complet est du type "delete.id" ; on ne garde que la dernière partie.
            String param = cv.getPropertyPath().toString();
            String paramName = param.contains(".") ? param.substring(param.lastIndexOf('.') + 1) : param;
            fieldErrors.put(paramName, cv.getMessage());
        });
        log.warning("Validation échouée (paramètre) : " + fieldErrors);
        return build(HttpStatus.BAD_REQUEST, "Un ou plusieurs paramètres sont invalides", request, fieldErrors);
    }

    /** Filet de sécurité : toute autre exception → 500 Internal Server Error. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex, WebRequest request) {
        log.severe("Erreur inattendue : " + ex.getMessage());
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue", request, null);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message, WebRequest request,
                                           Map<String, String> fieldErrors) {
        ApiError body = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getDescription(false).replace("uri=", ""),
                fieldErrors
        );
        return ResponseEntity.status(status).body(body);
    }
}
