package com.example.farmmate.Entities.GRdv;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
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
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "idCrise"
)
public class CriseAgricole implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
   long idCrise ;

    long userId;
    @Enumerated(EnumType.STRING)
   TypeCulture culture ; //enum

Float superficie;  //impactée
String localisation ; //avec maps

    @Lob
    @Column(columnDefinition = "LONGTEXT")
String image; //s il veut poster une image de probleme

/*@ElementCollection
List<String> descrptionDeProblemeAvecImage;*/

Float temperature;
Float humidite;

Float estimationRisque; //pour des previsions , si risque elevé prise de rdv auto ou prop directe




    @OneToOne(mappedBy = "criseAgricole", cascade = CascadeType.ALL, orphanRemoval = true)

    RendezVous rendezvous;


    @OneToOne(mappedBy = "criseagricole", cascade = CascadeType.ALL, orphanRemoval = true)
 // Gère la sérialisation de la relation
    Rapport rapport;
}
