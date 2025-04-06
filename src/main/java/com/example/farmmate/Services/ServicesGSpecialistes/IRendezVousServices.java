package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Entities.GRdv.RendezVous;
import com.example.farmmate.Entities.GRdv.RendezVousDTO;

import java.util.List;

public interface IRendezVousServices {
    RendezVous associateRendezVousToDispo(RendezVous rendezVous,  Long idDisponibilite,Long idUser,Long criseId);
     RendezVousDTO updateRendezVous(Long idRdv, RendezVousDTO newRdvDTO);
    RendezVous findRendezVous(Long numRendezVous);
    void deleteRendezVous(Long numRendezVous);
    List<RendezVous> findAll();

    List<RendezVousDTO> getRDVSpec(Long idSpec);
    List<RendezVousDTO> getALLRDVSpec(Long idSpec);

    RendezVousDTO updateRDVStatusToValid (Long idRDV);

    RendezVousDTO updateRDVStatusToANNULE (Long idRDV);
    List<RendezVousDTO> getALLRDVAG(Long idUser);

    List<RendezVousDTO> getVALIDRDVAG(Long idUser);

    RendezVousDTO getRDVASSCrisis(Long idCrisis);
}
