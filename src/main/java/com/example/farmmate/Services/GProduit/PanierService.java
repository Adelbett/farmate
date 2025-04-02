package com.example.farmmate.Services.GProduit;

import com.example.farmmate.Entities.GProduit.Panier;
import com.example.farmmate.Repositories.GProduit.PanierRep;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;
@AllArgsConstructor
@Service
public class PanierService implements IpanierService{
    @Autowired

    PanierRep panierRep;
    @Override
    public Panier addPanier(Panier panier) {
        return panierRep.save(panier);
    }

    @Override
    public Panier updatePanier(Panier panier) {
        return panierRep.save(panier);
    }

    @Override
    public Panier retrivePanier(Long idPanier) {
        return panierRep.findById(idPanier).orElse(null);
    }

    @Override
    public void deletePanier(Long idPanier) {
        panierRep.deleteById(idPanier);

    }

    @Override
    public List<Panier> retriveAll() {
        return panierRep.findAll();
    }
}
