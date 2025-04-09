package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.*;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.TypeSpecialiste;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.RepoGSpescialistes.ICriseAgricoleRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IRapportRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IRendezVousRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IUserRepo;
import com.example.farmmate.Services.ServicesGSpecialistes.ICriseAgricoleServices;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class CriseAgricoleServices implements ICriseAgricoleServices {
    @Autowired
    private ICriseAgricoleRepository criseAgricoleRepository;
    private IUserRepo userRepo;
    private IRendezVousRepository rendezVousRepository;
private IRapportRepository rapportRepository;
    @Override
    public CriseAgricole addCrise(CriseAgricole crise,Long userId) {

        crise.setUserId(userId);
        return criseAgricoleRepository.save(crise);
    }

    @Override
    public CriseAgricole updateCrise(Long id, CriseAgricole criseDetails) {
        Optional<CriseAgricole> optionalCrise = criseAgricoleRepository.findById(id);

        if (optionalCrise.isPresent()) {
            CriseAgricole existingCrise = optionalCrise.get();

            // Mise à jour conditionnelle des champs
            if (criseDetails.getCulture() != null) {
                existingCrise.setCulture(criseDetails.getCulture());
            }
            if (criseDetails.getSuperficie() != null && criseDetails.getSuperficie() != 0) {
                existingCrise.setSuperficie(criseDetails.getSuperficie());
            }
            if (criseDetails.getLocalisation() != null) {
                existingCrise.setLocalisation(criseDetails.getLocalisation());
            }
            if (criseDetails.getImage() != null) {
                existingCrise.setImage(criseDetails.getImage());
            }
            if (criseDetails.getTemperature() != null && criseDetails.getTemperature() != 0) {
                existingCrise.setTemperature(criseDetails.getTemperature());
            }
            if (criseDetails.getHumidite() != null && criseDetails.getHumidite() != 0) {
                existingCrise.setHumidite(criseDetails.getHumidite());
            }

            // Mise à jour des autres champs si nécessaires (ex. estimationRisque)
            if (criseDetails.getEstimationRisque() != null && criseDetails.getEstimationRisque() != 0) {
                existingCrise.setEstimationRisque(criseDetails.getEstimationRisque());
            }

            // Enregistre l'entité mise à jour
            return criseAgricoleRepository.save(existingCrise);
        } else {
            return null; // Ou lever une exception personnalisée
        }
    }




    @Override
    public CriseAgricole findCrise(Long numCrise) {
        return criseAgricoleRepository.findById(numCrise).orElse(null);
    }

    @Override


    public void deleteCrise(Long numCrise) {
        CriseAgricole criseAgricole = criseAgricoleRepository.findById(numCrise)
                .orElseThrow(() -> new EntityNotFoundException("CriseAgricole non trouvée avec l'ID : " + numCrise));

        // Supprimer la crise et toutes ses entités associées
        if (criseAgricole.getRendezvous() != null) {
            rendezVousRepository.delete(criseAgricole.getRendezvous());
        }
        if (criseAgricole.getRapport() != null) {
            rapportRepository.delete(criseAgricole.getRapport());
        }

        criseAgricoleRepository.delete(criseAgricole);  // Supprimer la crise elle-même
    }

    @Override
    public List<CriseAgricole> findAll() {
        return criseAgricoleRepository.findAll();
    }


    @Override
    public List<Specialist> SpecialistBySpecialite(CriseAgricole crise) {
        // Récupérer le type de spécialité en fonction de la culture de la crise
        TypeSpecialiste specialisteType = getSpecialisteTypeForCulture(crise.getCulture());

        // Récupérer tous les utilisateurs
        List<User> users = userRepo.findAll();

        // Filtrer les utilisateurs qui sont des instances de Specialist et correspondent à la spécialité
        return users.stream()
                .filter(user -> user instanceof Specialist) // Garder seulement les instances de Specialiste
                .map(user -> (Specialist) user) // Convertir User en Specialiste
                .filter(specialiste -> specialiste.getSpecialite() == specialisteType) // Filtrer par spécialité
                .collect(Collectors.toList());
    }

    @Override
    public List<CriseAgricole> CriseByUserID(Long userID) {
        return criseAgricoleRepository.findAll()
                .stream()
                .filter(crise -> crise.getUserId() == userID)
                .collect(Collectors.toList());
    }


    @Override
    public CriseAgricole viewCrisisSpec(Long idRDV) {
        // Récupère le rendez-vous
        RendezVous rendezVous = rendezVousRepository.findById(idRDV).orElse(null);

        if (rendezVous != null && rendezVous.getCriseAgricole() != null) {
            return rendezVous.getCriseAgricole();
        } else {
            return null;
        }
    }




    @Override
    public List<Specialist> getAllSpecialists() {
        // Récupérer tous les utilisateurs
        List<User> users = userRepo.findAll();

        // Filtrer les utilisateurs qui sont des instances de Specialist
        return users.stream()
                .filter(user -> user instanceof Specialist) // Garder seulement les instances de Specialist
                .map(user -> (Specialist) user) // Convertir User en Specialist
                .collect(Collectors.toList());
    }





    private TypeSpecialiste getSpecialisteTypeForCulture(TypeCulture culture) {
        switch (culture) {
            case CEREALES:
                return TypeSpecialiste.Agronome_spécialisé_en_cultures_céréalières;
            case LEGUMINEUSES:
                return TypeSpecialiste.Spécialiste_en_légumineuses;
            case PLANTES_OLEAGINEUSES:
                return TypeSpecialiste.Agronome_spécialisé_en_oléagineux;
            case LEGUMES:
                return TypeSpecialiste.Maraîcher;
            case FRUITS:
                return TypeSpecialiste.Arboriculteur;
            default:
                throw new IllegalArgumentException("Culture type not supported");
        }
    }
}
