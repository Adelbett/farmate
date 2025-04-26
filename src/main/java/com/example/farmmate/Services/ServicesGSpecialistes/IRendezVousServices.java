package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.RendezVous;

import java.util.List;
import java.util.Optional;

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

    RendezVous makeAnAppointment(RendezVous rendezVous,  Long idDisponibilite,Long idUser);

    List<RendezVous> getRdvByUser(Long userId);

    String getUsername(Long idUser) ;
    void gererRendezVousSelonRisque(Long idCrise);

     Optional<RendezVous> proposerRendezVous(Long idCrise);

    boolean isSpecialistTemporarilyUnavailable(Long idSpec);
}
