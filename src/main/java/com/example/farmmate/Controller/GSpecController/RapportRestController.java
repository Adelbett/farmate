package com.example.farmmate.Controller.GSpecController;

import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Services.ServicesGSpecialistes.IRapportServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("rapport")
public class RapportRestController {
    @Autowired
    private IRapportServices rapportServices;

    @PostMapping("addRapport")
    public Rapport addRapport(@RequestBody Rapport rapport){
        return rapportServices.addRapport(rapport);
    }

    @PutMapping("updateRapport")
    public Rapport updateRapport(@RequestBody Rapport rapport){
        return rapportServices.updateRapport(rapport);
    }

    @GetMapping("get/{numRapport}")
    public Rapport retrieveRapport(@PathVariable Long numRapport){
        return rapportServices.findRapport(numRapport);
    }

    @GetMapping("getallRapport")
    public List<Rapport> retrieveAllRapport() {

        return rapportServices.findAll();
    }
}
