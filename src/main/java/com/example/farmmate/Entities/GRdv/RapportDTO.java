package com.example.farmmate.Entities.GRdv;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RapportDTO {
    private Long idRapport;  // L'ID du rapport
    private String descriptionRapport;  // Description du rapport
    private NiveauGravite niveauGravite;  // Niveau de gravité de la crise
    private Boolean suiviNecessaire;  // Indicateur pour savoir si un suivi est nécessaire
    private String urlFicheTechnique;  // URL de la fiche technique, si disponible
    private Long criseAgricoleId;  // L'ID de la crise agricole associée
    private Long specId;  // L'ID du spécialiste, pour indiquer qui est responsable
}
