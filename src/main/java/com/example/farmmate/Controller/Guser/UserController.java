package com.example.farmmate.Controller.Guser;

import com.example.farmmate.Entities.Guser.Agriculteur;
import com.example.farmmate.Entities.Guser.User;
import com.example.farmmate.Services.Guser.IuserService;
import com.example.farmmate.Services.Guser.UserService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("user")
@CrossOrigin("*")

public class UserController  {
    @Autowired
    private UserService userServ ;
    @PostMapping("addspec")
    public Agriculteur addUser(@RequestBody Agriculteur agriculteur) {
        return userServ.addUser(agriculteur);    }
    @GetMapping("/getUserById/{idUser}")
    public User getUserById(@PathVariable Long idUser) {
        return userServ.getUserById(idUser);
    }
}
