package com.example.farmmate.Controller.GSpecController;

import  com.example.farmmate.Entities.GRdv.Disponibilite;
import com.example.farmmate.Services.ServicesGSpecialistes.IDisponibiliteServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@CrossOrigin("*")
@RequestMapping("disponibilite")
public class DisponibiliteRestController {

    @Autowired
    private IDisponibiliteServices disponibiliteServices;

    @PostMapping("/addDispo/{idConnected}")

    public Disponibilite addDisponibilite(@RequestBody Disponibilite disponibilite, @PathVariable Long idConnected) {
        return disponibiliteServices.addDisponibilite(disponibilite, idConnected);

    }


    @PutMapping("updateDisponibilite/{idDispo}")
    public Disponibilite updateDisponibilite(@PathVariable Long idDispo,@RequestBody Disponibilite disponibilite){
        return disponibiliteServices.updateDisponibilite(idDispo,disponibilite);
    }

    @GetMapping("get/{numDisponibilite}")
    public Disponibilite retrieveDisponibilite(@PathVariable Long numDisponibilite){
        return disponibiliteServices.findDisponibilite(numDisponibilite);
    }

    @GetMapping("getallDispo")
    public List<Disponibilite> retrieveAllDisponibilities() {

        return disponibiliteServices.findAll();
    }

    @DeleteMapping("deleteDispo/{idDispo}")
    public void deleteDispo(@PathVariable Long idDispo) {

         disponibiliteServices.deleteDisponibilite(idDispo);
    }

    @GetMapping("/ViewDispo/{idConnected}")

    public List<Disponibilite> ViewDispo( @PathVariable Long idConnected) {
        return disponibiliteServices.ListDispoByUser(idConnected);

    }
}
