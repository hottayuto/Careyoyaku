package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/reservation/new")
    public String showReservationForm() {
        return "reservation_new"; // resources/templates/reservation_new.html を表示
    }
}