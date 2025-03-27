 package com.example.farmmate.Services.ServicesGSpecialistes;;

import com.example.farmmate.Entities.GRdv.Disponibilite;

import java.util.List;

public interface IDisponibiliteServices {
    Disponibilite addDisponibilite(Disponibilite disponibilite);
    Disponibilite updateDisponibilite(Disponibilite disponibilite);
    Disponibilite findDisponibilite(Long numDispo);
    void deleteDisponibilite(Long numDispo);
    List<Disponibilite> findAll();
}
