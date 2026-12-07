package tn.esprit.autoloc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.EmployeResponse;
import tn.esprit.autoloc.dto.VehiculeResponse;
import tn.esprit.autoloc.service.IAffectationService;

/**
 * Point d'entrée unique des affectations / désaffectations.
 * Le contrôleur ne contient aucune logique : il délègue à IAffectationService (DIP).
 */
@Tag(name = "Affectations", description = "Affecter / désaffecter employés, véhicules et équipements")
@RestController
@RequestMapping("/api/affectations")
@RequiredArgsConstructor
public class AffectationController {

    private final IAffectationService affectationService;

    @Operation(summary = "Affecter un employé à une agence",
            description = "400 si l'employé est déjà affecté : une mutation passe d'abord par la désaffectation.")
    @PatchMapping("/employes/{idEmploye}/agences/{idAgence}")
    public EmployeResponse affecterEmploye(@PathVariable("idEmploye") Long idEmploye,
                                           @PathVariable("idAgence") Long idAgence) {
        return affectationService.affecterEmploye(idEmploye, idAgence);
    }

    @Operation(summary = "Désaffecter un employé de son agence",
            description = "Supprime le lien employé -> agence (l'employé et l'agence sont conservés). 400 s'il n'a pas d'agence.")
    @PatchMapping("/employes/{idEmploye}/desaffecter")
    public EmployeResponse desaffecterEmploye(@PathVariable("idEmploye") Long idEmploye) {
        return affectationService.desaffecterEmploye(idEmploye);
    }

    @Operation(summary = "Affecter un véhicule à une agence")
    @PatchMapping("/vehicules/{idVehicule}/agences/{idAgence}")
    public VehiculeResponse affecterVehicule(@PathVariable("idVehicule") Long idVehicule,
                                             @PathVariable("idAgence") Long idAgence) {
        return affectationService.affecterVehicule(idVehicule, idAgence);
    }

    @Operation(summary = "Affecter (installer) un équipement sur un véhicule", description = "409 s'il est déjà installé.")
    @PostMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    public VehiculeResponse affecterEquipement(@PathVariable("idVehicule") Long idVehicule,
                                               @PathVariable("idEquipement") Long idEquipement) {
        return affectationService.affecterEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Désaffecter (retirer) un équipement d'un véhicule", description = "400 si le véhicule ne l'a pas.")
    @DeleteMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    public VehiculeResponse desaffecterEquipement(@PathVariable("idVehicule") Long idVehicule,
                                                  @PathVariable("idEquipement") Long idEquipement) {
        return affectationService.desaffecterEquipement(idVehicule, idEquipement);
    }
}