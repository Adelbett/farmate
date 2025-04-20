package com.example.farmmate.Services.ServicesGSpecialistes.UserTest;

import com.example.farmmate.Entities.Guser.Agriculteur;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Repositories.RepoGSpescialistes.IUserRepo;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserServices implements IUserServ {
    @Autowired
    private IUserRepo userRepo;
    @Override
    public Specialist addUser(Specialist sp) {
        return userRepo.save(sp);
    }
    @Override
    public Agriculteur addUser(Agriculteur agriculteur) {
        return userRepo.save(agriculteur);
    }
}
