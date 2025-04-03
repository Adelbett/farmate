 package com.example.farmmate.Services.ServicesGSpecialistes;;

import com.example.farmmate.Entities.GRdv.Disponibilite;

import java.util.List;

public interface IDisponibiliteServices {
    Disponibilite addDisponibilite(Disponibilite disponibilite, Long idConnected);

    Disponibilite updateDisponibilite(Long idDisponibilite,Disponibilite disponibilite);
    Disponibilite findDisponibilite(Long numDispo);
    void deleteDisponibilite(Long numDispo);
    List<Disponibilite> findAll();
    List<Disponibilite> ListDispoByUser(Long idUser);
}
