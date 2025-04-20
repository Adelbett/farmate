package com.example.farmmate.Repositories.RepoGSpescialistes;

import com.example.farmmate.Entities.GRdv.SpecialistUnavailabilityPeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SpecialistUnavailabilityRepository extends JpaRepository<SpecialistUnavailabilityPeriod, Long> {
    // Find active unavailability periods for a specialist that cover the current time
    // Trouver les périodes d'indisponibilité actives pour un spécialiste à un moment donné
    @Query("SELECT sup FROM SpecialistUnavailabilityPeriod sup WHERE sup.idSpec = :idSpec AND sup.active = true " +
            "AND sup.startTime <= :currentTime AND sup.endTime > :currentTime")
    List<SpecialistUnavailabilityPeriod> findActivePeriodsForSpecialist(
            @Param("idSpec") Long idSpec,
            @Param("currentTime") LocalDateTime currentTime);

    // Trouver les périodes d'indisponibilité qui vont se terminer prochainement
    @Query("SELECT sup FROM SpecialistUnavailabilityPeriod sup WHERE sup.active = true " +
            "AND sup.endTime BETWEEN :now AND :futureTime")
    List<SpecialistUnavailabilityPeriod> findEndingSoonPeriods(
            @Param("now") LocalDateTime now,
            @Param("futureTime") LocalDateTime futureTime);
}