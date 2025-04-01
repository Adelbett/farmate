package com.example.farmmate.Services.GProduit;

import com.example.farmmate.Entities.GProduit.Produit;
import com.example.farmmate.Repositories.GProduit.ProduitRep;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@AllArgsConstructor
@Service
public class ProduitService implements IproduitService {
    ProduitRep produitrep ;
    @Override
    public Produit addPiste(Produit produit) {
        return produitrep.save(produit);
    }

    @Override
    public Produit updateProduit(Produit produit) {
        return produitrep.save(produit);
    }

    @Override
    public Produit retriveProduit(Long idProduit) {
        return produitrep.findById(idProduit).orElse(null);
    }

    @Override
    public void deletePiste(Long idProduit) {
       produitrep.deleteById(idProduit);
    }

    @Override
    public List<Produit> retriveAll() {
        return produitrep.findAll();
    }
}
