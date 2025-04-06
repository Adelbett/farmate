package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Entities.GRdv.RapportDTO;
import com.example.farmmate.Entities.GRdv.StatusRdv;
import com.example.farmmate.Repositories.RepoGSpescialistes.ICriseAgricoleRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IRapportRepository;
import com.example.farmmate.Services.ServicesGSpecialistes.IRapportServices;
import jakarta.persistence.EntityNotFoundException;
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
    public Rapport updateRapport(Long idRapport, Rapport updatedRapport) {
        Rapport existingRapport = rapportRepository.findById(idRapport)
                .orElseThrow(() -> new EntityNotFoundException("Rapport non trouvé avec l'ID : " + idRapport));

        // Mise à jour des champs avec vérification de null
        if (updatedRapport.getDescrptionRapport() != null) {
            existingRapport.setDescrptionRapport(updatedRapport.getDescrptionRapport());
        }

        if (updatedRapport.getNiveauGravite() != null) {
            existingRapport.setNiveauGravite(updatedRapport.getNiveauGravite());
        }

        if (updatedRapport.getSuiviNecessaire() != null) {
            existingRapport.setSuiviNecessaire(updatedRapport.getSuiviNecessaire());
        }

        if (updatedRapport.getUrlFicheTechnique() != null) {
            existingRapport.setUrlFicheTechnique(updatedRapport.getUrlFicheTechnique());
        }

        if (updatedRapport.getCriseagricole() != null) {
            existingRapport.setCriseagricole(updatedRapport.getCriseagricole());
        }

        // Sauvegarde de la mise à jour
        return rapportRepository.save(existingRapport);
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



    @Override
    public RapportDTO getRapportByCrisisAndIdUser(Long idCrisis,Long idUser) {
        // Récupérer la crise agricole en utilisant l'ID
        CriseAgricole criseAgricole = criseAgricoleRepository.findById(idCrisis).orElse(null);

        // Vérifier si la crise agricole existe et qu'elle a un rapport associé
        if (criseAgricole != null && criseAgricole.getRapport() != null && criseAgricole.getUserId()==idUser && criseAgricole.getRendezvous().getStatusrdv()!= StatusRdv.EN_COURS) {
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
