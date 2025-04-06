package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Entities.GRdv.RapportDTO;
import com.example.farmmate.Repositories.RepoGSpescialistes.ICriseAgricoleRepository;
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
    private ICriseAgricoleRepository criseAgricoleRepository;
    @Override
    public Rapport addRapport(Rapport rapport, Long idCrise) {
        CriseAgricole criseAgricole=criseAgricoleRepository.findById(idCrise).orElse(null);
        rapport.setCriseagricole(criseAgricole);
        criseAgricole.setRapport(rapport);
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

    @Override
    public RapportDTO getRapportByCrisis(Long idCrisis) {
        // Récupérer la crise agricole en utilisant l'ID
        CriseAgricole criseAgricole = criseAgricoleRepository.findById(idCrisis).orElse(null);

        // Vérifier si la crise agricole existe et qu'elle a un rapport associé
        if (criseAgricole != null && criseAgricole.getRapport() != null) {
            // Convertir l'entité Rapport en RapportDTO
            Rapport rapport = criseAgricole.getRapport();
            return new RapportDTO(
                    rapport.getIdRapport(),
                    rapport.getDescrptionRapport(),
                    rapport.getNiveauGravite(),
                    rapport.getSuiviNecessaire(),
                    rapport.getUrlFicheTechnique(),
                    rapport.getCriseagricole() != null ? rapport.getCriseagricole().getIdCrise() : null,
                    rapport.getSpecId()
            );
        }

        // Si la crise n'existe pas ou n'a pas de rapport, retourner null ou un objet Vide
        return null;
    }

}
