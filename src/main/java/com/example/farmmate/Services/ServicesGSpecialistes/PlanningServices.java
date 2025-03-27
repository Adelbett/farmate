package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.Planning;
import com.example.farmmate.Repositories.RepoGSpescialistes.IPlanningRepository;
import com.example.farmmate.Services.ServicesGSpecialistes.IPlanningServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class PlanningServices implements IPlanningServices {
    @Autowired
    private IPlanningRepository planningRepository;
    @Override
    public Planning addPlanning(Planning planning) {
        return planningRepository.save(planning);
    }

    @Override
    public Planning updatePlanning(Planning planning) {
        return planningRepository.save(planning);
    }

    @Override
    public Planning findPlanning(Long numPlanning) {
        return planningRepository.findById(numPlanning).orElse(null);
    }

    @Override
    public void deletePlanning(Long numPlanning) {
     planningRepository.deleteById(numPlanning);
    }

    @Override
    public List<Planning> findAll() {
        return planningRepository.findAll();
    }
}
