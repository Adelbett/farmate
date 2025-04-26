package com.example.farmmate.Repositories.RepoGSpescialistes;

import com.example.farmmate.Entities.GRdv.SpecialistPointsHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ISpecPointHisRepo  extends JpaRepository<SpecialistPointsHistory,Long> {
    List<SpecialistPointsHistory> findByIdSpecOrderByDateAttributionAsc(Long idSpec);
    // Count points gained in last 30 minutes for a specialist
    @Query("SELECT COUNT(sph) FROM SpecialistPointsHistory sph WHERE sph.idSpec = :idSpec AND sph.dateAttribution >= :cutoffTime")
    int countRecentPointsGained(@Param("idSpec") Long idSpec, @Param("cutoffTime") LocalDateTime cutoffTime);

    // Get sum of points gained in last 30 minutes
    @Query("SELECT SUM(sph.totalPoints - COALESCE((SELECT MAX(prev.totalPoints) FROM SpecialistPointsHistory prev WHERE prev.idSpec = sph.idSpec AND prev.dateAttribution < sph.dateAttribution), 0)) " +
            "FROM SpecialistPointsHistory sph WHERE sph.idSpec = :idSpec AND sph.dateAttribution >= :cutoffTime")
    Long sumPointsGainedSince(@Param("idSpec") Long idSpec, @Param("cutoffTime") LocalDateTime cutoffTime);


    // Trouver tous les enregistrements d'historique pour un spécialiste après une date donnée
    List<SpecialistPointsHistory> findAllByIdSpecAndDateAttributionAfterOrderByDateAttributionAsc(
            Long idSpec, LocalDateTime dateAttribution);

    List<SpecialistPointsHistory> findByIdSpecAndDateAttributionBetween(Long idSpec, LocalDateTime start, LocalDateTime end);
    @Query("SELECT s FROM SpecialistPointsHistory s WHERE s.idSpec = :idSpec AND s.dateAttribution BETWEEN :start AND :end")
    List<SpecialistPointsHistory> findRecentBySpecId(
            @Param("idSpec") Long idSpec,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

}
