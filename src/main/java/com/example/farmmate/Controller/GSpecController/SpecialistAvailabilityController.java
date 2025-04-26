package com.example.farmmate.Controller.GSpecController;

import com.example.farmmate.Entities.GRdv.SpecialistUnavailabilityPeriod;
import com.example.farmmate.Services.ServicesGSpecialistes.SpecialistAvailabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/specialists")
@CrossOrigin("*")
public class SpecialistAvailabilityController {
    @Autowired
    private SpecialistAvailabilityService availabilityService;

    @GetMapping("/{idSpec}/availability")
    public ResponseEntity<SpecialistUnavailabilityPeriod> getSpecialistAvailability(@PathVariable Long idSpec) {
        // Vérifier si le spécialiste est indisponible
        LocalDateTime now = LocalDateTime.now();
        List<SpecialistUnavailabilityPeriod> activePeriods =
                availabilityService.findActivePeriodsForSpecialist(idSpec, now);

        SpecialistUnavailabilityPeriod dto = new SpecialistUnavailabilityPeriod();

        if (((List<?>) activePeriods).isEmpty()) {
            // Spécialiste disponible
            dto.setActive(true);
            return ResponseEntity.ok(dto);
        } else {
            // Spécialiste indisponible
            SpecialistUnavailabilityPeriod period = activePeriods.get(0);
            dto.setActive(false);
            dto.setReason(period.getReason());
            dto.setEndTime(period.getEndTime());
            return ResponseEntity.ok(dto);
        }
    }
}
