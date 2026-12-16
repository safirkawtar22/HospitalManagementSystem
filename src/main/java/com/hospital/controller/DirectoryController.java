package com.hospital.controller;

import com.hospital.repository.SpecialiteRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DirectoryController {
    private final SpecialiteRepository specialites;

    public DirectoryController(SpecialiteRepository specialites) {
        this.specialites = specialites;
    }

    @GetMapping("/specialites")
    public String spec(Model model) {
        model.addAttribute("items", specialites.findAll());
        model.addAttribute("title", "Spécialités");
        return "directory";
    }
}
