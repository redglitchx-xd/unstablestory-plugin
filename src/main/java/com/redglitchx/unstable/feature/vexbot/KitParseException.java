package com.redglitchx.unstable.feature.vexbot;

/** Thrown when a kit JSON file is malformed or violates the kit data model. */
public class KitParseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public KitParseException(String message) {
        super(message);
    }

    public KitParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
