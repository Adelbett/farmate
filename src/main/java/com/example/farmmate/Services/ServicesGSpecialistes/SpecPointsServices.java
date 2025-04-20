package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.SpecialistPoints;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.TypeSpecialiste;
import com.example.farmmate.Repositories.RepoGSpescialistes.ISpecPointsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SpecPointsServices implements ISpecPointsServices{
    @Autowired
    ISpecPointsRepository specialistPointsRepository;
    @Override
    public SpecialistPoints getPointsBySpecialistId(Long idSpec) {
        return specialistPointsRepository.findByIdSpec(idSpec)
                .orElse(null); // Retourne null s'il n'existe pas encore
    }


    @Override
    public List<Specialist> getTopSpecialistsBySpecialite(TypeSpecialiste specialite) {
        return specialistPointsRepository.findTopBySpecialiteOrderByPoints(specialite)
                .stream()
                .map(SpecialistPoints::getSpecialist)
                .collect(Collectors.toList());
    }





}
