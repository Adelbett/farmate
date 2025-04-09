package com.example.farmmate.Repositories.RepoGSpescialistes;

import com.example.farmmate.Entities.GRdv.Rapport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRapportRepository extends JpaRepository<Rapport,Long> {
    Rapport findByCriseagricole_IdCriseAndCriseagricole_UserId(Long idCrisis, Long idUser);
    Rapport findByCriseagricoleIdCrise(Long idCrisis);


}
