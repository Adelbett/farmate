package com.example.farmmate.Controller.GProduit;

import com.example.farmmate.Entities.GProduit.Produit;
import com.example.farmmate.Services.GProduit.ProduitService;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("produit")
public class ProduitController {
    ProduitService produitService ;
    @PostMapping("addProduit")
    public Produit addPiste(@RequestBody Produit produit) {
        return produitService.addPiste(produit);
    }
    @PutMapping("updateProduit")

    public Produit updateProduit(@RequestBody Produit produit) {
        return produitService.updateProduit(produit);
    }
    @GetMapping("get/{idProduit}")
    public Produit retriveProduit(Long idProduit) {
        return produitService.retriveProduit(idProduit);
    }
    @DeleteMapping("delete/{idProduit}")
    public void deletePiste(Long idProduit) {
        produitService.deletePiste(idProduit);
    }

    public List<Produit> retriveAll() {
        return produitService.retriveAll();
    }
}
