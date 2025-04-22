package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.Disponibilite;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.RepoGSpescialistes.IDisponibiliteRepository;
import com.example.farmmate.Repositories.UserRep;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class DisponibiliteServices implements IDisponibiliteServices {

    @Autowired

    private IDisponibiliteRepository disponibiliteRepository;
    private UserRep userRepo;

    @Override
    public Disponibilite addDisponibilite(Disponibilite disponibilite, Long idConnected) {
        // Récupérer l'utilisateur en fonction de l'ID
        User user = userRepo.findById(idConnected).orElse(null);

        if (user == null || !(user instanceof Specialist)) {
            throw new RuntimeException("Specialist non trouvé avec l'ID : " + idConnected);
        }

        // Si l'utilisateur est un Specialist, on le cast
        Specialist spec = (Specialist) user;
        disponibilite.setSpecialist(spec);

        return disponibiliteRepository.save(disponibilite);
    }





    @Override
    public Disponibilite updateDisponibilite(Long idDisponibilite, Disponibilite disponibilite) {
        // Vérifier si la disponibilité existe
        Disponibilite existingDisponibilite = disponibiliteRepository.findById(idDisponibilite)
                .orElseThrow(() -> new RuntimeException("Disponibilité non trouvée avec l'ID : " + idDisponibilite));

        // Mettre à jour la disponibilité avec les nouveaux détails, seulement si les nouveaux détails sont différents ou non null

        if (disponibilite.getHeureDebut() != null && !disponibilite.getHeureDebut().equals(existingDisponibilite.getHeureDebut())) {
            existingDisponibilite.setHeureDebut(disponibilite.getHeureDebut());
        }

        if (disponibilite.getHeureFin() != null && !disponibilite.getHeureFin().equals(existingDisponibilite.getHeureFin())) {
            existingDisponibilite.setHeureFin(disponibilite.getHeureFin());
        }

        if (disponibilite.getJour() != null && !disponibilite.getJour().equals(existingDisponibilite.getJour())) {
            existingDisponibilite.setJour(disponibilite.getJour());
        }

        // Autres champs à mettre à jour si nécessaire, en utilisant la même logique

        // Sauvegarder les modifications
        return disponibiliteRepository.save(existingDisponibilite);
    }




    @Override
    public Disponibilite findDisponibilite(Long numDispo) {
        return disponibiliteRepository.findById(numDispo).orElse(null);
    }

    @Override
    public void deleteDisponibilite(Long numDispo) {
        disponibiliteRepository.deleteById(numDispo);
    }

    @Override
    public List<Disponibilite> findAll() {  //faire un affichage de dispo par specialiste
        return disponibiliteRepository.findAll();
    }

    @Override
    public List<Disponibilite> ListDispoByUser(Long idUser) {

List<Disponibilite> listd = disponibiliteRepository.findAll();
List<Disponibilite> ListRes=new ArrayList<>();
listd.forEach(disponibilite -> {

    if(disponibilite.getSpecialist().getIdUser()==idUser)
        ListRes.add(disponibilite);
        }



        );
return ListRes;
    }

}
