package tn.esprit.autoloc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.dto.NombreVehiculesParAgenceResponse;
import tn.esprit.autoloc.dto.VehiculeRequest;
import tn.esprit.autoloc.dto.VehiculeResponse;
import tn.esprit.autoloc.service.IVehiculeGestionService;
import tn.esprit.autoloc.service.IVehiculeService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Deux interfaces de service injectées (ISP) : CRUD/recherche d'un côté, gestion de l'autre. */
@Tag(name = "Véhicules", description = "Gestion de la flotte de véhicules")
@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final IVehiculeGestionService gestionService;

    @Operation(summary = "Lister tous les véhicules")
    @GetMapping
    public List<VehiculeResponse> getAll() {
        return vehiculeService.getAll();
    }

    @Operation(summary = "Consulter un véhicule par son id (avec ses équipements)")
    @GetMapping("/{id}")
    public VehiculeResponse getById(@PathVariable("id") Long id) {
        return vehiculeService.getById(id);
    }

    @Operation(summary = "Créer un véhicule", description = "Statut DISPONIBLE par défaut ; 409 si l'immatriculation existe déjà.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeResponse add(@Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.add(request);
    }

    @Operation(summary = "Modifier un véhicule")
    @PutMapping("/{id}")
    public VehiculeResponse update(@PathVariable("id") Long id, @Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.update(id, request);
    }

    @Operation(summary = "Supprimer un véhicule", description = "Refusé (400) s'il a des réservations ou des maintenances.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        vehiculeService.delete(id);
    }

    @Operation(summary = "Consulter un véhicule par immatriculation")
    @GetMapping("/immatriculation/{immatriculation}")
    public VehiculeResponse getByImmatriculation(@PathVariable("immatriculation") String immatriculation) {
        return vehiculeService.getByImmatriculation(immatriculation);
    }

    @Operation(summary = "Rechercher par statut et/ou catégorie (filtres optionnels)")
    @GetMapping("/recherche")
    public List<VehiculeResponse> rechercher(
            @RequestParam(value = "statut", required = false) StatutVehicule statut,
            @RequestParam(value = "categorie", required = false) CategorieVehicule categorie) {
        return vehiculeService.rechercher(statut, categorie);
    }

    @Operation(summary = "JPQL 1 - Lister les véhicules d'une agence")
    @GetMapping("/agence/{idAgence}")
    public List<VehiculeResponse> findByAgence(@PathVariable("idAgence") Long idAgence) {
        return vehiculeService.findByAgence(idAgence);
    }

    @Operation(summary = "Lister les véhicules dont le tarif journalier est entre min et max")
    @GetMapping("/tarif")
    public List<VehiculeResponse> findByTarif(@RequestParam("min") BigDecimal min,
                                              @RequestParam("max") BigDecimal max) {
        return vehiculeService.findByTarif(min, max);
    }

    @Operation(summary = "Lister les véhicules disponibles sur une période (format yyyy-MM-dd)")
    @GetMapping("/disponibles")
    public List<VehiculeResponse> findDisponibles(
            @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return vehiculeService.findDisponibles(dateDebut, dateFin);
    }

    @Operation(summary = "Affecter un véhicule à une agence")
    @PatchMapping("/{idVehicule}/agence/{idAgence}")
    public VehiculeResponse affecterVehicule(@PathVariable("idVehicule") Long idVehicule,
                                             @PathVariable("idAgence") Long idAgence) {
        return gestionService.affecterVehicule(idVehicule, idAgence);
    }

    @Operation(summary = "Affecter (installer) un équipement sur un véhicule", description = "409 s'il est déjà installé.")
    @PostMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeResponse affecterEquipement(@PathVariable("idVehicule") Long idVehicule,
                                               @PathVariable("idEquipement") Long idEquipement) {
        return gestionService.affecterEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Désaffecter (retirer) un équipement d'un véhicule", description = "400 si le véhicule ne l'a pas.")
    @DeleteMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeResponse desaffecterEquipement(@PathVariable("idVehicule") Long idVehicule,
                                                  @PathVariable("idEquipement") Long idEquipement) {
        return gestionService.desaffecterEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Changer le statut d'un véhicule (DISPONIBLE, LOUE, MAINTENANCE)")
    @PatchMapping("/{idVehicule}/statut")
    public VehiculeResponse changerStatut(@PathVariable("idVehicule") Long idVehicule,
                                          @RequestParam("statut") StatutVehicule statut) {
        return gestionService.changerStatut(idVehicule, statut);
    }

    // ===== Atelier Keywords =====
    @Operation(summary = "1 - Véhicules d'une marque précise")
    @GetMapping("/marque/{marque}")
    public List<VehiculeResponse> findByMarque(@PathVariable("marque") String marque) {
        return vehiculeService.findByMarque(marque);
    }

    @Operation(summary = "5 - Véhicules dont la marque contient une chaîne")
    @GetMapping("/marque-contient")
    public List<VehiculeResponse> marqueContient(@RequestParam("valeur") String valeur) {
        return vehiculeService.marqueContient(valeur);
    }

    @Operation(summary = "6 - Véhicules dont le modèle commence par une chaîne")
    @GetMapping("/modele-commence")
    public List<VehiculeResponse> modeleCommencePar(@RequestParam("valeur") String valeur) {
        return vehiculeService.modeleCommencePar(valeur);
    }

    @Operation(summary = "8 - Véhicules dont le tarif est supérieur à un montant (ex. 100)")
    @GetMapping("/tarif-superieur")
    public List<VehiculeResponse> tarifSuperieurA(@RequestParam("montant") BigDecimal montant) {
        return vehiculeService.tarifSuperieurA(montant);
    }

    @Operation(summary = "9 - Véhicules dont le tarif est inférieur à un montant (ex. 50)")
    @GetMapping("/tarif-inferieur")
    public List<VehiculeResponse> tarifInferieurA(@RequestParam("montant") BigDecimal montant) {
        return vehiculeService.tarifInferieurA(montant);
    }

    @Operation(summary = "10 - Véhicules dont le tarif est supérieur ou égal à un montant (ex. 80)")
    @GetMapping("/tarif-superieur-egal")
    public List<VehiculeResponse> tarifSuperieurOuEgalA(@RequestParam("montant") BigDecimal montant) {
        return vehiculeService.tarifSuperieurOuEgalA(montant);
    }

    @Operation(summary = "11 - Véhicules DISPONIBLES d'une marque donnée")
    @GetMapping("/marque/{marque}/disponibles")
    public List<VehiculeResponse> disponiblesParMarque(@PathVariable("marque") String marque) {
        return vehiculeService.disponiblesParMarque(marque);
    }

    @Operation(summary = "12 - Véhicules de la catégorie 1 OU de la catégorie 2 (ex. SUV, BERLINE)")
    @GetMapping("/categories")
    public List<VehiculeResponse> deuxCategories(@RequestParam("categorie1") CategorieVehicule categorie1,
                                                 @RequestParam("categorie2") CategorieVehicule categorie2) {
        return vehiculeService.deuxCategories(categorie1, categorie2);
    }

    @Operation(summary = "13 - Véhicules d'une marque ET dont le tarif est inférieur à un montant (ex. 100)")
    @GetMapping("/marque-tarif-inferieur")
    public List<VehiculeResponse> marqueEtTarifInferieurA(@RequestParam("marque") String marque,
                                                          @RequestParam("montant") BigDecimal montant) {
        return vehiculeService.marqueEtTarifInferieurA(marque, montant);
    }

    @Operation(summary = "17 - Véhicules disponibles triés par tarif croissant")
    @GetMapping("/disponibles/tri-tarif-croissant")
    public List<VehiculeResponse> disponiblesTriesParTarifCroissant() {
        return vehiculeService.disponiblesTriesParTarifCroissant();
    }

    @Operation(summary = "18 - Tous les véhicules triés par tarif décroissant")
    @GetMapping("/tri-tarif-decroissant")
    public List<VehiculeResponse> triesParTarifDecroissant() {
        return vehiculeService.triesParTarifDecroissant();
    }

    // ===== Atelier JPQL =====
    @Operation(summary = "JPQL 3 - Nombre de véhicules de chaque agence")
    @GetMapping("/stats/par-agence")
    public List<NombreVehiculesParAgenceResponse> nombreVehiculesParAgence() {
        return vehiculeService.nombreVehiculesParAgence();
    }
}