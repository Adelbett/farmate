package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Entities.GRdv.RendezVous;

import java.util.List;

public interface IRendezVousServices {
    RendezVous associateRendezVousToDispo(RendezVous rendezVous,  Long idDisponibilite,Long idUser);
    RendezVous updateRendezVous(Long idRdv, RendezVous newRdv);
    RendezVous findRendezVous(Long numRendezVous);
    void deleteRendezVous(Long numRendezVous);
    List<RendezVous> findAll();
}
