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
    public CriseAgricoleDTO updateCrise(Long id, CriseAgricoleDTO criseDetailsDTO) {
        // Find the CriseAgricole by id
        Optional<CriseAgricole> optionalCrise = criseAgricoleRepository.findById(id);

        if (optionalCrise.isPresent()) {
            CriseAgricole existingCrise = optionalCrise.get();

            // Check if the CriseAgricoleDTO contains valid data and update the fields of existingCrise
            if (criseDetailsDTO.getCulture() != null) {
                existingCrise.setCulture(criseDetailsDTO.getCulture());
            }
            if (criseDetailsDTO.getSuperficie() != 0) {
                existingCrise.setSuperficie(criseDetailsDTO.getSuperficie());
            }
            if (criseDetailsDTO.getLocalisation() != null) {
                existingCrise.setLocalisation(criseDetailsDTO.getLocalisation());
            }
            if (criseDetailsDTO.getImage() != null) {
                existingCrise.setImage(criseDetailsDTO.getImage());
            }
            if (criseDetailsDTO.getTemperature() != 0) {
                existingCrise.setTemperature(criseDetailsDTO.getTemperature());
            }
            if (criseDetailsDTO.getHumidite() != 0) {
                existingCrise.setHumidite(criseDetailsDTO.getHumidite());
            }

            // Save the updated CriseAgricole
            CriseAgricole updatedCrise = criseAgricoleRepository.save(existingCrise);

            // Handle null checks for rendezvous to avoid NullPointerException
            Long rendezvousId = null;
            if (updatedCrise.getRendezvous() != null && updatedCrise.getRendezvous() != null) {
                rendezvousId = updatedCrise.getRendezvous().getIdRdv();
            }

            // Return CriseAgricoleDTO with the updated values
            return new CriseAgricoleDTO(
                    updatedCrise.getIdCrise(),
                    updatedCrise.getUserId(),
                    updatedCrise.getCulture(),
                    updatedCrise.getSuperficie(),
                    updatedCrise.getLocalisation(),
                    updatedCrise.getImage(),
                    updatedCrise.getTemperature(),
                    updatedCrise.getHumidite(),
                    updatedCrise.getEstimationRisque(),
                    rendezvousId,
                    updatedCrise.getRapport()
            );
        } else {
            return null; // Optionally, throw a custom exception or return an empty DTO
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
    public List<CriseAgricoleDTO> findAll() {
        // Récupérer toutes les crises agricoles depuis le repository
        List<CriseAgricole> crises = criseAgricoleRepository.findAll();

        // Convertir chaque CriseAgricole en CriseAgricoleDTO
        List<CriseAgricoleDTO> criseDTOs = crises.stream().map(crise -> {
            // Récupérer le rapport de la crise agricole
            Rapport rapport = crise.getRapport();

            // Créer un CriseAgricoleDTO avec les valeurs de l'entité CriseAgricole
            return new CriseAgricoleDTO(
                    crise.getIdCrise(),
                    crise.getUserId(),
                    crise.getCulture(),
                    crise.getSuperficie(),
                    crise.getLocalisation(),
                    crise.getImage(),
                    crise.getTemperature(),
                    crise.getHumidite(),
                    crise.getEstimationRisque(),
                    crise.getRendezvous() != null ? crise.getRendezvous().getIdRdv() : null, // Si rendezvous existe
                    rapport // Ajouter le rapport
            );
        }).collect(Collectors.toList());

        return criseDTOs;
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
    public List<CriseAgricoleDTO> CriseByUserID(Long userID) {

        List<CriseAgricole> listALLcrisis = criseAgricoleRepository.findAll();
        List<CriseAgricoleDTO> ListRes = new ArrayList<>();

        for (CriseAgricole crisis : listALLcrisis) {
            if (crisis.getUserId() == userID) {
                // Crée un DTO et mappe les champs
                CriseAgricoleDTO criseDTO = new CriseAgricoleDTO(
                        crisis.getIdCrise(),
                        crisis.getUserId(),
                        crisis.getCulture(),
                        crisis.getSuperficie(),
                        crisis.getLocalisation(),
                        crisis.getImage(),
                        crisis.getTemperature(),
                        crisis.getHumidite(),
                        crisis.getEstimationRisque(),
                        crisis.getRendezvous() != null ? crisis.getRendezvous().getIdRdv() : null, // Si tu veux l'id du RDV
                        crisis.getRapport() != null ? crisis.getRapport() : null // Si tu veux l'id du Rapport
                );
                ListRes.add(criseDTO);
            }
        }
        return ListRes;
    }

    @Override
    public CriseAgricoleDTO viewCrisisSpec(Long idRDV) {
        // Retrieve the RendezVous by ID
        RendezVous rendezVous = rendezVousRepository.findById(idRDV).orElse(null);

        // Check if RendezVous exists and has an associated CriseAgricole
        if (rendezVous != null && rendezVous.getCriseAgricole() != null) {
            CriseAgricole crise = rendezVous.getCriseAgricole();

            // Map the CriseAgricole to CriseAgricoleDTO
            CriseAgricoleDTO criseDTO = new CriseAgricoleDTO();
            criseDTO.setIdCrise(crise.getIdCrise());
            criseDTO.setUserId(crise.getUserId());
            criseDTO.setCulture(crise.getCulture());
            criseDTO.setSuperficie(crise.getSuperficie());
            criseDTO.setLocalisation(crise.getLocalisation());
            criseDTO.setImage(crise.getImage());
            criseDTO.setTemperature(crise.getTemperature());
            criseDTO.setHumidite(crise.getHumidite());
            criseDTO.setEstimationRisque(crise.getEstimationRisque());
            criseDTO.setRendezvousId(rendezVous.getIdRdv()); // Add rendezvous ID to the DTO
           // If you want to include rapport ID, add this

            return criseDTO;
        } else {
            // If no associated CriseAgricole is found, return null or handle accordingly
            return null;
        }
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
