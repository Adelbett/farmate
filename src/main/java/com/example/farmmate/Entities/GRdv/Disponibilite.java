package com.example.farmmate.Entities.GRdv;

import com.example.farmmate.Entities.Guser.Specialist;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)

public class Disponibilite  implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long idDisponibilite;

    @Enumerated(EnumType.STRING)
    JourSemaine jour;

    LocalTime heureDebut;

    LocalTime heureFin;


    @ManyToOne
    @JoinColumn(name = "specialist_id")

    Specialist specialist;   //session

    @OneToMany(mappedBy = "disponibilite",cascade = CascadeType.ALL)
    @JsonManagedReference
    Set<RendezVous> rendezVousSet;

}
