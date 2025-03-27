package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;

import java.util.List;

public interface ICriseAgricoleServices {

    CriseAgricole addCrise(CriseAgricole crise);
    CriseAgricole updateCrise(CriseAgricole crise);
    CriseAgricole findCrise(Long numCrise);
    void deleteCrise(Long numCrise);
    List<CriseAgricole> findAll();
}
