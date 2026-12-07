package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.EmployeResponse;
import tn.esprit.autoloc.dto.VehiculeResponse;

/**
 * Chapitre 9 (affectation / désaffectation) regroupé dans un service dédié (SRP + ISP) :
 * toutes les opérations qui créent ou coupent un lien entre deux entités existantes.
 */
public interface IAffectationService {

    /** @ManyToOne Employe -> Agence : rattache un employé SANS agence à une agence. */
    EmployeResponse affecterEmploye(Long idEmploye, Long idAgence);

    /** @ManyToOne Employe -> Agence : retire l'employé de son agence (l'employé n'est pas supprimé). */
    EmployeResponse desaffecterEmploye(Long idEmploye);

    /** @ManyToOne Vehicule -> Agence : rattache un véhicule à une agence. */
    VehiculeResponse affecterVehicule(Long idVehicule, Long idAgence);

    /** @ManyToMany Vehicule <-> Equipement : installe un équipement sur un véhicule. */
    VehiculeResponse affecterEquipement(Long idVehicule, Long idEquipement);

    /** @ManyToMany Vehicule <-> Equipement : retire un équipement d'un véhicule (l'équipement n'est pas supprimé). */
    VehiculeResponse desaffecterEquipement(Long idVehicule, Long idEquipement);
}