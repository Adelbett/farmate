package com.example.farmmate.Entities.GRdv;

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
    Disponibilite disponibilite;

    @OneToOne(mappedBy = "rendezvous")
    CriseAgricole criseAgricole;

}
