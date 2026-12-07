package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.EmployeResponse;
import tn.esprit.autoloc.dto.VehiculeResponse;
import tn.esprit.autoloc.exception.BusinessRuleException;
import tn.esprit.autoloc.exception.ConflictException;
import tn.esprit.autoloc.mapper.EmployeMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EmployeRepository;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.IAffectationService;
import tn.esprit.autoloc.service.support.EntityLoader;

/**
 * Chapitre 9 : chaque opération (1) récupère les entités en base, (2) vérifie la règle métier,
 * (3) modifie le lien depuis le côté PROPRIÉTAIRE de la relation, (4) sauvegarde,
 * le tout dans une transaction (@Transactional).
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AffectationServiceImpl implements IAffectationService {

    private static final String AGENCE = "Agence";

    private final EmployeRepository employeRepository;
    private final VehiculeRepository vehiculeRepository;
    private final AgenceRepository agenceRepository;
    private final EquipementRepository equipementRepository;
    private final EmployeMapper employeMapper;
    private final VehiculeMapper vehiculeMapper;
    private final EntityLoader loader;

    /** Employe est le côté propriétaire (clé étrangère id_agence) : on fait employe.setAgence(agence). */
    @Override
    public EmployeResponse affecterEmploye(Long idEmploye, Long idAgence) {
        Employe employe = loader.charger(employeRepository, idEmploye, "Employe");
        Agence agence = loader.charger(agenceRepository, idAgence, AGENCE);
        if (employe.getAgence() != null) {
            throw new BusinessRuleException("L'employé " + idEmploye + " est déjà affecté à l'agence "
                    + employe.getAgence().getIdAgence() + " : désaffectez-le d'abord");
        }
        employe.setAgence(agence);
        return employeMapper.toResponse(employeRepository.save(employe));
    }

    /** On met la référence à null côté propriétaire : le lien est supprimé, pas l'employé ni l'agence. */
    @Override
    public EmployeResponse desaffecterEmploye(Long idEmploye) {
        Employe employe = loader.charger(employeRepository, idEmploye, "Employe");
        if (employe.getAgence() == null) {
            throw new BusinessRuleException("L'employé " + idEmploye + " n'est affecté à aucune agence");
        }
        employe.setAgence(null);
        return employeMapper.toResponse(employeRepository.save(employe));
    }

    /** Vehicule est le côté propriétaire (clé étrangère id_agence) : on fait vehicule.setAgence(agence). */
    @Override
    public VehiculeResponse affecterVehicule(Long idVehicule, Long idAgence) {
        Vehicule vehicule = chargerVehicule(idVehicule);
        Agence agence = loader.charger(agenceRepository, idAgence, AGENCE);
        vehicule.setAgence(agence);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    /**
     * Vehicule est le côté propriétaire (@JoinTable vehicule_equipement, Equipement a mappedBy) :
     * on ajoute l'équipement à vehicule.getEquipements() -> une ligne est insérée dans la table de jointure.
     */
    @Override
    public VehiculeResponse affecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = chargerVehicule(idVehicule);
        Equipement equipement = loader.charger(equipementRepository, idEquipement, "Equipement");
        if (vehicule.getEquipements().contains(equipement)) {
            throw new ConflictException("L'équipement " + idEquipement + " est déjà installé sur le véhicule " + idVehicule);
        }
        vehicule.getEquipements().add(equipement);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    /** On retire l'équipement de la collection : la ligne de la table de jointure est supprimée. */
    @Override
    public VehiculeResponse desaffecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = chargerVehicule(idVehicule);
        Equipement equipement = loader.charger(equipementRepository, idEquipement, "Equipement");
        if (!vehicule.getEquipements().remove(equipement)) {
            throw new BusinessRuleException("Le véhicule " + idVehicule + " ne possède pas l'équipement " + idEquipement);
        }
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    private Vehicule chargerVehicule(Long id) {
        return loader.charger(vehiculeRepository, id, "Vehicule");
    }
}