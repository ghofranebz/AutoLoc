package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.BusinessRuleException;
import tn.esprit.autoloc.exception.ConflictException;
import tn.esprit.autoloc.mapper.EmployeMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EmployeRepository;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.impl.AffectationServiceImpl;
import tn.esprit.autoloc.service.support.EntityLoader;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Affectation / désaffectation testées sans Spring ni base (mocks injectés par le constructeur). */
@ExtendWith(MockitoExtension.class)
class AffectationServiceImplTest {

    @Mock EmployeRepository employeRepository;
    @Mock VehiculeRepository vehiculeRepository;
    @Mock AgenceRepository agenceRepository;
    @Mock EquipementRepository equipementRepository;

    AffectationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AffectationServiceImpl(employeRepository, vehiculeRepository, agenceRepository,
                equipementRepository, mock(EmployeMapper.class), mock(VehiculeMapper.class), new EntityLoader());
    }

    private Agence agence(long id) {
        Agence a = new Agence();
        a.setIdAgence(id);
        return a;
    }

    @Test
    void affecterEmploye_lie_l_employe_a_l_agence() {
        Employe employe = new Employe();
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence(2L)));

        service.affecterEmploye(1L, 2L);

        assertThat(employe.getAgence().getIdAgence()).isEqualTo(2L);
    }

    @Test
    void affecterEmploye_refuse_un_employe_deja_affecte() {
        Employe employe = new Employe();
        employe.setAgence(agence(5L));
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence(2L)));

        assertThatThrownBy(() -> service.affecterEmploye(1L, 2L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("déjà affecté");
    }

    @Test
    void desaffecterEmploye_coupe_le_lien_sans_supprimer() {
        Employe employe = new Employe();
        employe.setAgence(agence(5L));
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));

        service.desaffecterEmploye(1L);

        assertThat(employe.getAgence()).isNull();
    }

    @Test
    void affecterEquipement_refuse_un_equipement_deja_installe() {
        Vehicule vehicule = new Vehicule();
        Equipement gps = new Equipement();
        vehicule.getEquipements().add(gps);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(3L)).thenReturn(Optional.of(gps));

        assertThatThrownBy(() -> service.affecterEquipement(1L, 3L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void desaffecterEquipement_retire_l_equipement_du_vehicule() {
        Vehicule vehicule = new Vehicule();
        Equipement gps = new Equipement();
        vehicule.getEquipements().add(gps);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(3L)).thenReturn(Optional.of(gps));

        service.desaffecterEquipement(1L, 3L);

        assertThat(vehicule.getEquipements()).isEmpty();
    }
}