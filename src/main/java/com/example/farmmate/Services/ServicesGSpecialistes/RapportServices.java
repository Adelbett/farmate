package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.NiveauGravite;
import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Entities.GRdv.StatusRdv;
import com.example.farmmate.Repositories.RepoGSpescialistes.ICriseAgricoleRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IRapportRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@Service
public class RapportServices implements IRapportServices {
    @Autowired
    private IRapportRepository rapportRepository;
    private ICriseAgricoleRepository criseAgricoleRepository;
    private  ImageAnalysisService imageAnalysisService;


    @Override
    public Rapport addRapport(Rapport rapport, Long idCrise) {
        CriseAgricole criseAgricole = criseAgricoleRepository.findById(idCrise)
                .orElseThrow(() -> new RuntimeException("CriseAgricole introuvable avec ID : " + idCrise));

        // Associer la crise au rapport
        this.initialiserRapport(rapport,criseAgricole);

        // Associer le rapport à la crise (relation bidirectionnelle)
        criseAgricole.setRapport(rapport);

        // Sauvegarde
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
        if (updatedRapport.getObservation() != null) {
            existingRapport.setObservation(updatedRapport.getObservation());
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

    @Override
    public double calculerTauxGravite(NiveauGravite niveau) {
        switch (niveau) {
            case FAIBLE: return 0.3;
            case MOYEN: return 0.6;
            case URGENT: return 0.9;
            default: return 0.5;
        }
    }

    @Override
    public int estimerInterventions(NiveauGravite niveau) {
        switch (niveau) {
            case FAIBLE: return 1;
            case MOYEN: return 2;
            case URGENT: return 4;
            default: return 2;
        }
    }

    @Override
    public void initialiserRapport(Rapport rapport, CriseAgricole crise) {
        rapport.setCriseagricole(crise);

        // Initialiser la date du rapport à maintenant
        rapport.setDateCreation(LocalDateTime.now());



        // Déterminer si un suivi est nécessaire
        boolean suivi = (rapport.getNiveauGravite() == NiveauGravite.URGENT);
        rapport.setSuiviNecessaire(suivi);


    }

    @Override
    public String generateObservationsFromImage(Long idCrise) {
        CriseAgricole crise = criseAgricoleRepository.findById(idCrise)
                .orElseThrow(() -> new EntityNotFoundException("Crise non trouvée avec l'ID : " + idCrise));

        if (crise.getImage() == null || crise.getImage().isEmpty()) {
            return "Aucune image disponible pour analyse.";
        }

        // Utilise le service d'analyse d'image pour générer des observations
        return imageAnalysisService.analyzeCropImage(crise.getImage());
    }


}
