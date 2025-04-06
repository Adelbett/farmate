package com.example.farmmate.Services.GProduit;

import com.example.farmmate.Entities.GProduit.Panier;
import com.example.farmmate.Entities.GProduit.PanierProduit;
import com.example.farmmate.Entities.GProduit.Produit;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.GProduit.PanierProduitRep;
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
    PanierProduitRep panierProduitRep ;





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
            panier.setDateCreation(Date.valueOf(LocalDate.now()));
            panier = panierRep.save(panier);  // Sauvegarder d'abord le panier
        }

        // Vérifier si le produit est déjà dans le panier
        boolean produitDejaDansPanier = panier.getPanierProduits().stream()
                .anyMatch(pp -> pp.getProduit().getIdProduit().equals(produit.getIdProduit()));

        if (produitDejaDansPanier) {
            throw new IllegalArgumentException("Ce produit est déjà présent dans votre panier.");
        }

        // Créer un nouvel objet PanierProduit pour la jointure avec la quantité
        PanierProduit panierProduit = new PanierProduit();
        panierProduit.setPanier(panier);
        panierProduit.setProduit(produit);
        panierProduit.setQuantite(quantitePanier);

        // Réduire le stock du produit en fonction de la quantité ajoutée au panier
        produit.setStockProduit(produit.getStockProduit() - quantitePanier);

        // Sauvegarder le panierProduit (ajout dans la table de jointure)
        panierProduitRep.save(panierProduit);

        // Sauvegarder le produit avec le stock mis à jour
        produitrep.save(produit);

        // Sauvegarder le panier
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

    @Override
    public long calculerTotalPanier(Long idUsersession) {
        // Récupérer le panier de l'utilisateur
        Panier panier = panierRep.findByUserId(idUsersession);
        if (panier == null) {
            throw new RuntimeException("Panier non trouvé pour l'utilisateur ID: " + idUsersession);
        }

        // Initialiser la somme totale
        long prixTotal = 0;

        // Parcourir les produits du panier (en utilisant la table de jointure PanierProduit)
        for (PanierProduit panierProduit : panier.getPanierProduits()) {
            Produit produit = panierProduit.getProduit(); // Récupérer le produit
            int quantite = panierProduit.getQuantite(); // Quantité spécifique pour ce produit dans le panier

            // Calculer le prix du produit (quantité * prix unitaire)
            long prixProduit = produit.getPrixProduit() * quantite;

            // Ajouter le prix du produit à la somme totale
            prixTotal += prixProduit;
        }

        return prixTotal;   }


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
        PanierProduit panierProduitASupprimer = null;
        boolean produitTrouve = false;

        // Parcourir les produits dans la table de jointure pour trouver celui à supprimer
        for (PanierProduit panierProduit : panier.getPanierProduits()) {
            if (panierProduit.getProduit().getIdProduit().equals(idproduit)) {
                panierProduitASupprimer = panierProduit;
                produitTrouve = true;

                // Restaurer le stock du produit
                produit.setStockProduit(produit.getStockProduit() + panierProduit.getQuantite());
                produitrep.save(produit); // Sauvegarder la mise à jour du stock

                break;
            }
        }

        if (!produitTrouve) {
            throw new RuntimeException("Le produit n'est pas dans le panier.");
        }

        // Supprimer l'entrée de la table de jointure (PanierProduit)
        panier.getPanierProduits().remove(panierProduitASupprimer);
        panierProduitRep.delete(panierProduitASupprimer);

        // Vérifier si le panier est vide après la suppression du produit
        if (panier.getPanierProduits().isEmpty()) {
            // Si le panier est vide, supprimer le panier
            panierRep.delete(panier);
            return null; // Retourne null, car le panier a été supprimé
        }

        // Sauvegarder les modifications du panier
        return panierRep.save(panier);
}

    @Override
    public List<Produit> getProduitsDuPanier(Long idUsersession) {
        // Récupérer le panier de l'utilisateur
        Panier panier = panierRep.findByUserId(idUsersession);
        if (panier == null) {
            throw new RuntimeException("Panier non trouvé pour l'utilisateur ID: " + idUsersession);
        }

        // Créer une liste de produits vide
        List<Produit> produitsDuPanier = new ArrayList<>();

        // Parcourir les éléments de la table de jointure pour récupérer les produits associés
        for (PanierProduit panierProduit : panier.getPanierProduits()) {
            produitsDuPanier.add(panierProduit.getProduit()); // Ajouter le produit à la liste
        }

        // Retourner la liste des produits du panier
        return produitsDuPanier;
    }

    @Override
    public Panier modifierQuantitePanier(Long idUsersession, Long idproduit, int nouvelleQuantite) {
        // Récupérer le produit
        Produit produit = produitrep.findById(idproduit).orElse(null);
        if (produit == null) {
            throw new RuntimeException("Produit non trouvé pour l'ID: " + idproduit);
        }

        // Vérifier que la quantité est entre 10 et 500 kg
        if (nouvelleQuantite < 10 || nouvelleQuantite > 500) {
            throw new IllegalArgumentException("La quantité doit être comprise entre 10 et 500 kg.");
        }

        // Vérifier que la quantité demandée ne dépasse pas le stock disponible
        if (nouvelleQuantite > produit.getStockProduit()) {
            throw new IllegalArgumentException("La quantité demandée dépasse le stock disponible.");
        }

        // Récupérer le panier existant pour cet utilisateur
        Panier panier = panierRep.findByUserId(idUsersession);
        if (panier == null) {
            throw new RuntimeException("Aucun panier trouvé pour l'utilisateur ID: " + idUsersession);
        }

        // Vérifier si le produit est présent dans le panier
        PanierProduit panierProduitDansPanier = panier.getPanierProduits().stream()
                .filter(p -> p.getProduit().getIdProduit().equals(idproduit))
                .findFirst()
                .orElse(null);

        if (panierProduitDansPanier == null) {
            throw new RuntimeException("Produit non trouvé dans le panier.");
        }

        // Récupérer l'ancienne quantité dans le panier
        int ancienneQuantite = panierProduitDansPanier.getQuantite();

        // Mettre à jour la quantité du produit dans le panier
        panierProduitDansPanier.setQuantite(nouvelleQuantite);

        // Mettre à jour le stock du produit
        // Ajouter l'ancienne quantité au stock
        produit.setStockProduit(produit.getStockProduit() + ancienneQuantite);

        // Réduire le stock du produit en fonction de la nouvelle quantité
        produit.setStockProduit(produit.getStockProduit() - nouvelleQuantite);

        // Sauvegarder les modifications du produit
        produitrep.save(produit); // Sauvegarder le produit avec la nouvelle quantité

        // Sauvegarder uniquement le panier si nécessaire
        panierRep.save(panier); // Sauvegarder le panier avec le produit mis à jour

        return panier; // Retourner le panier mis à jour
} }

