package com.example.farmmate.Repositories.RepoGSpescialistes;

import com.example.farmmate.Entities.GRdv.SpecialistPoints;
import com.example.farmmate.Entities.Guser.TypeSpecialiste;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ISpecPointsRepository extends JpaRepository<SpecialistPoints,Long> {
    Optional<SpecialistPoints> findByIdSpec(Long idSpec);
    @Query("SELECT sp FROM SpecialistPoints sp JOIN FETCH sp.specialist s WHERE s.specialite = :specialite ORDER BY sp.nbPoints DESC")
    List<SpecialistPoints> findTopBySpecialiteOrderByPoints(@Param("specialite") TypeSpecialiste specialite);

    List<SpecialistPoints> findByIdSpecOrderByDateAttributionAsc(Long idSpec);


}
