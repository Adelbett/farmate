package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.*;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.RepoGSpescialistes.ICriseAgricoleRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IDisponibiliteRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IRendezVousRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IUserRepo;
import com.example.farmmate.Services.ServicesGSpecialistes.IRendezVousServices;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class RendezVousServices implements IRendezVousServices {

    @Autowired
    private IRendezVousRepository rendezVousRepository;
    private IUserRepo userRepo;
    private IDisponibiliteRepository disponibiliteRepository;
private ICriseAgricoleRepository criseAgricoleRepository;
private DisponibiliteServices disponibiliteServices;
    @Override
    public RendezVous associateRendezVousToDispo(RendezVous rendezVous, Long idDisponibilite,Long idUser,Long criseId) {

        // 1. Récupérer l'utilisateur en fonction de l'ID
        User user = userRepo.findById(idUser)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + idUser));
        // 2. Récupérer la disponibilité avec l'ID
        Disponibilite disponibilite = disponibiliteRepository.findById(idDisponibilite)
                .orElseThrow(() -> new RuntimeException("Disponibilité non trouvée avec l'ID : " + idDisponibilite));

        // 3. Vérifier si le jour du rendez-vous est le même que celui de la disponibilité
        if (!JourSemaine.fromDayOfWeek(rendezVous.getDateRdv().getDayOfWeek()).equals(disponibilite.getJour())) {
            throw new RuntimeException("Le jour du rendez-vous n'est pas compatible avec la disponibilité du spécialiste.");
        }

        // 4. Vérifier si l'heure du rendez-vous est compatible avec la disponibilité
        if (rendezVous.getHeureRdv().isBefore(disponibilite.getHeureDebut()) || rendezVous.getHeureRdv().isAfter(disponibilite.getHeureFin())) {
            throw new RuntimeException("Le rendez-vous n'est pas compatible avec la disponibilité du spécialiste.");
        }
        // 5. Associer l'utilisateur au rendez-vous
        rendezVous.setUserId(user.getIdUser()); // On associe l'ID de l'utilisateur qui prend le rendez-vous

        // 5. Associer le rendez-vous à la disponibilité
        rendezVous.setDisponibilite(disponibilite);
        CriseAgricole criseAgricole=criseAgricoleRepository.findById(criseId).orElse(null);
