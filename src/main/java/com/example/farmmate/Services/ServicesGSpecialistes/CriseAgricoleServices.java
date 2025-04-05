package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.CriseAgricoleDTO;
import com.example.farmmate.Entities.GRdv.Disponibilite;
import com.example.farmmate.Entities.GRdv.TypeCulture;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.TypeSpecialiste;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.RepoGSpescialistes.ICriseAgricoleRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IUserRepo;
import com.example.farmmate.Services.ServicesGSpecialistes.ICriseAgricoleServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class CriseAgricoleServices implements ICriseAgricoleServices {
    @Autowired
    private ICriseAgricoleRepository criseAgricoleRepository;
    private IUserRepo userRepo;

    @Override
    public CriseAgricole addCrise(CriseAgricole crise,Long userId) {

        crise.setUserId(userId);
        return criseAgricoleRepository.save(crise);
    }

    @Override
    public CriseAgricole updateCrise(CriseAgricole crise) {
        return criseAgricoleRepository.save(crise);
    }

    @Override
    public CriseAgricole findCrise(Long numCrise) {
        return criseAgricoleRepository.findById(numCrise).orElse(null);
    }

    @Override
    public void deleteCrise(Long numCrise) {
    criseAgricoleRepository.deleteById(numCrise);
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
                        crisis.getRapport() != null ? crisis.getRapport().getIdRapport() : null // Si tu veux l'id du Rapport
                );
                ListRes.add(criseDTO);
            }
        }
        return ListRes;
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
