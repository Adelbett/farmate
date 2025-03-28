package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.Disponibilite;
import com.example.farmmate.Entities.GRdv.Planning;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Repositories.RepoGSpescialistes.IPlanningRepository;
import com.example.farmmate.Repositories.RepoGSpescialistes.IDisponibiliteRepository;
import com.example.farmmate.Services.ServicesGSpecialistes.IPlanningServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@AllArgsConstructor
@Service
public class PlanningServices implements IPlanningServices {

    @Autowired
    private IPlanningRepository planningRepository;
    private IDisponibiliteRepository disponibiliteRepository;

    @Override
    public Planning addPlanningWithDisponibilities(Long specId, Planning planning) {
        // 1. Récupérer le Specialist à partir de son ID
       /* Specialist specialist = userRepository.findById(specId)
                .orElseThrow(() -> new RuntimeException("Specialist not found"));

        // 2. Assigner le Specialist au Planning
        planning.setSpecialist(specialist);
*/
        // 3. Sauvegarder le planning dans la base de données
        Planning savedPlanning = planningRepository.save(planning);

        // 4. Assigner chaque disponibilité au planning créé
        Set<Disponibilite> disponibilites = planning.getDisponibilites();
        if (disponibilites != null) {
            for (Disponibilite disponibilite : disponibilites) {
                disponibilite.setPlanning(savedPlanning);  // Associer la disponibilité au planning
                disponibiliteRepository.save(disponibilite); // Sauvegarder la disponibilité
            }
        }

        // 5. Retourner le planning créé avec ses disponibilités et son spécialiste
        return savedPlanning;
    }



    @Override
    public Planning updatePlanning(Long idPlanning, Planning planning) {
        // Vérifier si le planning existe avant de le mettre à jour
        Planning existingPlanning = planningRepository.findById(idPlanning).orElse(null);
        if (existingPlanning == null) {
            throw new RuntimeException("Planning not found");
        }

        // Mettre à jour les disponibilités
        Set<Disponibilite> updatedDisponibilites = planning.getDisponibilites();
        if (updatedDisponibilites != null) {
            // Pour chaque disponibilité, vérifiez si elle existe déjà
            for (Disponibilite updatedDisponibilite : updatedDisponibilites) {
                // Si l'ID de la disponibilité est présent, vous mettez à jour celle-ci
                if (updatedDisponibilite.getIdDisponibilite() != 0) {
                    Disponibilite existingDisponibilite = disponibiliteRepository.findById(updatedDisponibilite.getIdDisponibilite()).orElse(null);
                    if (existingDisponibilite != null) {
                        // Mise à jour de la disponibilité existante
                        existingDisponibilite.setJour(updatedDisponibilite.getJour());
                        existingDisponibilite.setHeureDebut(updatedDisponibilite.getHeureDebut());
                        existingDisponibilite.setHeureFin(updatedDisponibilite.getHeureFin());
                        existingDisponibilite.setPlanning(existingPlanning); // Associer à ce planning
                        disponibiliteRepository.save(existingDisponibilite); // Sauvegarder la disponibilité mise à jour
                    }
                } else {
                    // Si l'ID est 0 (nouvelle disponibilité), vous l'ajoutez au planning
                    updatedDisponibilite.setPlanning(existingPlanning);
                    disponibiliteRepository.save(updatedDisponibilite); // Sauvegarder la nouvelle disponibilité
                }
            }

            // Vous pouvez éventuellement supprimer les disponibilités qui ne sont plus présentes
            // Cela pourrait être fait en comparant les ID et en supprimant celles qui ne sont plus dans la nouvelle liste
        }

        // Sauvegarder le planning mis à jour
        Planning updatedPlanning = planningRepository.save(existingPlanning);

        // Retourner le planning mis à jour
        return updatedPlanning;
    }



    @Override
    public Planning findPlanning(Long numPlanning) {
        return planningRepository.findById(numPlanning).orElse(null);
    }

    @Override
    public void deletePlanningOrDisponibilite(Long idPlanning, Long idDisponibilite) {
        if (idDisponibilite == null) {
            // Supprimer tout le planning
            Planning planning = planningRepository.findById(idPlanning).orElse(null);
            if (planning != null) {
                planningRepository.delete(planning);
            } else {
                throw new RuntimeException("Planning not found");
            }
        } else {
            // Supprimer une seule disponibilité
            Disponibilite disponibilite = disponibiliteRepository.findById(idDisponibilite).orElse(null);
            if (disponibilite != null) {
                disponibiliteRepository.delete(disponibilite);
            } else {
                throw new RuntimeException("Disponibilité not found");
            }
        }
    }


    @Override
    public List<Planning> findAll() {
        return planningRepository.findAll();
    }
}
