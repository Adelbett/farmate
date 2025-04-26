package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.NiveauGravite;
import com.example.farmmate.Entities.GRdv.Rapport;

import java.util.List;
import java.util.Map;

public interface IRapportServices {
    Rapport addRapport(Rapport rapport, Long idCrise,Long idSpec);
    public Rapport updateRapport(Long idRapport, Rapport updatedRapport);

    Rapport findRapport(Long numRapport);
    void deleteRapport(Long numRapport);
    List<Rapport> findAll();

    Rapport getRapportByCrisis(Long idCrisis);
    Rapport getRapportByCrisisAndIdUser(Long idCrisis,Long userId);
    double calculerTauxGravite(NiveauGravite niveau);
    int estimerInterventions(NiveauGravite niveau);
    void initialiserRapport(Rapport rapport, CriseAgricole crise);
    String generateObservationsFromImage(Long idCrise);
    public Map<String, Integer> getDiseasesStatistics();

}
