package com.example.farmmate.Controller.GSpecController;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.GRdv.RendezVous;
import com.example.farmmate.Services.ServicesGSpecialistes.IRendezVousServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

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
    public RendezVous updateRendezVous(@PathVariable Long idRdv,@RequestBody RendezVous newRdvDTO){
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
    public List<RendezVous> getRDVSpec(@PathVariable  Long idSpec) {
        return rendezVousServices.getRDVSpec(idSpec);
    }

    @GetMapping("getALLRDVSpec/{idSpec}")
    public List<RendezVous> getALLRDVSpec(@PathVariable  Long idSpec) {
        return rendezVousServices.getALLRDVSpec(idSpec);
    }

    @PutMapping("statValid/{idRDV}")
    public RendezVous updateRDVStatusToValid(@PathVariable Long idRDV){

        return rendezVousServices.updateRDVStatusToValid(idRDV);
    }

    @PutMapping("statANNULE/{idRDV}")
    public RendezVous updateRDVStatusToANNULE(@PathVariable Long idRDV){

        return rendezVousServices.updateRDVStatusToANNULE(idRDV);
    }

    @GetMapping("getALLRDVAG/{idUser}")
    public List<RendezVous> getALLRDVAG(@PathVariable  Long idUser) {
        return rendezVousServices.getALLRDVAG(idUser);
    }

    @GetMapping("getVALIDRDVAG/{idUser}")
    public List<RendezVous> getVALIDRDVAG(@PathVariable  Long idUser) {
        return rendezVousServices.getVALIDRDVAG(idUser);
    }

    @GetMapping("RDVByCRISIS/{idCrisis}")
    public RendezVous getRDVASSCrisis(@PathVariable Long idCrisis){
        return rendezVousServices.getRDVASSCrisis(idCrisis);
    }

    @DeleteMapping ("deleteRDV/{idRDV}")
    public   void deleteRendezVous(@PathVariable Long idRDV){
        rendezVousServices.deleteRendezVous(idRDV);
    }

    @PostMapping("MakeAnAppointment/{idDisponibilite}/{idUser}")
    public RendezVous makeAnAppointment(@RequestBody RendezVous rendezVous,@PathVariable Long idDisponibilite,@PathVariable Long idUser) {
        return rendezVousServices.makeAnAppointment(rendezVous,idDisponibilite,idUser);
    }


    @GetMapping("RDVBYUSERID/{userId}")
    public  List<RendezVous> getRdvByUser(@PathVariable Long userId) {
        return rendezVousServices.getRdvByUser(userId);
    }


    @GetMapping("getAgname/{userId}")
    public ResponseEntity<String> getUsername(@PathVariable Long userId) {
        String username = rendezVousServices.getUsername(userId);

        if (username != null) {
            return ResponseEntity.ok(username); // Si le nom d'utilisateur existe, renvoyer un status 200 avec le nom
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Utilisateur non trouvé"); // Sinon, renvoyer une erreur 404
        }
    }

    @PostMapping("rdvAuto/{idCrise}")
    public void gererRendezVousSelonRisque(@PathVariable Long idCrise){
        rendezVousServices.gererRendezVousSelonRisque(idCrise);

    }


    @GetMapping("/proposition-rdv/{id}")
    public ResponseEntity<RendezVous> getPropositionRendezVous(@PathVariable Long id) {
        Optional<RendezVous> proposition = rendezVousServices.proposerRendezVous(id);
        return proposition.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }


    @GetMapping("/specialists/{id}/is-temporarily-unavailable")
    public ResponseEntity<Boolean> isTemporarilyUnavailable(@PathVariable Long id) {
        boolean unavailable = rendezVousServices.isSpecialistTemporarilyUnavailable(id);
        return ResponseEntity.ok(unavailable);
    }
}
