package com.example.farmmate.Entities.GRdv;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
@Data
public class RendezVousDTO {
    private Long idRdv;
    private Long userId;
    private LocalDate dateRdv;
    private LocalTime heureRdv;
    private StatusRdv statusrdv;

    // constructeur
    public RendezVousDTO(RendezVous rdv) {
        this.idRdv = rdv.getIdRdv();
        this.userId = rdv.getUserId();
        this.dateRdv = rdv.getDateRdv();
        this.heureRdv = rdv.getHeureRdv();
        this.statusrdv = rdv.getStatusrdv();
    }

    public RendezVousDTO(Long idRdv, Long userId, LocalDate dateRdv, LocalTime heureRdv, StatusRdv statusrdv) {
        this.idRdv = idRdv;
        this.userId = userId;
        this.dateRdv = dateRdv;
        this.heureRdv = heureRdv;
        this.statusrdv = statusrdv;
    }

    public RendezVousDTO() {

    }
}
