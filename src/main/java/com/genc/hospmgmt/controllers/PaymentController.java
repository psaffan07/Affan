package com.genc.hospmgmt.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.genc.hospmgmt.entity.Payment;
import com.genc.hospmgmt.service.PaymentService;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    @Autowired private PaymentService paymentService;

    @PostMapping("/process")
    public Payment makePayment(@RequestBody Payment payment) { 
        return paymentService.makePayment(payment); // [cite: 86]
    }
}