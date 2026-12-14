package com.hasnet.agendaya.adaptadores.entrada.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PaginasControlador {

    @GetMapping({"/m/{token}", "/p/{token}"})
    public String menu() {
        return "forward:/menu.html";
    }

    @GetMapping({"/panel", "/panel/"})
    public String panel() {
        return "forward:/panel.html";
    }
}
