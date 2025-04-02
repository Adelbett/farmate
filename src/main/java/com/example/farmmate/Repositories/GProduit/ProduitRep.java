package com.example.farmmate.Repositories.GProduit;

import com.example.farmmate.Entities.GProduit.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface ProduitRep extends JpaRepository<Produit,Long> {
}
