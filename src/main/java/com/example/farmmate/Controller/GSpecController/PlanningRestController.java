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

    @PostMapping("addPlanning")
    public Planning addPlanning(@RequestBody Planning planning){
        return planningServices.addPlanning(planning);
    }

    @PutMapping("updatePlanning")
    public Planning updateDisponibilite(@RequestBody Planning planning){
        return planningServices.updatePlanning(planning);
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
