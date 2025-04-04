package com.example.farmmate.Services.GProduit;

import com.example.farmmate.Entities.GProduit.Panier;
import com.example.farmmate.Entities.GProduit.Produit;
import com.example.farmmate.Entities.Guser.Agriculteur;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.GProduit.PanierRep;
import com.example.farmmate.Repositories.GProduit.ProduitRep;
import com.example.farmmate.Repositories.Guser.UserRep;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
@AllArgsConstructor
@Service
@CrossOrigin("*")
public class ProduitService implements IproduitService {
    @Autowired

    ProduitRep produitrep ;
    UserRep userRep ;
    PanierRep panierRep;

    @Override
    public Produit addProduit(Produit produit, Long idUser) {
        User user = userRep.findById(idUser).orElse(null);
        Agriculteur agriculteur = (Agriculteur) user;
        produit.setAgriculteur(agriculteur);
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

    @Override
    public List<Produit> ListProduitByUser(Long idUser) {
        List<Produit> listd = produitrep.findAll();
        List<Produit> ListRes=new ArrayList<>();
        listd.forEach(produit -> {

                    if(produit.getAgriculteur().getIdUser()==idUser)
                        ListRes.add(produit);
                }



        );
        return ListRes;    }


}
