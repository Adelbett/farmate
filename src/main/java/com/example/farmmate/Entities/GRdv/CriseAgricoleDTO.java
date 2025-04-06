package com.example.farmmate.Entities.GRdv;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CriseAgricoleDTO {
    private long idCrise;
    private long userId;
    private TypeCulture culture;
    private float superficie;
    private String localisation;
    private String image;
    private float temperature;
    private float humidite;
    private Float estimationRisque;
    private Long rendezvousId; // Si tu veux juste l'id du rendez-vous
    private Rapport rapport; // Si tu veux juste l'id du rapport
}
