package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeResponse;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.IVehiculeGestionService;
import tn.esprit.autoloc.service.support.EntityLoader;

/** Changement de statut d'un véhicule. Les affectations ont été déplacées dans AffectationServiceImpl. */
@Service
@Transactional
@RequiredArgsConstructor
public class VehiculeGestionServiceImpl implements IVehiculeGestionService {

    private final VehiculeRepository vehiculeRepository;
    private final VehiculeMapper mapper;
    private final EntityLoader loader;

    @Override
    public VehiculeResponse changerStatut(Long idVehicule, StatutVehicule statut) {
        Vehicule vehicule = loader.charger(vehiculeRepository, idVehicule, "Vehicule");
        vehicule.setStatut(statut);
        return mapper.toResponse(vehiculeRepository.save(vehicule));
    }
}