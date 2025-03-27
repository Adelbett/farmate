package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Repositories.RepoGSpescialistes.ICriseAgricoleRepository;
import com.example.farmmate.Services.ServicesGSpecialistes.ICriseAgricoleServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class CriseAgricoleServices implements ICriseAgricoleServices {
    @Autowired
    private ICriseAgricoleRepository criseAgricoleRepository;


    @Override
    public CriseAgricole addCrise(CriseAgricole crise) {
        return criseAgricoleRepository.save(crise);
    }

    @Override
    public CriseAgricole updateCrise(CriseAgricole crise) {
        return criseAgricoleRepository.save(crise);
    }

    @Override
    public CriseAgricole findCrise(Long numCrise) {
        return criseAgricoleRepository.findById(numCrise).orElse(null);
    }

    @Override
    public void deleteCrise(Long numCrise) {
    criseAgricoleRepository.deleteById(numCrise);
    }

    @Override
    public List<CriseAgricole> findAll() {
        return criseAgricoleRepository.findAll();
    }
}
