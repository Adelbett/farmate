package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.*;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.TypeSpecialiste;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.RepoGSpescialistes.*;
import com.example.farmmate.Repositories.UserRep;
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
    private UserRep userRepo;
    private IRendezVousRepository rendezVousRepository;
    private MeteoService meteoService;
    private GeocodingService geocodingService;

    private IRapportRepository rapportRepository;
private ISpecPointsRepository specialistPointsRepository;
    private RisqueAgricoleService risqueAgricoleService;
    @Override
    public CriseAgricole addCrise(CriseAgricole crise, Long userId) {
        crise.setUserId(userId);

        // 1. Obtenir les coordonnées à partir de la localisation saisie
        GeocodingService.Coordinates coords = geocodingService.getCoordinates(crise.getLocalisation());

        if (coords != null) {
            // 2. Obtenir le lieu à partir des coordonnées (reverse geocoding)
            String lieu = geocodingService.getLieuFromCoordinates(coords.getLatitude(), coords.getLongitude());
            crise.setLocalisation(lieu); // On écrase la saisie avec le vrai nom du lieu

            // 3. Obtenir les données météo depuis les coordonnées
            MeteoService.WeatherData weatherData = meteoService.getWeatherData(coords.getLatitude(), coords.getLongitude());

            if (weatherData != null) {
                crise.setTemperature(weatherData.getTemperature());
                crise.setHumidite(weatherData.getHumidity());
            }
        }

        // 4. Calculer le risque
        Float risque = risqueAgricoleService.calculerRisque(crise);
        crise.setEstimationRisque(risque);

        // 5. Sauvegarder la crise avec les infos finales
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

        Specialist specialist = criseAgricole.getRendezvous().getDisponibilite().getSpecialist();
        // Décrémenter les points du spécialiste s'il existe
        if (specialist != null) {
            SpecialistPoints sp = specialistPointsRepository.findByIdSpec(specialist.getIdUser()).orElse(null);
            if (sp != null && sp.getNbPoints() > 0) {
                sp.setNbPoints(sp.getNbPoints() - 1);
                specialistPointsRepository.save(sp);
            }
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

    @Override
    public String getUsernameFromCrise(Long idCrise) {
        CriseAgricole crise=criseAgricoleRepository.findById(idCrise).orElse(null);
        if (crise.getRendezvous() != null &&
                crise.getRendezvous().getDisponibilite() != null &&
                crise.getRendezvous().getDisponibilite().getSpecialist() != null) {

            return crise.getRendezvous().getDisponibilite().getSpecialist().getUsername();
        }
        return null;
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
