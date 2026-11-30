package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    boolean existsByImmatriculation(String immatriculation);

    List<Vehicule> findByStatut(StatutVehicule statut);

    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    List<Vehicule> findByStatutAndCategorie(StatutVehicule statut, CategorieVehicule categorie);

    // "_" = traversée de la relation : vehicule.agence.idAgence
    List<Vehicule> findByAgence_IdAgence(Long idAgence);

    List<Vehicule> findByTarifJournalierBetween(BigDecimal min, BigDecimal max);

    // Charge le véhicule ET ses équipements en une seule requête (évite LazyInitializationException)
    @EntityGraph(attributePaths = "equipements")
    Optional<Vehicule> findWithEquipementsByIdVehicule(Long idVehicule);

    // Véhicules DISPONIBLES sans réservation active qui chevauche la période demandée
    @Query("""
            select v from Vehicule v
            where v.statut = tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE
              and not exists (
                  select r.idReservation from Reservation r
                  where r.vehicule = v
                    and r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE
                    and r.dateDebut <= :dateFin
                    and r.dateFin >= :dateDebut)
            """)
    List<Vehicule> findDisponiblesEntre(@Param("dateDebut") LocalDate dateDebut,
                                        @Param("dateFin") LocalDate dateFin);

    // ===== Atelier Keywords =====
    // 1 : marque précise
    List<Vehicule> findByMarqueIgnoreCase(String marque);

    // 5 : marque contient une chaîne
    List<Vehicule> findByMarqueContainingIgnoreCase(String valeur);

    // 6 : modèle commence par une chaîne
    List<Vehicule> findByModeleStartingWithIgnoreCase(String valeur);

    // 8 : tarif > montant
    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal montant);

    // 9 : tarif < montant
    List<Vehicule> findByTarifJournalierLessThan(BigDecimal montant);

    // 10 : tarif >= montant
    List<Vehicule> findByTarifJournalierGreaterThanEqual(BigDecimal montant);

    // 11 : marque ET statut
    List<Vehicule> findByMarqueIgnoreCaseAndStatut(String marque, StatutVehicule statut);

    // 12 : catégorie1 OU catégorie2
    List<Vehicule> findByCategorieOrCategorie(CategorieVehicule categorie1, CategorieVehicule categorie2);

    // 13 : marque ET tarif < montant
    List<Vehicule> findByMarqueIgnoreCaseAndTarifJournalierLessThan(String marque, BigDecimal montant);

    // 17 : véhicules d'un statut, tarif croissant
    List<Vehicule> findByStatutOrderByTarifJournalierAsc(StatutVehicule statut);

    // 18 : tous les véhicules, tarif décroissant
    List<Vehicule> findAllByOrderByTarifJournalierDesc();

    // ===== Atelier JPQL =====
    // 1 : véhicules d'une agence donnée (navigation v.agence.idAgence)
    @Query("SELECT v FROM Vehicule v WHERE v.agence.idAgence = :idAgence")
    List<Vehicule> getVehiculesByAgence(@Param("idAgence") Long idAgence);

    // 3 : nombre de véhicules de chaque agence (LEFT JOIN : une agence sans véhicule compte 0)
    @Query("SELECT a.idAgence, a.nom, COUNT(v) FROM Agence a LEFT JOIN a.vehicules v " +
            "GROUP BY a.idAgence, a.nom")
    List<Object[]> countVehiculesByAgence();
}