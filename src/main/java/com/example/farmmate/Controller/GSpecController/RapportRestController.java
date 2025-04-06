package com.example.farmmate.Controller.GSpecController;

import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Entities.GRdv.RapportDTO;
import com.example.farmmate.Services.ServicesGSpecialistes.IRapportServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("rapport")
@CrossOrigin("*")
public class RapportRestController {
    @Autowired
    private IRapportServices rapportServices;

    @PostMapping("addRapport/{idCrise}")
    public Rapport addRapport(@RequestBody Rapport rapport,@PathVariable Long idCrise){
        return rapportServices.addRapport(rapport,idCrise);
    }

    @PutMapping("updateRapport/{idRapport}")
    public Rapport updateRapport(@PathVariable Long idRapport, @RequestBody Rapport updatedRapport){
        return rapportServices.updateRapport(idRapport,updatedRapport);
    }

    @GetMapping("get/{numRapport}")
    public Rapport retrieveRapport(@PathVariable Long numRapport){
        return rapportServices.findRapport(numRapport);
    }

    @GetMapping("getallRapport")
    public List<Rapport> retrieveAllRapport() {

        return rapportServices.findAll();
    }

    @GetMapping("getRapportByCrisis/{idCrisis}")
    public RapportDTO getRapportByCrisis(@PathVariable Long idCrisis){
        return rapportServices.getRapportByCrisis(idCrisis);
    }

    @GetMapping("RapportPerUser/{idCrisis}/{idUser}")
    public RapportDTO getRapportByCrisisAndIdUser(@PathVariable Long idCrisis, @PathVariable Long idUser){
        return rapportServices.getRapportByCrisisAndIdUser(idCrisis,idUser);
    }
}
