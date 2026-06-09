package com.oumar.TP1.exception;

/**
 * Levée quand une ressource demandée n'existe pas.
 *
 * <p>Bonne pratique : utiliser une exception métier dédiée plutôt que de
 * renvoyer {@code null}. Le {@link com.oumar.TP1.exception.GlobalExceptionHandler}
 * la traduit ensuite en réponse HTTP 404 cohérente.</p>
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    /** Fabrique un message standardisé du type « Product introuvable avec l'id 5 ». */
    public static ResourceNotFoundException of(String resource, Object id) {
        return new ResourceNotFoundException(resource + " introuvable avec l'id " + id);
    }
}
