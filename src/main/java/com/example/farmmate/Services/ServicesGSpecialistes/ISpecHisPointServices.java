package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.SpecialistPointsHistory;

import java.util.List;

public interface ISpecHisPointServices {
    List<SpecialistPointsHistory> getHistoryBySpecialist(Long idSpec);
}
