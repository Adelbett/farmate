package com.example.farmmate.Controller.GSpecController;

import com.example.farmmate.Entities.GRdv.SpecialistLevel;
import com.example.farmmate.Entities.GRdv.SpecialistPoints;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.TypeSpecialiste;
import com.example.farmmate.Services.ServicesGSpecialistes.SpecPointsServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("points")
@CrossOrigin("*")
public class SpecPointsController {
    @Autowired
    SpecPointsServices specialistPointsService;


    @GetMapping("/getBySpec/{idSpec}")
    public ResponseEntity<SpecialistPoints> getPointsBySpecialist(@PathVariable Long idSpec) {
        SpecialistPoints points = specialistPointsService.getPointsBySpecialistId(idSpec);
        if (points != null) {
            return ResponseEntity.ok(points);
        } else {
            // Return default points (e.g., level = 'NEW', points = 0) if no data exists
            SpecialistPoints defaultPoints = new SpecialistPoints();
            defaultPoints.setLevel(SpecialistLevel.NEW);
            defaultPoints.setNbPoints(0L);  // Or any default value
            return ResponseEntity.ok(defaultPoints);
        }
    }


    @GetMapping("SpecWithHighPoints/{specialite}")
    public List<Specialist> getTopSpecialistsBySpecialite(@PathVariable TypeSpecialiste specialite){
        return specialistPointsService.getTopSpecialistsBySpecialite(specialite);
    }
}
