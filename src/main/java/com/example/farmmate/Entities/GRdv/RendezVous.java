package com.example.farmmate.Entities.GRdv;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "idRdv"
)
public class RendezVous implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
     long idRdv;
    long userId; //session

    LocalDate dateRdv;

    LocalTime heureRdv;

    @Enumerated(EnumType.STRING)
    StatusRdv statusrdv;


    @ManyToOne
    @JsonIgnore
    Disponibilite disponibilite;



    @OneToOne(orphanRemoval = true, cascade = CascadeType.ALL)
    @JsonIgnore

    CriseAgricole criseAgricole;

}
