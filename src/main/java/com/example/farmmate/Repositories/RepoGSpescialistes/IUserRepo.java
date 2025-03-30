package com.example.farmmate.Repositories.RepoGSpescialistes;

import com.example.farmmate.Entities.GRdv.RendezVous;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IUserRepo extends JpaRepository<User,Long> {
}
