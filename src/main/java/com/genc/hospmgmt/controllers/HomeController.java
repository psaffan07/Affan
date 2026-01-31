package com.genc.hospmgmt.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping
    public String index(){
        return "index";
    }

    @GetMapping("/success")
    public String success(){
        return "success";
    }
    
    @GetMapping("/news-detail")
    public String showNewsDetails(Model model) {
        // If you have a separate file named news-details.html
        return "news-detail"; 
    }
    
    @GetMapping("/news-detail2")
    public String showNewsDetails2(Model model) {
        // If you have a separate file named news-details.html
        return "news-detail2"; 
    }
    
}
