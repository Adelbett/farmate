package com.example.farmmate.Controller.GSpecController.contUser;


import com.example.farmmate.Entities.GRdv.Disponibilite;
import com.example.farmmate.Entities.Guser.Agriculteur;
import com.example.farmmate.Entities.Guser.Specialist;
import com.example.farmmate.Services.ServicesGSpecialistes.IDisponibiliteServices;
import com.example.farmmate.Services.ServicesGSpecialistes.UserTest.IUserServ;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("specialist")
public class UserCont {
    @Autowired
    private IUserServ userServ;

    @PostMapping("addspec")
    public Specialist addDisponibilite(@RequestBody Specialist sp) {
        return userServ.addUser(sp);

    }

    @PostMapping("addAg")
    public Agriculteur addUser(@RequestBody Agriculteur agriculteur) {
        return userServ.addUser(agriculteur);    }
}
