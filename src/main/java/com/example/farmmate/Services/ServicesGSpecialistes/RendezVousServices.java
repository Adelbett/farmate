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
    public RendezVous updateRendezVous(Long idRdv, RendezVous newRdv) {
        // Vérifie si le rendez-vous existe
        RendezVous existingRdv = rendezVousRepository.findById(idRdv)
                .orElseThrow(() -> new RuntimeException("Rendez-vous non trouvé avec l'ID : " + idRdv));

        Long idUser = existingRdv.getDisponibilite().getSpecialist().getIdUser();
        List<Disponibilite> listDispo = disponibiliteServices.ListDispoByUser(idUser);

        // Si le statut actuel est VALIDE, le passer automatiquement à EN_COURS
        if (existingRdv.getStatusrdv() == StatusRdv.VALIDE) {
            newRdv.setStatusrdv(StatusRdv.EN_COURS);
        }

        // Mise à jour date/heure si présents
        if (newRdv.getDateRdv() != null && newRdv.getHeureRdv() != null) {
            JourSemaine jourRdv = JourSemaine.fromDayOfWeek(newRdv.getDateRdv().getDayOfWeek());
            LocalTime heureRdv = newRdv.getHeureRdv();

            boolean dispoCompatible = listDispo.stream().anyMatch(dispo ->
                    dispo.getJour().equals(jourRdv) &&
                            !heureRdv.isBefore(dispo.getHeureDebut()) &&
                            !heureRdv.isAfter(dispo.getHeureFin())
            );

            if (!dispoCompatible) {
                throw new RuntimeException("Aucune disponibilité du spécialiste ne correspond à la date/heure du rendez-vous.");
            }

            existingRdv.setDateRdv(newRdv.getDateRdv());
            existingRdv.setHeureRdv(newRdv.getHeureRdv());
        } else if (newRdv.getDateRdv() != null) {
            existingRdv.setDateRdv(newRdv.getDateRdv());
        } else if (newRdv.getHeureRdv() != null) {
            existingRdv.setHeureRdv(newRdv.getHeureRdv());
        }

        // Mise à jour du statut si fourni
        if (newRdv.getStatusrdv() != null) {
            existingRdv.setStatusrdv(newRdv.getStatusrdv());
        }

        return rendezVousRepository.save(existingRdv);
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
    public List<RendezVous> getRDVSpec(Long idSpec) {
        User user = userRepo.findById(idSpec).orElse(null);

        if (!(user instanceof Specialist)) {
            throw new RuntimeException("L'utilisateur avec l'ID " + idSpec + " n'est pas un spécialiste.");
        }

        Specialist spec = (Specialist) user;

        List<RendezVous> listrdv = rendezVousRepository.findAll();
        List<RendezVous> result = new ArrayList<>();

        listrdv.forEach(rdv -> {
            if (rdv.getDisponibilite().getSpecialist().equals(spec) &&
                    rdv.getStatusrdv() == StatusRdv.VALIDE) {
                result.add(rdv);
            }
        });

        return result;
    }


    @Override
    public List<RendezVous> getALLRDVSpec(Long idSpec) {
        User user = userRepo.findById(idSpec).orElse(null);

        if (!(user instanceof Specialist)) {
            throw new RuntimeException("L'utilisateur avec l'ID " + idSpec + " n'est pas un spécialiste.");
        }

        Specialist spec = (Specialist) user;

        List<RendezVous> listrdv = rendezVousRepository.findAll();
        List<RendezVous> result = new ArrayList<>();

        for (RendezVous rdv : listrdv) {
            if (rdv.getDisponibilite().getSpecialist().equals(spec)) {
                result.add(rdv);
            }
        }

        return result;
    }


    @Override
    public RendezVous updateRDVStatusToValid(Long idRDV) {
        // Recherche du rendez-vous à partir de l'ID
        RendezVous rendezVous = rendezVousRepository.findById(idRDV).orElse(null);

        if (rendezVous != null) {
            // Mise à jour du statut du RDV
            rendezVous.setStatusrdv(StatusRdv.VALIDE);

            // Sauvegarde dans la base de données
            return rendezVousRepository.save(rendezVous);
        }

        // Si non trouvé, retourne null (ou tu peux lancer une exception si tu préfères)
        return null;
    }

    @Override
    public RendezVous updateRDVStatusToANNULE(Long idRDV) {
        // Recherche du rendez-vous à partir de l'ID
        RendezVous rendezVous = rendezVousRepository.findById(idRDV).orElse(null);

        if (rendezVous != null) {
            // Mise à jour du statut du RDV
            rendezVous.setStatusrdv(StatusRdv.ANNULE);

            // Sauvegarde du rendez-vous mis à jour
            return rendezVousRepository.save(rendezVous);
        }

        // Si non trouvé
        return null;
    }


    @Override
    public List<RendezVous> getALLRDVAG(Long idUser) {
        List<RendezVous> listrdv = rendezVousRepository.findAll();
        List<RendezVous> result = new ArrayList<>();

        listrdv.forEach(rdv -> {
            if (rdv.getUserId() == idUser) {
                result.add(rdv);
            }
        });

        return result;
    }

    @Override
    public List<RendezVous> getVALIDRDVAG(Long idUser) {
        List<RendezVous> listrdv = rendezVousRepository.findAll();
        List<RendezVous> result = new ArrayList<>();

        listrdv.forEach(rdv -> {
            if (rdv.getUserId() == idUser && rdv.getStatusrdv() == StatusRdv.VALIDE) {
                result.add(rdv);
            }
        });

        return result;
    }


    @Override
    public RendezVous getRDVASSCrisis(Long idCrisis) {
        return rendezVousRepository.findByCriseAgricole_IdCrise(idCrisis);
    }





}
