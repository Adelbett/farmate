package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Repositories.RepoGSpescialistes.IRapportRepository;
import com.example.farmmate.Services.ServicesGSpecialistes.IRapportServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class RapportServices implements IRapportServices {
    @Autowired
    private IRapportRepository rapportRepository;
    @Override
    public Rapport addRapport(Rapport rapport) {
        return rapportRepository.save(rapport);
    }

    @Override
    public Rapport updateRapport(Rapport rapport) {
        return rapportRepository.save(rapport);
    }

    @Override
    public Rapport findRapport(Long numRapport) {
        return rapportRepository.findById(numRapport).orElse(null);
    }

    @Override
    public void deleteRapport(Long numRapport) {
rapportRepository.deleteById(numRapport);
    }

    @Override
    public List<Rapport> findAll() {
        return rapportRepository.findAll();
    }
}
