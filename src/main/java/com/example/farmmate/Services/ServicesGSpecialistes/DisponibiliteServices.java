package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.Disponibilite;
import com.example.farmmate.Repositories.RepoGSpescialistes.IDisponibiliteRepository;
import com.example.farmmate.Services.ServicesGSpecialistes.IDisponibiliteServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class DisponibiliteServices implements IDisponibiliteServices {

    @Autowired

    private IDisponibiliteRepository disponibiliteRepository;

    @Override
    public Disponibilite addDisponibilite(Disponibilite disponibilite) {
        return disponibiliteRepository.save(disponibilite);
    }

    @Override
    public Disponibilite updateDisponibilite(Disponibilite disponibilite) {
        return disponibiliteRepository.save(disponibilite);
    }

    @Override
    public Disponibilite findDisponibilite(Long numDispo) {
        return disponibiliteRepository.findById(numDispo).orElse(null);
    }

    @Override
    public void deleteDisponibilite(Long numDispo) {
        disponibiliteRepository.deleteById(numDispo);
    }

    @Override
    public List<Disponibilite> findAll() {
        return disponibiliteRepository.findAll();
    }
}
