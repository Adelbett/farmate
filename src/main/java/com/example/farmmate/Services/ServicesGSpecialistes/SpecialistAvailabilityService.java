package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.SpecialistPointsHistory;
import com.example.farmmate.Entities.GRdv.SpecialistUnavailabilityPeriod;
import com.example.farmmate.Repositories.RepoGSpescialistes.ISpecPointHisRepo;
import com.example.farmmate.Repositories.RepoGSpescialistes.ISpecPointsRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.SpecialistUnavailabilityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SpecialistAvailabilityService {

    @Autowired
    private ISpecPointHisRepo pointsHistoryRepository;

    @Autowired
    private SpecialistUnavailabilityRepository unavailabilityRepository;

    // Constantes pour la configuration
    private static final int POINTS_THRESHOLD = 5;
    private static final int MONITORING_WINDOW_MINUTES = 30;
    private static final int UNAVAILABILITY_DURATION_MINUTES = 60;

    /**
     * Vérifie si un spécialiste a gagné plus de points que le seuil dans la fenêtre temporelle
     */
    public boolean hasExceededPointsThreshold(Long idSpec) {
        LocalDateTime thirtyMinutesAgo = LocalDateTime.now().minusMinutes(MONITORING_WINDOW_MINUTES);

        // Cette méthode est à implémenter dans votre SpecialistPointsHistoryRepository
        // Elle devrait retourner le nombre de points gagnés dans les dernières X minutes
        Long pointsGained = calculatePointsGainedSince(idSpec, thirtyMinutesAgo);

        return pointsGained != null && pointsGained > POINTS_THRESHOLD;
    }

    /**
     * Calcule les points gagnés depuis un moment précis
     * (Cette méthode dépend de votre structure de données exacte)
     */
    private Long calculatePointsGainedSince(Long idSpec, LocalDateTime since) {
        // Implémentation alternative si vous n'avez pas de méthode sumPointsGainedSince
        // Cette méthode utilise les données disponibles pour calculer les points gagnés

        List<SpecialistPointsHistory> recentHistory = pointsHistoryRepository.findAllByIdSpecAndDateAttributionAfterOrderByDateAttributionAsc(
                idSpec, since);

        if (recentHistory.isEmpty()) {
            return 0L;
        }

        // Compter les entrées dans l'historique comme des points gagnés
        return (long) recentHistory.size();
    }

    /**
     * Vérifie si un spécialiste est actuellement indisponible
     */
    public boolean isSpecialistUnavailable(Long idSpec) {
        LocalDateTime now = LocalDateTime.now();
        List<SpecialistUnavailabilityPeriod> activePeriods =
                unavailabilityRepository.findActivePeriodsForSpecialist(idSpec, now);

        return !activePeriods.isEmpty();
    }

    /**
     * Obtient la période d'indisponibilité active pour un spécialiste
     */
    public List<SpecialistUnavailabilityPeriod> findActivePeriodsForSpecialist(Long idSpec, LocalDateTime currentTime) {
        return unavailabilityRepository.findActivePeriodsForSpecialist(idSpec, currentTime);
    }

    /**
     * Renvoie l'heure de fin de la période d'indisponibilité si le spécialiste est bloqué
     */
    public LocalDateTime getUnavailabilityEndTime(Long idSpec) {
        LocalDateTime now = LocalDateTime.now();
        List<SpecialistUnavailabilityPeriod> activePeriods =
                unavailabilityRepository.findActivePeriodsForSpecialist(idSpec, now);

        if (!activePeriods.isEmpty()) {
            return activePeriods.get(0).getEndTime();
        }
        return null; // Pas de période d'indisponibilité active
    }

    /**
     * Vérifie et met à jour la disponibilité du spécialiste
     */
    public boolean checkAndUpdateSpecialistAvailability(Long idSpec) {
        // Vérifier si le spécialiste est déjà indisponible
        if (isSpecialistUnavailable(idSpec)) {
            return true; // Déjà indisponible, rien à faire
        }

        // Vérifier si le seuil de points est dépassé
        if (hasExceededPointsThreshold(idSpec)) {
            // Spécialiste a gagné plus de points que le seuil dans la fenêtre temporelle
            SpecialistUnavailabilityPeriod period = new SpecialistUnavailabilityPeriod();
            period.setIdSpec(idSpec);
            period.setStartTime(LocalDateTime.now());
            period.setEndTime(LocalDateTime.now().plusMinutes(UNAVAILABILITY_DURATION_MINUTES));
            period.setReason("Seuil de points dépassé: plus de " + POINTS_THRESHOLD +
                    " points en " + MONITORING_WINDOW_MINUTES + " minutes");
            period.setActive(true);
            unavailabilityRepository.save(period);
            return true;
        }

        return false; // Pas de changement de disponibilité
    }

    /**
     * Désactive les périodes d'indisponibilité expirées
     */
    public void deactivateExpiredPeriods() {
        LocalDateTime now = LocalDateTime.now();
        List<SpecialistUnavailabilityPeriod> periods = unavailabilityRepository.findAll();

        for (SpecialistUnavailabilityPeriod period : periods) {
            if (period.isActive() && period.getEndTime().isBefore(now)) {
                period.setActive(false);
                unavailabilityRepository.save(period);
            }
        }
    }
}