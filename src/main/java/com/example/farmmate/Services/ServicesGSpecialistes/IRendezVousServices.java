package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.RendezVous;

import java.util.List;

public interface IRendezVousServices {
    RendezVous associateRendezVousToDispo(RendezVous rendezVous,  Long idDisponibilite,Long idUser,Long criseId);
    RendezVous updateRendezVous(Long idRdv, RendezVous newRdvDTO);
    RendezVous findRendezVous(Long numRendezVous);
    void deleteRendezVous(Long numRendezVous);
    List<RendezVous> findAll();

    List<RendezVous> getRDVSpec(Long idSpec);
    List<RendezVous> getALLRDVSpec(Long idSpec);

    RendezVous updateRDVStatusToValid (Long idRDV);

    RendezVous updateRDVStatusToANNULE (Long idRDV);
    List<RendezVous> getALLRDVAG(Long idUser);

    List<RendezVous> getVALIDRDVAG(Long idUser);

    RendezVous getRDVASSCrisis(Long idCrisis);


}
