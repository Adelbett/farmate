package com.example.farmmate.Repositories.Guser;

import com.example.farmmate.Entities.Guser.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

public interface UserRep  extends JpaRepository <User,Long> {
    User findByIdUser(Long idUser);
}
