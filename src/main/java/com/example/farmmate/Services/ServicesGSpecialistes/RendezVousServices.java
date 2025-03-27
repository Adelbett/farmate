package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.RendezVous;
import com.example.farmmate.Repositories.RepoGSpescialistes.IRendezVousRepository;
import com.example.farmmate.Services.ServicesGSpecialistes.IRendezVousServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class RendezVousServices implements IRendezVousServices {

    @Autowired
    private IRendezVousRepository rendezVousRepository;
    @Override
    public RendezVous addRendezVous(RendezVous rendezVous) {
        return rendezVousRepository.save(rendezVous);
    }

    @Override
    public RendezVous updateRendezVous(RendezVous rendezVous) {
        return rendezVousRepository.save(rendezVous);
    }

    @Override
    public RendezVous findRendezVous(Long numRendezVous) {
        return rendezVousRepository.findById(numRendezVous).orElse(null);
    }

    @Override
    public void deleteRendezVous(Long numRendezVous) {
rendezVousRepository.deleteById(numRendezVous);
    }

    @Override
    public List<RendezVous> findAll() {
        return rendezVousRepository.findAll();
    }
}
