package com.example.farmmate.Controller.GProduit;

import com.example.farmmate.Entities.GProduit.Panier;
import com.example.farmmate.Services.GProduit.PanierService;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("panier")
@CrossOrigin("*")

public class PanierController {
    PanierService panierService ;
    @PostMapping("addPanier")
    public Panier addPanier(@RequestBody Panier panier) {
        return panierService.addPanier(panier);
    }@PutMapping("updatePanier")


    public Panier updatePanier(@RequestBody Panier panier) {
        return panierService.updatePanier(panier);
    }
    @GetMapping("get/{idPanier}")
    public Panier retrivePanier(Long idPanier) {
        return panierService.retrivePanier(idPanier);
    }
    @DeleteMapping("delete/{idPanier}")

    public void deletePanier(Long idPanier) {
        panierService.deletePanier(idPanier);

    }

    public List<Panier> retriveAll() {
        return panierService.retriveAll();
    }
}
