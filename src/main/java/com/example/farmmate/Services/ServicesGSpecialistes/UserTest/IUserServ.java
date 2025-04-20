package com.example.farmmate.Services.ServicesGSpecialistes.UserTest;

import com.example.farmmate.Entities.Guser.Agriculteur;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Entities.Guser.User;


public interface IUserServ {
    Specialist addUser(Specialist sp);
    Agriculteur addUser(Agriculteur agriculteur);

}
