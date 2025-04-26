package com.example.farmmate.Repositories.RepoGSpescialistes;

import com.example.farmmate.Entities.GRdv.RendezVous;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;

public interface IRendezVousRepository extends JpaRepository<RendezVous,Long> {
    RendezVous findByCriseAgricole_IdCrise(Long idCrisis);

    boolean existsByUserIdAndDateRdvAndHeureRdvAndDisponibilite_IdDisponibilite(
            Long userId,
            LocalDate dateRdv,
            LocalTime heureRdv,
            Long idDisponibilite
    );
    boolean existsByDateRdvAndHeureRdvAndDisponibilite_IdDisponibilite(
            LocalDate dateRdv,
            LocalTime heureRdv,
            Long idDisponibilite
    );

}
