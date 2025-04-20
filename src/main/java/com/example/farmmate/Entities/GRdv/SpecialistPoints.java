package com.example.farmmate.Entities.GRdv;


import com.example.farmmate.Entities.Guser.Specialist;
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
@JsonIgnoreProperties({"specialist"}) // Ignore the lazy-loaded specialist association

public class SpecialistPoints implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long idPoints  ;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idSpec", referencedColumnName = "idUser", insertable = false, updatable = false)
    private Specialist specialist;

    Long idSpec;

    Long nbPoints;

    @Column(name = "date_attribution")
    LocalDateTime dateAttribution;

    @Enumerated(EnumType.STRING)
    SpecialistLevel level;

    @PrePersist
    @PreUpdate
    public void updateLevel() {
        if (nbPoints == null) {
            level = SpecialistLevel.NEW;
        } else if (nbPoints >= 30) {
            level = SpecialistLevel.TOP;
        } else if (nbPoints >= 10) {
            level = SpecialistLevel.CONFIRMED;
        } else {
            level = SpecialistLevel.NEW;
        }
    }

}
