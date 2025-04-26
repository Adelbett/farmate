package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.Guser.Specialist;

import java.util.List;

public interface ICriseAgricoleServices {

    CriseAgricole addCrise(CriseAgricole crise,Long userId);
    CriseAgricole updateCrise(Long id, CriseAgricole criseDetailsDTO);
    CriseAgricole findCrise(Long numCrise);
    void deleteCrise(Long numCrise);
    List<CriseAgricole> findAll();

    List<Specialist> SpecialistBySpecialite(CriseAgricole crise);
List<CriseAgricole> CriseByUserID(Long userID);

    CriseAgricole viewCrisisSpec(Long idRDV);
    List<Specialist> getAllSpecialists();
     String getUsernameFromCrise(Long idCrise) ;

    }