rendezVous.setCriseAgricole(criseAgricole);
        // 6. Sauvegarder et retourner le rendez-vous
        return rendezVousRepository.save(rendezVous);
    }

    @Override
    public RendezVousDTO updateRendezVous(Long idRdv, RendezVousDTO newRdvDTO) {
        // Vérifier si le rendez-vous existe avec l'ID donné
        RendezVous existingRdv = rendezVousRepository.findById(idRdv)
                .orElseThrow(() -> new RuntimeException("Rendez-vous non trouvé avec l'ID : " + idRdv));

        Long idUser = existingRdv.getDisponibilite().getSpecialist().getIdUser();
        List<Disponibilite> listDispo = disponibiliteServices.ListDispoByUser(idUser);

        // Si le statut actuel est VALIDE, on met automatiquement EN_COURS
        if (existingRdv.getStatusrdv() == StatusRdv.VALIDE) {
            newRdvDTO.setStatusrdv(StatusRdv.EN_COURS);
        }

        // Vérifier la date et heure du RDV
        if (newRdvDTO.getDateRdv() != null && newRdvDTO.getHeureRdv() != null) {
            JourSemaine jourRdv = JourSemaine.fromDayOfWeek(newRdvDTO.getDateRdv().getDayOfWeek());
            LocalTime heureRdv = newRdvDTO.getHeureRdv();

            // Vérifier s’il existe une dispo compatible
            boolean dispoCompatible = listDispo.stream().anyMatch(dispo ->
                    dispo.getJour().equals(jourRdv) &&
                            !heureRdv.isBefore(dispo.getHeureDebut()) &&
                            !heureRdv.isAfter(dispo.getHeureFin())
            );

            if (!dispoCompatible) {
                throw new RuntimeException("Aucune disponibilité du spécialiste ne correspond à la date/heure du rendez-vous.");
            }

            existingRdv.setDateRdv(newRdvDTO.getDateRdv());
            existingRdv.setHeureRdv(newRdvDTO.getHeureRdv());
        } else if (newRdvDTO.getDateRdv() != null) {
            existingRdv.setDateRdv(newRdvDTO.getDateRdv());
        } else if (newRdvDTO.getHeureRdv() != null) {
            existingRdv.setHeureRdv(newRdvDTO.getHeureRdv());
        }

        // Mettre à jour le statut si fourni
        if (newRdvDTO.getStatusrdv() != null) {
            existingRdv.setStatusrdv(StatusRdv.EN_COURS);
        }



        // Save the updated entity
        RendezVous updatedRdv = rendezVousRepository.save(existingRdv);

        // Convert the updated entity to RendezVousDTO and return
        return new RendezVousDTO(updatedRdv);
    }




    @Override
    public RendezVous findRendezVous(Long numRendezVous) {
        return rendezVousRepository.findById(numRendezVous).orElse(null);
    }

    @Override
    @Transactional
    public void deleteRendezVous(Long numRendezVous) {
        Optional<RendezVous> optionalRDV = rendezVousRepository.findById(numRendezVous);

        if (optionalRDV.isPresent()) {
            RendezVous rdv = optionalRDV.get();

            // ⚠️ Dissocier les entités associées pour éviter l’erreur
            rdv.setDisponibilite(null);
            rdv.setCriseAgricole(null);

            // Maintenant, suppression sécurisée
            rendezVousRepository.delete(rdv);
        } else {
            throw new EntityNotFoundException("Rendez-vous introuvable avec l'id : " + numRendezVous);
        }
    }

    @Override
    public List<RendezVous> findAll() {
        return rendezVousRepository.findAll();
    }

    @Override
    public List<RendezVousDTO> getRDVSpec(Long idSpec) {
        User user = userRepo.findById(idSpec).orElse(null);
        Specialist spec = (Specialist) user;

        List<RendezVous> listrdv = rendezVousRepository.findAll();
        List<RendezVousDTO> result = new ArrayList<>();

        listrdv.forEach(rdv -> {
            if (rdv.getDisponibilite().getSpecialist().equals(spec) && rdv.getStatusrdv()==StatusRdv.VALIDE) {
                result.add(new RendezVousDTO(rdv));
            }
        });

        return result;
    }

    @Override
    public List<RendezVousDTO> getALLRDVSpec(Long idSpec) {
        User user = userRepo.findById(idSpec).orElse(null);
        Specialist spec = (Specialist) user;

        List<RendezVous> listrdv = rendezVousRepository.findAll();
        List<RendezVousDTO> result = new ArrayList<>();

        listrdv.forEach(rdv -> {
            if (rdv.getDisponibilite().getSpecialist().equals(spec) ) {
                result.add(new RendezVousDTO(rdv));
            }
        });

        return result;
    }

    @Override
    public RendezVousDTO updateRDVStatusToValid(Long idRDV) {
        // Recherche du rendez-vous à partir de l'ID
        RendezVous rendezVous = rendezVousRepository.findById(idRDV).orElse(null);

        if (rendezVous != null) {
            // Mise à jour du statut du RDV
            rendezVous.setStatusrdv(StatusRdv.VALIDE);

            // Sauvegarde du rendez-vous mis à jour dans la base de données
            rendezVous = rendezVousRepository.save(rendezVous);

            // Conversion en RendezVousDTO
            RendezVousDTO rendezVousDTO = new RendezVousDTO(
                    rendezVous.getIdRdv(),
                    rendezVous.getUserId(),
                    rendezVous.getDateRdv(),
                    rendezVous.getHeureRdv(),
                    rendezVous.getStatusrdv()
            );

            return rendezVousDTO;
        }

        // Si le rendez-vous n'a pas été trouvé, retourne null ou un DTO avec des valeurs par défaut
        return null;
    }

    @Override
    public RendezVousDTO updateRDVStatusToANNULE(Long idRDV) {
        // Recherche du rendez-vous à partir de l'ID
        RendezVous rendezVous = rendezVousRepository.findById(idRDV).orElse(null);

        if (rendezVous != null) {
            // Mise à jour du statut du RDV
            rendezVous.setStatusrdv(StatusRdv.ANNULE);

            // Sauvegarde du rendez-vous mis à jour dans la base de données
            rendezVous = rendezVousRepository.save(rendezVous);

            // Conversion en RendezVousDTO
            RendezVousDTO rendezVousDTO = new RendezVousDTO(
                    rendezVous.getIdRdv(),
                    rendezVous.getUserId(),
                    rendezVous.getDateRdv(),
                    rendezVous.getHeureRdv(),
                    rendezVous.getStatusrdv()
            );

            return rendezVousDTO;
        }

        // Si le rendez-vous n'a pas été trouvé, retourne null ou un DTO avec des valeurs par défaut
        return null;
    }

    @Override
    public List<RendezVousDTO> getALLRDVAG(Long idUser) {



        List<RendezVous> listrdv = rendezVousRepository.findAll();
        List<RendezVousDTO> result = new ArrayList<>();

        listrdv.forEach(rdv -> {
            if (rdv.getUserId()==idUser ) {
                result.add(new RendezVousDTO(rdv));
            }
        });

        return result;
    }

    @Override
    public List<RendezVousDTO> getVALIDRDVAG(Long idUser) {

        List<RendezVous> listrdv = rendezVousRepository.findAll();
        List<RendezVousDTO> result = new ArrayList<>();

        listrdv.forEach(rdv -> {
            if (rdv.getUserId()==idUser && rdv.getStatusrdv()==StatusRdv.VALIDE) {
                result.add(new RendezVousDTO(rdv));
            }
        });

        return result;
    }

    @Override
    public RendezVousDTO getRDVASSCrisis(Long idCrisis) {
        CriseAgricole crisis = criseAgricoleRepository.findById(idCrisis).orElse(null);
        if (crisis == null) return null;

        List<RendezVous> listrdv = rendezVousRepository.findAll();

        for (RendezVous rdv : listrdv) {
            if (rdv.getCriseAgricole() != null && rdv.getCriseAgricole().equals(crisis)) {
                return new RendezVousDTO(rdv);
            }
        }

        return null;
    }



}
