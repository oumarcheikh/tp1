package com.oumar.TP1.exception;

import java.time.LocalDateTime;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Corps de réponse standardisé renvoyé en cas d'erreur.
 *
 * <p>Bonne pratique : toutes les erreurs de l'API partagent le même format,
 * ce qui rend les réponses prévisibles pour les clients. Le champ
 * {@code fieldErrors} n'est rempli que pour les erreurs de validation.</p>
 *
 * @param timestamp   instant de l'erreur
 * @param status      code HTTP (ex. 404)
 * @param error       libellé du code HTTP (ex. "Not Found")
 * @param message     message lisible décrivant le problème
 * @param path        chemin de la requête à l'origine de l'erreur
 * @param fieldErrors détail des champs invalides (champ -> message), peut être {@code null}
 */
@Schema(description = "Format standard d'une réponse d'erreur")
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
