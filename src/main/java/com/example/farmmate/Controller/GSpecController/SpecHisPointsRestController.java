package com.example.farmmate.Controller.GSpecController;

import com.example.farmmate.Entities.GRdv.SpecialistPointsHistory;
import com.example.farmmate.Services.ServicesGSpecialistes.ISpecHisPointServices;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("pointsHist")
@CrossOrigin("*")
public class SpecHisPointsRestController {
    @Autowired
    ISpecHisPointServices historyService;

    @GetMapping("/history/{idSpec}")
    public List<SpecialistPointsHistory> getHistoryBySpecialist(@PathVariable Long idSpec) {
        return historyService.getHistoryBySpecialist(idSpec);
    }
}
