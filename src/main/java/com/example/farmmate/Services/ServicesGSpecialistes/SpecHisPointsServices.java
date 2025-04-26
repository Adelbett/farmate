package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.SpecialistPointsHistory;
import com.example.farmmate.Repositories.RepoGSpescialistes.ISpecPointHisRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SpecHisPointsServices implements ISpecHisPointServices {

    @Autowired
    ISpecPointHisRepo historyRepository;
    @Override
    public List<SpecialistPointsHistory> getHistoryBySpecialist(Long idSpec) {
        return historyRepository.findByIdSpecOrderByDateAttributionAsc(idSpec);

    }
}
