package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.*;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.RepoGSpescialistes.*;
import com.example.farmmate.Repositories.UserRep;
import com.example.farmmate.Services.ServicesGSpecialistes.IRendezVousServices;
import jakarta.jws.soap.SOAPBinding;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class RendezVousServices implements IRendezVousServices {

    @Autowired

    private ISpecPointsRepository specialistPointsRepository;
    private IRendezVousRepository rendezVousRepository;
    private UserRep userRepo;
    private IDisponibiliteRepository disponibiliteRepository;
private ICriseAgricoleRepository criseAgricoleRepository;
private DisponibiliteServices disponibiliteServices;
    private RisqueAgricoleService risqueAgricoleService;
    private ISpecPointHisRepo specialistPointsHistoryRepository;

    @Override
    public boolean isSpecialistTemporarilyUnavailable(Long idSpec) {
        Optional<SpecialistPoints> pointsOpt = specialistPointsRepository.findByIdSpec(idSpec);

        if (pointsOpt.isPresent()) {
            SpecialistPoints points = pointsOpt.get();
            LocalDateTime lastAttribution = points.getDateAttribution();  // Récupérer la date de la dernière attribution

            // Vérifier si les points sont un multiple de 5 et si l'attribution date d'il y a moins de 30 minutes
            if (points.getNbPoints() % 5 == 0 && lastAttribution.isAfter(LocalDateTime.now().minusMinutes(30))) {
                return true; // Le spécialiste est temporairement indisponible
            }
        }

        return false; // Si les points ne sont pas multiples de 5 ou si l'attribution est trop vieille => disponible
    }




    @Override
    public RendezVous associateRendezVousToDispo(RendezVous rendezVous, Long idDisponibilite,Long idUser,Long criseId) {
        // ❌ Interdire aujourd'hui ou une date dans le passé
        if (!rendezVous.getDateRdv().isAfter(LocalDate.now())) {
            throw new RuntimeException("La date du rendez-vous doit être ultérieure à aujourd'hui.");
        }

        // ❌ Interdire aujourd'hui ou une date dans le passé
        if (!rendezVous.getDateRdv().isAfter(LocalDate.now())) {
            throw new RuntimeException("La date du rendez-vous doit être ultérieure à aujourd'hui.");
        }
// Vérifier s'il existe déjà un rendez-vous à cette date/heure/disponibilité pour cet utilisateur
        boolean exists = rendezVousRepository.existsByUserIdAndDateRdvAndHeureRdvAndDisponibilite_IdDisponibilite(
                idUser,
                rendezVous.getDateRdv(),
                rendezVous.getHeureRdv(),
                idDisponibilite
        );

        if (exists) {
            throw new RuntimeException("Un rendez-vous existe déjà pour cette date, heure et disponibilité.");
        }
        // 1. Récupérer l'utilisateur en fonction de l'ID
        User user = userRepo.findById(idUser)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + idUser));
        // 2. Récupérer la disponibilité avec l'ID
        Disponibilite disponibilite = disponibiliteRepository.findById(idDisponibilite)
                .orElseThrow(() -> new RuntimeException("Disponibilité non trouvée avec l'ID : " + idDisponibilite));

        if (isSpecialistTemporarilyUnavailable(disponibilite.getSpecialist().getIdUser())) {
            throw new RuntimeException("Le spécialiste a atteint la limite de rendez-vous dans les 30 dernières minutes. Veuillez réessayer plus tard.");
        }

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

