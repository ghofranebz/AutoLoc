package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClient_IdClient(Long idClient);

    List<Reservation> findByVehicule_IdVehicule(Long idVehicule);

    List<Reservation> findByStatut(StatutReservation statut);

    List<Reservation> findByStatutOrderByDateDebutAsc(StatutReservation statut);

    List<Reservation> findByDateDebutBetween(LocalDate debut, LocalDate fin);

    // true si le véhicule a déjà une réservation non annulée qui chevauche la période
    @Query("""
            select count(r) > 0 from Reservation r
            where r.vehicule.idVehicule = :idVehicule
              and r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE
              and r.dateDebut <= :dateFin
              and r.dateFin >= :dateDebut
            """)
    boolean existsChevauchement(@Param("idVehicule") Long idVehicule,
                                @Param("dateDebut") LocalDate dateDebut,
                                @Param("dateFin") LocalDate dateFin);

    // ===== Atelier Keywords =====
    // 14 : date de début après une date
    List<Reservation> findByDateDebutAfter(LocalDate date);

    // 15 : date de fin avant une date
    List<Reservation> findByDateFinBefore(LocalDate date);

    // ===== Spring Scheduler =====
    // réservations CONFIRMEE dont la date de fin est passée (-> TERMINEE chaque nuit)
    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);

    // réservations EN_ATTENTE dont la date de début est passée (-> ANNULEE toutes les heures)
    List<Reservation> findByStatutAndDateDebutBefore(StatutReservation statut, LocalDate date);

    // ===== Atelier JPQL =====
    // 2 : réservations d'un client (navigation r.client.idClient)
    @Query("SELECT r FROM Reservation r WHERE r.client.idClient = :idClient")
    List<Reservation> getReservationsByClient(@Param("idClient") Long idClient);

    // 4 : nombre de réservations de chaque client (LEFT JOIN : un client sans réservation compte 0)
    @Query("SELECT c.idClient, CONCAT(c.prenom, ' ', c.nom), COUNT(r) FROM Client c " +
            "LEFT JOIN c.reservations r GROUP BY c.idClient, c.prenom, c.nom")
    List<Object[]> countReservationsByClient();
}