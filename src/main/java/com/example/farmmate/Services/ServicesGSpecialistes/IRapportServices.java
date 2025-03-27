package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.Planning;
import com.example.farmmate.Entities.GRdv.Rapport;

import java.util.List;

public interface IRapportServices {
    Rapport addRapport(Rapport rapport);
    Rapport updateRapport(Rapport rapport);
    Rapport findRapport(Long numRapport);
    void deleteRapport(Long numRapport);
    List<Rapport> findAll();
}
