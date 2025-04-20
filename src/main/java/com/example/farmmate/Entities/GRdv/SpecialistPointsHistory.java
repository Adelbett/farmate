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
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SpecialistPointsHistory implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    Long idSpec;

    Long totalPoints; // total après incrément
    LocalDateTime dateAttribution;

    @ManyToOne(fetch = FetchType.EAGER) // Changed to EAGER from LAZY
    @JoinColumn(name = "specialist_id", referencedColumnName = "idUser", insertable = false, updatable = false)
    @JsonIgnoreProperties("pointsHistories") // Prevent circular references
    private Specialist specialist;
}