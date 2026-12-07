package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.dto.VehiculeResponse;

/** ISP : gestion du statut d'un véhicule existant. Les affectations sont dans {@link IAffectationService}. */
public interface IVehiculeGestionService {

    VehiculeResponse changerStatut(Long idVehicule, StatutVehicule statut);
}