package com.example.farmmate.Services.ServicesGSpecialistes;


import com.example.farmmate.Entities.GRdv.Planning;

import java.util.List;

public interface IPlanningServices {
    Planning addPlanningWithDisponibilities(Long specId, Planning planning);
    Planning updatePlanning(Long idPlanning,Planning planning);
    Planning findPlanning(Long numPlanning);
     void deletePlanningOrDisponibilite(Long idPlanning, Long idDisponibilite);
    List<Planning> findAll();
}
