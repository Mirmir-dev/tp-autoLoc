package tn.esprit.autoloc.web;

import java.time.Clock;
import java.time.LocalDateTime;

public record ErrorResponse(int statut, String message, LocalDateTime horodatage) {
    public ErrorResponse(int statut, String message) {
        this(statut, message, LocalDateTime.now(Clock.systemUTC()).withNano(0));
    }
}
