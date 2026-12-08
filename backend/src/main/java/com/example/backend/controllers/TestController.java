package com.example.backend.controllers;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.db.dao.KorisnikRepo;

@RestController
@RequestMapping("/test")
@CrossOrigin(origins = "http://localhost:4200/")
public class TestController {

    @GetMapping("/broj-stamparija")
    public int brojStamparija() {
        return new KorisnikRepo().brojStamparija();
    }


    @GetMapping("/hash/{lozinka}")
    public String testHash(@PathVariable String lozinka) {
        return com.example.backend.util.PasswordUtil.hash(lozinka);
    }
}