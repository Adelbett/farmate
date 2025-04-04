package com.example.farmmate.Services.GProduit;

import com.example.farmmate.Entities.GProduit.Panier;
import com.example.farmmate.Entities.GProduit.Produit;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.GProduit.PanierRep;
import com.example.farmmate.Repositories.GProduit.ProduitRep;
import com.example.farmmate.Repositories.Guser.UserRep;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
@Service
public class PanierService implements IpanierService{


    @Autowired
    PanierRep panierRep;
    ProduitRep produitrep ;
    UserRep userRep ;





    @Override
    public Panier addPanier( Long idUsersession, Long idproduit,int quantitePanier) {
        // Récupérer le produit
        Produit produit = produitrep.findById(idproduit).orElse(null);
        if (produit == null) {
            throw new RuntimeException("Produit non trouvé pour l'ID: " + idproduit);
        }

        // Vérifier que la quantité est entre 10 et 500 kg
        if (quantitePanier < 10 || quantitePanier > 500) {
            throw new IllegalArgumentException("La quantité doit être comprise entre 10 et 500 kg.");
        }

        // Vérifier que la quantité demandée ne dépasse pas le stock disponible
        if (quantitePanier > produit.getStockProduit()) {
            throw new IllegalArgumentException("La quantité demandée dépasse le stock disponible.");
        }

        // Vérifier si un panier existe déjà pour cet utilisateur
        Panier panier = panierRep.findByUserId(idUsersession);
        if (panier == null) {
            // Si aucun panier n'existe, en créer un nouveau
            panier = new Panier();
            panier.setUserId(idUsersession);
            panier.setProduits(new HashSet<>()); // Initialisation de la liste des produits
            panier.setDateCreation(Date.valueOf(LocalDate.now()));
            produit.setQuantitePanier(quantitePanier);// Date actuelle
            panier = panierRep.save(panier);  // Sauvegarder d'abord le panier pour qu'il soit persisté
        }

        // Associer le produit au panier
        produit.setPanier(panier);
        panier.getProduits().add(produit);

        // Réduire le stock du produit en fonction de la quantité ajoutée au panier
        produit.setStockProduit(produit.getStockProduit() - quantitePanier);
        produit.setQuantitePanier(quantitePanier + produit.getQuantitePanier());

        // Sauvegarder le produit après mise à jour du stock
        produitrep.save(produit);  // Sauvegarder le produit avec la référence au panier

        // Sauvegarder le panier
        return panierRep.save(panier);  // Sauvegarder le panier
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

    @Override
    public long calculerTotalPanier(Long idUsersession) {
        // Récupérer le panier de l'utilisateur
        Panier panier = panierRep.findByUserId(idUsersession);
        if (panier == null) {
            throw new RuntimeException("Panier non trouvé pour l'utilisateur ID: " + idUsersession);
        }

        // Initialiser la somme totale
        long prixTotal = 0;

        // Parcourir les produits du panier
        for (Produit produit : panier.getProduits()) {
            // Calculer le prix du produit (quantité * prix unitaire)
            long prixProduit = produit.getPrixProduit() * produit.getQuantitePanier();
            // Ajouter le prix du produit à la somme totale
            prixTotal += prixProduit;
        }

        return prixTotal;    }


    @Override
    public Panier supprimerProduitDuPanier(Long idUsersession, Long idproduit) {
        // Récupérer le panier de l'utilisateur
        Panier panier = panierRep.findByUserId(idUsersession);
        if (panier == null) {
            throw new RuntimeException("Panier non trouvé pour l'utilisateur ID: " + idUsersession);
        }

        // Récupérer le produit
        Produit produit = produitrep.findById(idproduit).orElse(null);
        if (produit == null) {
            throw new RuntimeException("Produit non trouvé pour l'ID: " + idproduit);
        }

        // Vérifier si le produit est dans le panier
        boolean produitTrouve = false;
        for (Produit p : panier.getProduits()) {
            if (p.getIdProduit().equals(idproduit)) {
                // Si le produit est trouvé, supprimer de la collection sans toucher la table Produit
                panier.getProduits().remove(p);
                produitTrouve = true;

                // Restaurer le stock du produit
                produit.setStockProduit(produit.getStockProduit() + p.getQuantitePanier());

                // Supprimer la référence au panier dans le produit
                produit.setPanier(null);  // Suppression de l'association avec le panier

                // Sauvegarder les modifications du produit
                produitrep.save(produit);
                break;
            }
        }

        if (!produitTrouve) {
            throw new RuntimeException("Le produit n'est pas dans le panier.");
        }

        // Vérifier si le panier est vide après la suppression du produit
        if (panier.getProduits().isEmpty()) {
            // Si le panier est vide, supprimer le panier
            panierRep.delete(panier);
            return null; // Retourne null, car le panier a été supprimé
        }

        // Sauvegarder le panier après suppression du produit
        return panierRep.save(panier);
}

    @Override
    public List<Produit> getProduitsDuPanier(Long idUsersession) {
        System.out.println("ID utilisateur reçu: " + idUsersession);
        // Récupérer le panier de l'utilisateur
        Panier panier = panierRep.findByUserId(idUsersession);
        if (panier == null) {
            throw new RuntimeException("Panier non trouvé pour l'utilisateur ID: " + idUsersession);
        }

        // Retourner la liste des produits du panier
        return new ArrayList<>(panier.getProduits());
    }
    }

