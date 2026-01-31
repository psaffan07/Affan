package com.genc.hospmgmt.controllers;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ModelAndView handleAllExceptions(HttpServletRequest request, Exception ex) {
        ModelAndView mav = new ModelAndView();
        
        // Pass data to your errorhandling.html
        mav.addObject("status", "500");
        mav.addObject("error", "Internal Server Error");
        mav.addObject("errorMessage", "An unexpected error occurred: " + ex.getMessage());
        
        // Set the view name to your HTML file
        mav.setViewName("errorhandling"); 
        return mav;
    }

    // You can also catch specific errors like 404 (if configured)
    @ExceptionHandler(org.springframework.web.servlet.NoHandlerFoundException.class)
    public ModelAndView handleNotFound(HttpServletRequest request, Exception ex) {
        ModelAndView mav = new ModelAndView();
        mav.addObject("status", "404");
        mav.addObject("error", "Page Not Found");
        mav.addObject("errorMessage", "The page you are looking for doesn't exist.");
        mav.setViewName("errorhandling");
        return mav;
    }
}