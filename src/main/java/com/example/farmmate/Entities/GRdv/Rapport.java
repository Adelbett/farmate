package com.example.farmmate.Entities.GRdv;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDateTime;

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
    String observation ;
    @Enumerated(EnumType.STRING)
    NiveauGravite niveauGravite;

    boolean suiviNecessaire;
    String urlFicheTechnique;
    String imageRapport;
    LocalDateTime dateCreation;


@OneToOne
@JsonIgnoreProperties("rapport") // ← si CriseAgricole contient un lien vers Rapport
    CriseAgricole criseagricole;
    long specId;


    public Boolean getSuiviNecessaire() {
        return this.suiviNecessaire;
    }
}
