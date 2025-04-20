package com.example.farmmate.Services.Guser;

import ch.qos.logback.core.net.server.Client;
import com.example.farmmate.Entities.Guser.Agriculteur;
import com.example.farmmate.Entities.Guser.User;

public interface IuserService {
    Agriculteur addUser(Agriculteur agriculteur);
    User getUserById(Long idUser);


}
