package com.example.farmmate.Entities.Guser;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@DiscriminatorValue("Specialist")
@Getter
@Setter
public class Specialist extends User {
    @Enumerated(EnumType.STRING)
    private TypeSpecialiste specialite ;


}
