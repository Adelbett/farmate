package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Entities.GRdv.RendezVous;

import java.util.List;

public interface IRendezVousServices {
    RendezVous addRendezVous(RendezVous rendezVous);
    RendezVous updateRendezVous(RendezVous rendezVous);
    RendezVous findRendezVous(Long numRendezVous);
    void deleteRendezVous(Long numRendezVous);
    List<RendezVous> findAll();
}
