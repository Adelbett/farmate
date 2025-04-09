package com.example.farmmate.Repositories.RepoGSpescialistes;

import com.example.farmmate.Entities.GRdv.RendezVous;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRendezVousRepository extends JpaRepository<RendezVous,Long> {
    RendezVous findByCriseAgricole_IdCrise(Long idCrisis);
}
