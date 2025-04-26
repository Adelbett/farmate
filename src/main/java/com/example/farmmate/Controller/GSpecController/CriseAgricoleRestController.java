package com.example.farmmate.Controller.GSpecController;


import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Services.ServicesGSpecialistes.ICriseAgricoleServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@CrossOrigin("*")
@RequestMapping("criseagricole")

public class CriseAgricoleRestController {

    @Autowired
    private ICriseAgricoleServices criseAgricoleServices;

    @PostMapping("addCriseAgricole/{userId}")
    public CriseAgricole addCriseAgricole(@RequestBody  CriseAgricole criseAgricole,@PathVariable Long userId){
        return criseAgricoleServices.addCrise(criseAgricole,userId);
    }

    @PutMapping("updateCriseAgricole/{idCrise}")
    public CriseAgricole updateCrise(@PathVariable Long idCrise, @RequestBody CriseAgricole criseAgricole) {
        return criseAgricoleServices.updateCrise(idCrise,criseAgricole);
    }

    @GetMapping("get/{numCriseAgricole}")
    public  CriseAgricole retrieveCriseAgricole(@PathVariable Long numCriseAgricole){
        return criseAgricoleServices.findCrise(numCriseAgricole);
    }

    @GetMapping("getallCrise")
    public List< CriseAgricole> retrieveAllCriseAgricole() {

        return criseAgricoleServices.findAll();
    }

    @PostMapping ("/soumettre")
    public List<Specialist> getSpecialistesByCultureAndSpecialite(@RequestBody CriseAgricole criseAgricole) {
        return criseAgricoleServices.SpecialistBySpecialite(criseAgricole);
    }

    @GetMapping("allCrisisByUser/{userId}")
    public List<CriseAgricole> CriseByUserID(@PathVariable Long userId){
        return criseAgricoleServices.CriseByUserID(userId);
    }
@DeleteMapping ("deletecrisis/{idCrisis}")
public void deleteCrise(@PathVariable Long idCrisis){
        criseAgricoleServices.deleteCrise(idCrisis);
}

@GetMapping ("viewCrisisSpec/{idRDV}")
public CriseAgricole viewCrisisSpec(@PathVariable Long idRDV){
        return criseAgricoleServices.viewCrisisSpec(idRDV);
}

@GetMapping ("ALLSPEC")
    public  List<Specialist> getAllSpecialists(){
        return criseAgricoleServices.getAllSpecialists();
}

    @GetMapping("getSpecNameByCrisis/{idCrise}")
    public ResponseEntity<String> getUsernameFromCrise(@PathVariable Long idCrise) {
        String username = criseAgricoleServices.getUsernameFromCrise(idCrise);

        if (username != null) {
            return ResponseEntity.ok(username); // Si le nom d'utilisateur existe, renvoyer un status 200 avec le nom
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Utilisateur non trouvé"); // Sinon, renvoyer une erreur 404
        }
    }



}
