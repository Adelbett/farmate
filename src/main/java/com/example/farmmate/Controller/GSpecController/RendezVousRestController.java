package com.example.farmmate.Controller.GSpecController;

import com.example.farmmate.Entities.GRdv.RendezVous;
import com.example.farmmate.Services.ServicesGSpecialistes.IRendezVousServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("rendezvous")
public class RendezVousRestController {
    @Autowired
    private IRendezVousServices rendezVousServices;

    @PostMapping("addRendezVous")
    public RendezVous addRendezVous(@RequestBody  RendezVous rendezVous){
        return rendezVousServices.addRendezVous(rendezVous);
    }

    @PutMapping("updateRendezVous")
    public RendezVous updateRendezVous(@RequestBody RendezVous rendezVous){
        return rendezVousServices.updateRendezVous(rendezVous);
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
