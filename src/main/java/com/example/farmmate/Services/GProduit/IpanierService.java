package com.example.farmmate.Services.GProduit;

import com.example.farmmate.Entities.GProduit.Panier;

import java.util.List;

public interface IpanierService {
    Panier addPanier(Panier panier);
    Panier updatePanier(Panier panier);
    Panier retrivePanier(Long idPanier);
    void deletePanier(Long idPanier);
    List<Panier> retriveAll();
}
