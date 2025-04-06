package com.example.farmmate.Services.GProduit;

import com.example.farmmate.Entities.GProduit.Panier;
import com.example.farmmate.Entities.GProduit.Produit;

import java.util.List;

public interface IproduitService {
    Produit addProduit(Produit produit ,Long idUser);
    Produit updateProduit(Produit produit , Long idProduit );
    Produit retriveProduit(Long idProduit );
    void deletePiste(Long idProduit);
    List<Produit> retriveAll();
    public List<Produit> ListProduitByUser(Long idUser) ;
}
