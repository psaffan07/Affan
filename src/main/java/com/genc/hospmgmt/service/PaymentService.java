package com.genc.hospmgmt.service;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.genc.hospmgmt.entity.Payment;
//import com.genc.hospmgmt.repository.BillRepository;
import com.genc.hospmgmt.repository.PaymentRepository;

@Service
public class PaymentService {
    @Autowired private PaymentRepository paymentRepository;
//    @Autowired private BillRepository billRepository;

    public Payment makePayment(Payment payment) {
        // Business logic to process payment and update bill status [cite: 92]
        payment.setPaymentDate(LocalDate.now());
        return paymentRepository.save(payment);
    }
}