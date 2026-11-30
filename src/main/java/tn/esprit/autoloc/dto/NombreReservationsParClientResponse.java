package tn.esprit.autoloc.dto;

/** Atelier JPQL : une ligne du résultat de countReservationsByClient(). */
public record NombreReservationsParClientResponse(Long idClient, String client, Long nombreReservations) {
}