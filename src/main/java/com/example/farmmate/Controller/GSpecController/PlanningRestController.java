package com.example.farmmate.Controller.GSpecController;


import com.example.farmmate.Entities.GRdv.Planning;
import com.example.farmmate.Services.ServicesGSpecialistes.IPlanningServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("planning")
public class PlanningRestController {

    @Autowired
    private IPlanningServices planningServices;

    @PostMapping("addPlanning/{specId}")
    public Planning addPlanning(@RequestBody Planning planning, @PathVariable Long specId){
        return planningServices.addPlanningWithDisponibilities(specId,planning);
    }

    @PutMapping("/updatePlanning/{idPlanning}")
    public Planning updatePlanning(@PathVariable Long idPlanning, @RequestBody Planning planning) {
        return planningServices.updatePlanning(idPlanning, planning);
    }

    @DeleteMapping("deleteplanningDispo/{idPlanning}")
    public void deletePlanningOrDisponibilite(
            @PathVariable Long idPlanning,
            @RequestParam(required = false) Long idDisponibilite) {

        planningServices.deletePlanningOrDisponibilite(idPlanning, idDisponibilite);


    }



    @GetMapping("get/{numPlanning}")
    public Planning retrievePlanning(@PathVariable Long numPlanning){
        return planningServices.findPlanning(numPlanning);
    }

    @GetMapping("getallPlannings")
    public List<Planning> retrieveAllPlannings() {

        return planningServices.findAll();
    }

}
