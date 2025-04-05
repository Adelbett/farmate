package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.*;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.RepoGSpescialistes.ICriseAgricoleRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IDisponibiliteRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IRendezVousRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IUserRepo;
import com.example.farmmate.Services.ServicesGSpecialistes.IRendezVousServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class RendezVousServices implements IRendezVousServices {

    @Autowired
    private IRendezVousRepository rendezVousRepository;
    private IUserRepo userRepo;
    private IDisponibiliteRepository disponibiliteRepository;
private ICriseAgricoleRepository criseAgricoleRepository;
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
    public RendezVous updateRendezVous(Long idRdv, RendezVous newRdv) {
        // Vérifier si le rendez-vous existe avec l'ID donné
        RendezVous existingRdv = rendezVousRepository.findById(idRdv)
                .orElseThrow(() -> new RuntimeException("Rendez-vous non trouvé avec l'ID : " + idRdv));

        // Vérifier si la date du rendez-vous est null
        if (newRdv.getDateRdv() != null) {
            // Vérifier si le jour du rendez-vous et la disponibilité sont compatibles
            if (!JourSemaine.fromDayOfWeek(newRdv.getDateRdv().getDayOfWeek()).equals(existingRdv.getDisponibilite().getJour())) {
                throw new RuntimeException("Le rendez-vous n'est pas compatible avec la disponibilité du spécialiste.");
            }
            existingRdv.setDateRdv(newRdv.getDateRdv());
        }

        // Vérifier si l'heure du rendez-vous est null
        if (newRdv.getHeureRdv() != null) {
            // Vérifier si l'heure du rendez-vous est dans l'intervalle de la disponibilité du spécialiste
            if (newRdv.getHeureRdv().isBefore(existingRdv.getDisponibilite().getHeureDebut()) ||
                    newRdv.getHeureRdv().isAfter(existingRdv.getDisponibilite().getHeureFin())) {
                throw new RuntimeException("L'heure du rendez-vous n'est pas dans l'intervalle de la disponibilité du spécialiste.");
            }
            existingRdv.setHeureRdv(newRdv.getHeureRdv());
        }

        // Vérifier si le statut du rendez-vous est null
        if (newRdv.getStatusrdv() != null) {
            existingRdv.setStatusrdv(newRdv.getStatusrdv());
        }

        // Autres champs à vérifier et mettre à jour si nécessaire
        // Par exemple, vérifier si d'autres attributs comme "disponibilite" sont null
        if (newRdv.getDisponibilite() != null) {
            existingRdv.setDisponibilite(newRdv.getDisponibilite());
        }

        // Sauvegarder le rendez-vous mis à jour
        return rendezVousRepository.save(existingRdv);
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


}
