package tn.esprit.autoloc.dto;

/** Atelier JPQL : une ligne du résultat de countVehiculesByAgence(). */
public record NombreVehiculesParAgenceResponse(Long idAgence, String agence, Long nombreVehicules) {
}