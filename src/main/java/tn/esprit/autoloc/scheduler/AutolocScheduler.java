package tn.esprit.autoloc.scheduler;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.dto.NombreVehiculesParAgenceResponse;
import tn.esprit.autoloc.exception.BusinessRuleException;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.service.IReservationWorkflowService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.service.support.Fuseau;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Spring Scheduler : tâches exécutées automatiquement, sans intervention de l'utilisateur.
 * Règles du cours : méthodes sans paramètre et de type void. Activé par @EnableScheduling.
 */
@Component
@RequiredArgsConstructor
public class AutolocScheduler {

    private static final Logger log = LoggerFactory.getLogger(AutolocScheduler.class);
    private static final String ZONE = "Africa/Tunis";

    private final ReservationRepository reservationRepository;
    private final IReservationWorkflowService workflowService;
    private final IMaintenanceService maintenanceService;
    private final IVehiculeService vehiculeService;

    /** CRON - tous les jours à minuit : réservations CONFIRMEE dont la date de fin est passée -> TERMINEE. */
    @Scheduled(cron = "0 0 0 * * *", zone = ZONE)
    public void terminerReservationsExpirees() {
        List<Reservation> expirees = reservationRepository
                .findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, LocalDate.now(Fuseau.TUNIS));
        expirees.forEach(r -> executer(() -> workflowService.terminer(r.getIdReservation()), r));
        log.info("[Scheduler] {} réservation(s) terminée(s) automatiquement", expirees.size());
    }

    /** FIXED RATE - toutes les heures (1re exécution 1 min après le démarrage) : EN_ATTENTE expirées -> ANNULEE. */
    @Scheduled(initialDelay = 1, fixedRate = 60, timeUnit = TimeUnit.MINUTES)
    public void annulerReservationsEnAttenteExpirees() {
        List<Reservation> enRetard = reservationRepository
                .findByStatutAndDateDebutBefore(StatutReservation.EN_ATTENTE, LocalDate.now(Fuseau.TUNIS));
        enRetard.forEach(r -> executer(() -> workflowService.annuler(r.getIdReservation()), r));
        log.info("[Scheduler] {} réservation(s) EN_ATTENTE annulée(s)", enRetard.size());
    }

    /** CRON - chaque lundi à 08h00 : rapport des maintenances en cours. */
    @Scheduled(cron = "0 0 8 * * MON", zone = ZONE)
    public void rapportMaintenancesEnCours() {
        log.info("[Scheduler] Maintenances en cours : {}", maintenanceService.enCours().size());
    }

    /** FIXED DELAY + INITIAL DELAY : 2 min après le démarrage, puis 30 min après la FIN de chaque exécution. */
    @Scheduled(initialDelay = 2, fixedDelay = 30, timeUnit = TimeUnit.MINUTES)
    public void statistiquesVehiculesParAgence() {
        for (NombreVehiculesParAgenceResponse ligne : vehiculeService.nombreVehiculesParAgence()) {
            log.info("[Scheduler] Agence {} : {} véhicule(s)", ligne.agence(), ligne.nombreVehicules());
        }
    }

    /** Une réservation en erreur ne doit pas bloquer le traitement des suivantes. */
    private void executer(Runnable action, Reservation reservation) {
        try {
            action.run();
        } catch (BusinessRuleException e) {
            log.warn("[Scheduler] Réservation {} ignorée : {}", reservation.getIdReservation(), e.getMessage());
        }
    }
}