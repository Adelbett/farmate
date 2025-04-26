package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.SpecialistPoints;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.TypeSpecialiste;

import java.util.List;
import java.util.Optional;

public interface ISpecPointsServices {
    public SpecialistPoints getPointsBySpecialistId(Long idSpec) ;
    List<Specialist> getTopSpecialistsBySpecialite(TypeSpecialiste specialite);
}
