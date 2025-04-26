package com.example.farmmate.Controller.GSpecController;

import com.example.farmmate.Entities.GRdv.Rapport;
import com.example.farmmate.Services.ServicesGSpecialistes.IRapportServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("rapport")
@CrossOrigin("*")
public class RapportRestController {
    @Autowired
    private IRapportServices rapportServices;

    @PostMapping("addRapport/{idCrise}/{idSpec}")
    public Rapport addRapport(@RequestBody Rapport rapport,@PathVariable Long idCrise,@PathVariable Long idSpec){
        return rapportServices.addRapport(rapport,idCrise,idSpec);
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
    public Rapport getRapportByCrisis(@PathVariable Long idCrisis){
        return rapportServices.getRapportByCrisis(idCrisis);
    }

    @GetMapping("RapportPerUser/{idCrisis}/{idUser}")
    public Rapport getRapportByCrisisAndIdUser(@PathVariable Long idCrisis, @PathVariable Long idUser){
        return rapportServices.getRapportByCrisisAndIdUser(idCrisis,idUser);
    }

    @GetMapping("/analyze-image/{idCrise}")
    public ResponseEntity<Map<String, String>> analyzeImage(@PathVariable Long idCrise) {
        // Your existing analysis code
        String analysisResult = rapportServices.generateObservationsFromImage(idCrise);

        // Return as JSON
        Map<String, String> response = new HashMap<>();
        response.put("result", analysisResult);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/diseases-statistics")
    public ResponseEntity<Map<String, Integer>> getDiseasesStatistics() {
        Map<String, Integer> statistics = rapportServices.getDiseasesStatistics();
        return ResponseEntity.ok(statistics);
    }
}
