package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Entities.GRdv.StatusRdv;
import com.example.farmmate.Repositories.RepoGSpescialistes.ICriseAgricoleRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IRapportRepository;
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
    public Rapport getRapportByCrisis(Long idCrisis) {
        // Utilisation de la méthode repository pour récupérer le rapport directement
        return rapportRepository.findByCriseagricoleIdCrise(idCrisis);
    }




    @Override
    public Rapport getRapportByCrisisAndIdUser(Long idCrisis, Long idUser) {
        // Récupérer le rapport à partir du repository
        Rapport rapport = rapportRepository.findByCriseagricole_IdCriseAndCriseagricole_UserId(idCrisis, idUser);

        // Vérifier si le rapport existe et que la crise est bien associée à l'utilisateur et que le statut du rendez-vous n'est pas EN_COURS
        if (rapport != null && rapport.getCriseagricole() != null && rapport.getCriseagricole().getRendezvous().getStatusrdv() != StatusRdv.EN_COURS) {
            return rapport;
        }

        // Si le rapport n'existe pas ou que les conditions ne sont pas remplies, retourne null
        return null;
    }


}
