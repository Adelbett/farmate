package com.example.farmmate.Services.Guser;

import ch.qos.logback.core.net.server.Client;
import com.example.farmmate.Entities.Guser.Agriculteur;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.Guser.UserRep;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor

public class UserService implements IuserService {
    @Autowired
    private  UserRep userRepo;

    @Override
    public Agriculteur addUser(Agriculteur agriculteur) {

        return userRepo.save(agriculteur);    }

    @Override
    public User getUserById(Long idUser) {
        return userRepo.findByIdUser(idUser);
    }

}
