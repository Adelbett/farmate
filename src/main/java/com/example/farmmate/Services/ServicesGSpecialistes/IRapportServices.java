package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.Rapport;

import java.util.List;

public interface IRapportServices {
    Rapport addRapport(Rapport rapport, Long idCrise);
    public Rapport updateRapport(Long idRapport, Rapport updatedRapport);

    Rapport findRapport(Long numRapport);
    void deleteRapport(Long numRapport);
    List<Rapport> findAll();

    Rapport getRapportByCrisis(Long idCrisis);
    Rapport getRapportByCrisisAndIdUser(Long idCrisis,Long userId);
}