// Récupérer le spécialiste lié
        Specialist specialist = rendezVous.getDisponibilite().getSpecialist();
        if (specialist != null) {
            Long idSpec = specialist.getIdUser(); // ou getIdUser(), selon ton modèle

            // Chercher les points du spécialiste
            SpecialistPoints sp = specialistPointsRepository.findByIdSpec(idSpec).orElse(null);
            if (sp != null) {
                sp.setNbPoints(sp.getNbPoints() + 1);
            } else {
                sp = new SpecialistPoints();
                sp.setIdSpec(idSpec);
                sp.setNbPoints(1L);
                sp.setDateAttribution(LocalDateTime.now());

            }

            if (sp.getNbPoints()  % 5 == 0) {
                sp.setDateAttribution(LocalDateTime.now());  // Mettre à jour la date d'attribution des points
            }

            specialistPointsRepository.save(sp);

            // Enregistre l'historique
            SpecialistPointsHistory history = new SpecialistPointsHistory();
            history.setIdSpec(idSpec);
            history.setTotalPoints(sp.getNbPoints());
            history.setDateAttribution(LocalDateTime.now());
            history.setSpecialist(specialist);
            specialistPointsHistoryRepository.save(history);
        }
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

            // Récupérer le spécialiste associé via la disponibilité
            Specialist specialist = null;
            if (rdv.getDisponibilite() != null) {
                specialist = rdv.getDisponibilite().getSpecialist();
            }

            // Dissocier les entités liées
            rdv.setDisponibilite(null);
            rdv.setCriseAgricole(null);

            // Supprimer le rendez-vous
            rendezVousRepository.delete(rdv);

            // Décrémenter les points du spécialiste s'il existe
            if (specialist != null) {
                SpecialistPoints sp = specialistPointsRepository.findByIdSpec(specialist.getIdUser()).orElse(null);
                if (sp != null && sp.getNbPoints() > 0) {
                    sp.setNbPoints(sp.getNbPoints() - 1);
                    specialistPointsRepository.save(sp);
                }
            }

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

    @Override
    public RendezVous makeAnAppointment(RendezVous rendezVous, Long idDisponibilite, Long idUser) {
        Disponibilite disponibilite = disponibiliteRepository.findById(idDisponibilite)
                .orElseThrow(() -> new RuntimeException("Disponibilité non trouvée avec l'ID : " + idDisponibilite));
        // Add this code after retrieving the disponibilite in makeAnAppointment
        if (isSpecialistTemporarilyUnavailable(disponibilite.getSpecialist().getIdUser())) {
            throw new RuntimeException("Le spécialiste a atteint la limite de rendez-vous dans les 30 dernières minutes. Veuillez réessayer plus tard.");
        }
        // ❌ Interdire aujourd'hui ou une date dans le passé
        if (!rendezVous.getDateRdv().isAfter(LocalDate.now())) {
            throw new RuntimeException("La date du rendez-vous doit être ultérieure à aujourd'hui.");
        }

        // ❌ Interdire aujourd'hui ou une date dans le passé
        if (!rendezVous.getDateRdv().isAfter(LocalDate.now())) {
            throw new RuntimeException("La date du rendez-vous doit être ultérieure à aujourd'hui.");
        }
        // Vérifier s'il existe déjà un rendez-vous à cette date/heure/disponibilité pour cet utilisateur
        boolean exists = rendezVousRepository.existsByUserIdAndDateRdvAndHeureRdvAndDisponibilite_IdDisponibilite(
                idUser,
                rendezVous.getDateRdv(),
                rendezVous.getHeureRdv(),
                idDisponibilite
        );

        if (exists) {
            throw new RuntimeException("Un rendez-vous existe déjà pour cette date, heure et disponibilité.");
        }
        // 1. Récupérer l'utilisateur en fonction de l'ID
        User user = userRepo.findById(idUser)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + idUser));
        // 2. Récupérer la disponibilité avec l'ID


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
        rendezVous.setCriseAgricole(null);



        Specialist specialist = rendezVous.getDisponibilite().getSpecialist();
        if (specialist != null) {
            Long idSpec = specialist.getIdUser(); // ou getIdUser(), selon ton modèle

            // Chercher les points du spécialiste
            SpecialistPoints sp = specialistPointsRepository.findByIdSpec(idSpec).orElse(null);
            if (sp != null) {
                sp.setNbPoints(sp.getNbPoints() + 1);
            } else {
                sp = new SpecialistPoints();
                sp.setIdSpec(idSpec);
                sp.setNbPoints(1L);
                sp.setDateAttribution(LocalDateTime.now());

            }
            if (sp.getNbPoints()  % 5 == 0) {
                sp.setDateAttribution(LocalDateTime.now());  // Mettre à jour la date d'attribution des points
            }

            specialistPointsRepository.save(sp);

            // Enregistre l'historique
            SpecialistPointsHistory history = new SpecialistPointsHistory();
            history.setIdSpec(idSpec);
            history.setTotalPoints(sp.getNbPoints());
            history.setDateAttribution(LocalDateTime.now());
            history.setSpecialist(specialist);
            specialistPointsHistoryRepository.save(history);
        }

        // 6. Sauvegarder et retourner le rendez-vous
        return rendezVousRepository.save(rendezVous);
    }

    @Override
    public List<RendezVous> getRdvByUser(Long userId) {
        return rendezVousRepository.findAll()
                .stream()
                .filter(rdv -> rdv.getUserId() == userId)
                .collect(Collectors.toList());
    }

    @Override
    public String getUsername(Long idUser) {
        User user= userRepo.findById(idUser).orElse(null);
        return user.getUsername();
    }


    @Override
    public void gererRendezVousSelonRisque(Long idCrise) {
        // Récupérer la crise agricole à partir de son ID
        CriseAgricole crise = criseAgricoleRepository.findById(idCrise).orElse(null);

        // Si la crise n'existe pas, afficher un message et retourner
        if (crise == null) {
            System.out.println("Crise agricole non trouvée pour l'ID " + idCrise);
            return;
        }

        float risque = crise.getEstimationRisque();

        // Vérifier si un RDV automatique est nécessaire
        if (!risqueAgricoleService.isRendezVousAutomatiqueNecessaire(risque)) {
            System.out.println("Pas de RDV automatique nécessaire.");
            return;
        }

        // Rechercher toutes les disponibilités
        List<Disponibilite> disponibilites = disponibiliteRepository.findAll();

        // Parcourir chaque disponibilité pour trouver une date compatible à venir
        for (Disponibilite dispo : disponibilites) {
            JourSemaine jourDispo = dispo.getJour();
            LocalTime heureDebut = dispo.getHeureDebut();
            LocalTime heureFin = dispo.getHeureFin();

            // Calculer la prochaine date correspondant à ce jour de semaine
            LocalDate dateProposee = getNextDateForJourSemaine(jourDispo);
            LocalDateTime dateTimeProposee = dateProposee.atTime(heureDebut);

            // Vérifier si la date et l'heure proposées sont dans les horaires de disponibilité
            if (dateTimeProposee.toLocalTime().isBefore(heureDebut) || dateTimeProposee.toLocalTime().isAfter(heureFin)) {
                // Si la date proposée est en dehors de l'heure de disponibilité, passer à la suivante
                continue;
            }

            // Créer le RDV automatique
            RendezVous rdv = new RendezVous();
            rdv.setDateRdv(dateProposee);
            rdv.setHeureRdv(heureDebut);
            rdv.setUserId(crise.getUserId());
            rdv.setDisponibilite(dispo);
            rdv.setCriseAgricole(crise);
rdv.setStatusrdv(StatusRdv.EN_COURS);
            // Mettre à jour les points du spécialiste
            Specialist specialist = dispo.getSpecialist();
            if (specialist != null) {
                Long idSpec = specialist.getIdUser();
                SpecialistPoints sp = specialistPointsRepository.findByIdSpec(idSpec).orElse(null);
                if (sp == null) {
                    sp = new SpecialistPoints();
                    sp.setIdSpec(idSpec);
                    sp.setNbPoints(1L);
                } else {
                    sp.setNbPoints(sp.getNbPoints() + 1);
                }
                specialistPointsRepository.save(sp);
            }

            // Sauvegarder RDV + crise
            rendezVousRepository.save(rdv);
            crise.setRendezvous(rdv);
            criseAgricoleRepository.save(crise);

            System.out.println("RDV automatique créé pour " + dateTimeProposee);
            return;
        }

        System.out.println("Aucune disponibilité compatible trouvée pour un RDV automatique.");
    }

    @Override
    public Optional<RendezVous> proposerRendezVous(Long idCrise) {
        CriseAgricole crise = criseAgricoleRepository.findById(idCrise).orElse(null);
        if (crise == null) {
            System.out.println("❌ Crise introuvable pour l'ID " + idCrise);
            return Optional.empty();
        }

        float risque = crise.getEstimationRisque();

        if (!risqueAgricoleService.isPropositionRendezVousRecommandee(risque)) {
            System.out.println("ℹ️ Proposition de RDV non recommandée selon le risque.");
            return Optional.empty();
        }

        List<Disponibilite> disponibilites = disponibiliteRepository.findAll();

        for (Disponibilite dispo : disponibilites) {
            Long idSpec = dispo.getSpecialist().getIdUser();
            if (isSpecialistTemporarilyUnavailable(idSpec)) {
                System.out.println("⛔ Spécialiste temporairement indisponible (ID: " + idSpec + ")");
                continue;
            }

            JourSemaine jourDispo = dispo.getJour();
            LocalTime heureDebut = dispo.getHeureDebut();
            LocalTime heureFin = dispo.getHeureFin();
            LocalDate dateProposee = getNextDateForJourSemaine(jourDispo);

            // Parcours des créneaux horaires par pas de 15 minutes
            for (LocalTime heureProposee = heureDebut;
                 !heureProposee.isAfter(heureFin);
                 heureProposee = heureProposee.plusMinutes(15)) {

                // Vérifie si un RDV existe déjà à cette date, heure, et disponibilité
                boolean rdvExists = rendezVousRepository.existsByDateRdvAndHeureRdvAndDisponibilite_IdDisponibilite(
                        dateProposee,
                        heureProposee,
                        dispo.getIdDisponibilite()
                );

                if (!rdvExists) {
                    RendezVous rdv = new RendezVous();
                    rdv.setDateRdv(dateProposee);
                    rdv.setHeureRdv(heureProposee);
                    rdv.setUserId(crise.getUserId());
                    rdv.setDisponibilite(dispo);
                    rdv.setCriseAgricole(crise);
                    rdv.setStatusrdv(StatusRdv.EN_COURS);

                    System.out.println("✅ RDV proposé avec le spécialiste " + dispo.getSpecialist().getUsername()
                            + " à " + heureProposee + " le " + dateProposee);

                    return Optional.of(rdv); // ✅ Retourne le premier créneau libre trouvé
                }
            }
        }

        System.out.println("❌ Aucun créneau disponible pour proposer un RDV.");
        return Optional.empty();
    }




    private LocalDate getNextDateForJourSemaine(JourSemaine jourSouhaite) {
        LocalDate date = LocalDate.now();
        while (JourSemaine.fromDayOfWeek(date.getDayOfWeek()) != jourSouhaite) {
            date = date.plusDays(1);
        }
        return date;
    }


}
