package com.example.farmmate.Entities.GRdv;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Rapport  implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long idRapport  ;

String descrptionRapport ;
    @Enumerated(EnumType.STRING)
    NiveauGravite niveauGravite;

    boolean suiviNecessaire;
    String urlFicheTechnique;
    String imageRapport;

@OneToOne
@JsonIgnore
    CriseAgricole criseagricole;
    long specId;


    public Boolean getSuiviNecessaire() {
        return this.suiviNecessaire;
    }
}
