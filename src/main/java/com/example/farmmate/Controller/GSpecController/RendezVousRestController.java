package com.example.farmmate.Controller.GSpecController;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.RendezVous;
import com.example.farmmate.Entities.GRdv.RendezVousDTO;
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

    @PostMapping("addRendezVous/{idDispo}/{idUser}/{idCrise}")
    public RendezVous addRendezVous(@RequestBody  RendezVous rendezVous,@PathVariable Long idDispo,@PathVariable Long idUser,@PathVariable Long idCrise){
        return rendezVousServices.associateRendezVousToDispo(rendezVous,idDispo,idUser,idCrise);
    }

    @PutMapping("updateRendezVous/{idRdv}")
    public RendezVousDTO updateRendezVous(@PathVariable Long idRdv,@RequestBody RendezVousDTO newRdvDTO){
        return rendezVousServices.updateRendezVous(idRdv,newRdvDTO);
    }

    @GetMapping("get/{numRendezVous}")
    public RendezVous retrieveRendezVous(@PathVariable Long numRendezVous){
        return rendezVousServices.findRendezVous(numRendezVous);
    }

    @GetMapping("getallRendezVous")
    public List<RendezVous> retrieveAllRendezVous() {

        return rendezVousServices.findAll();
    }
    @GetMapping("getRDVSpec/{idSpec}")
    public List<RendezVousDTO> getRDVSpec(@PathVariable  Long idSpec) {
        return rendezVousServices.getRDVSpec(idSpec);
    }

    @GetMapping("getALLRDVSpec/{idSpec}")
    public List<RendezVousDTO> getALLRDVSpec(@PathVariable  Long idSpec) {
        return rendezVousServices.getALLRDVSpec(idSpec);
    }

    @PutMapping("statValid/{idRDV}")
    public RendezVousDTO updateRDVStatusToValid(@PathVariable Long idRDV){

        return rendezVousServices.updateRDVStatusToValid(idRDV);
    }

    @PutMapping("statANNULE/{idRDV}")
    public RendezVousDTO updateRDVStatusToANNULE(@PathVariable Long idRDV){

        return rendezVousServices.updateRDVStatusToANNULE(idRDV);
    }

    @GetMapping("getALLRDVAG/{idUser}")
    public List<RendezVousDTO> getALLRDVAG(@PathVariable  Long idUser) {
        return rendezVousServices.getALLRDVAG(idUser);
    }

    @GetMapping("getVALIDRDVAG/{idUser}")
    public List<RendezVousDTO> getVALIDRDVAG(@PathVariable  Long idUser) {
        return rendezVousServices.getVALIDRDVAG(idUser);
    }

    @GetMapping("RDVByCRISIS/{idCrisis}")
    public RendezVousDTO getRDVASSCrisis(@PathVariable Long idCrisis){
        return rendezVousServices.getRDVASSCrisis(idCrisis);
    }

    @DeleteMapping ("deleteRDV/{idRDV}")
    public   void deleteRendezVous(@PathVariable Long idRDV){
        rendezVousServices.deleteRendezVous(idRDV);
    }
}
