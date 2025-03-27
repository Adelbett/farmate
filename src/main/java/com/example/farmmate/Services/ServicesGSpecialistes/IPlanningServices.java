package com.example.farmmate.Services.ServicesGSpecialistes;


import com.example.farmmate.Entities.GRdv.Planning;

import java.util.List;

public interface IPlanningServices {
    Planning addPlanning(Planning planning);
    Planning updatePlanning(Planning planning);
    Planning findPlanning(Long numPlanning);
    void deletePlanning(Long numPlanning);
    List<Planning> findAll();
}
