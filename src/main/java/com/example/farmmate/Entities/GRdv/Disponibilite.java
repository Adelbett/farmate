package com.example.farmmate.Entities.GRdv;

import com.example.farmmate.Entities.Guser.Specialist;
import com.fasterxml.jackson.annotation.*;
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
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "idDisponibilite"
)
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
    @JsonIgnore
    Set<RendezVous> rendezVousSet;

}
