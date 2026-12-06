package br.uel.backendjava.model;

/**
 * Exceção de domínio para violações de regra de negócio (ex.: avaliar sem jogatina).
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String message) {
        super(message);
    }
}
