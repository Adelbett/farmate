package com.example.farmmate.Controller.GSpecController;

import com.example.farmmate.Entities.GRdv.RendezVous;
import com.example.farmmate.Services.ServicesGSpecialistes.IRendezVousServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@CrossOrigin("*")
@RequestMapping("rendezvous")
public class RendezVousRestController {
    @Autowired
    private IRendezVousServices rendezVousServices;

    @PostMapping("addRendezVous/{idDispo}/{idUser}")
    public RendezVous addRendezVous(@RequestBody  RendezVous rendezVous,@PathVariable Long idDispo,@PathVariable Long idUser){
        return rendezVousServices.associateRendezVousToDispo(rendezVous,idDispo,idUser);
    }

    @PutMapping("updateRendezVous/{idRdv}")
    public RendezVous updateRendezVous(@PathVariable Long idRdv,@RequestBody RendezVous rendezVous){
        return rendezVousServices.updateRendezVous(idRdv,rendezVous);
    }

    @GetMapping("get/{numRendezVous}")
    public RendezVous retrieveRendezVous(@PathVariable Long numRendezVous){
        return rendezVousServices.findRendezVous(numRendezVous);
    }

    @GetMapping("getallRendezVous")
    public List<RendezVous> retrieveAllRendezVous() {

        return rendezVousServices.findAll();
    }
}
