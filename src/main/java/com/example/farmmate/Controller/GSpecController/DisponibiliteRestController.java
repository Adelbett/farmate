package com.example.farmmate.Controller.GSpecController;

import  com.example.farmmate.Entities.GRdv.Disponibilite;
import com.example.farmmate.Services.ServicesGSpecialistes.IDisponibiliteServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("disponibilite")
public class DisponibiliteRestController {

    @Autowired
    private IDisponibiliteServices disponibiliteServices;

    @PostMapping("addDisponibilite")
    public Disponibilite addDisponibilite(@RequestBody Disponibilite disponibilite){
        return disponibiliteServices.addDisponibilite(disponibilite);
    }

    @PutMapping("updateDisponibilite")
    public Disponibilite updateDisponibilite(@RequestBody Disponibilite disponibilite){
        return disponibiliteServices.updateDisponibilite(disponibilite);
    }

    @GetMapping("get/{numDisponibilite}")
    public Disponibilite retrieveDisponibilite(@PathVariable Long numDisponibilite){
        return disponibiliteServices.findDisponibilite(numDisponibilite);
    }

    @GetMapping("getallDispo")
    public List<Disponibilite> retrieveAllDisponibilities() {

        return disponibiliteServices.findAll();
    }
}
