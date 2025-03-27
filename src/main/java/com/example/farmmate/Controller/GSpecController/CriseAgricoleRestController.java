package com.example.farmmate.Controller.GSpecController;


import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.example.farmmate.Services.ServicesGSpecialistes.ICriseAgricoleServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("criseagricole")
public class CriseAgricoleRestController {

    @Autowired
    private ICriseAgricoleServices criseAgricoleServices;

    @PostMapping("addCriseAgricole")
    public CriseAgricole addCriseAgricole(@RequestBody  CriseAgricole criseAgricole){
        return criseAgricoleServices.addCrise(criseAgricole);
    }

    @PutMapping("updateCriseAgricole")
    public  CriseAgricole updateCriseAgricole(@RequestBody  CriseAgricole criseAgricole){
        return criseAgricoleServices.updateCrise(criseAgricole);
    }

    @GetMapping("get/{numCriseAgricole}")
    public  CriseAgricole retrieveCriseAgricole(@PathVariable Long numCriseAgricole){
        return criseAgricoleServices.findCrise(numCriseAgricole);
    }

    @GetMapping("getallCrise")
    public List< CriseAgricole> retrieveAllCriseAgricole() {

        return criseAgricoleServices.findAll();
    }

}
