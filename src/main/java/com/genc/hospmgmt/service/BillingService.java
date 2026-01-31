package com.genc.hospmgmt.service;

import java.util.List;

//import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.genc.hospmgmt.entity.Bill;
import com.genc.hospmgmt.entity.BillStatus;
import com.genc.hospmgmt.entity.Patient;
//import com.genc.hospmgmt.entity.Patient;
import com.genc.hospmgmt.repository.BillRepository;

@Service
public class BillingService {
    @Autowired private BillRepository billRepository;

    public Bill generateBill(Bill bill) { 
        bill.setStatus(BillStatus.PAID); // [cite: 90, 100]
        return billRepository.save(bill); 
    }
    
    public Bill getBillDetails(Integer billId) { 
        return billRepository.findById(billId).orElse(null); // [cite: 84]
    }
//    public List<Bill> getPatientBills(Patient patientId) {
//        return billRepository.findByPatientId(patientId);
//    }
    public List<Bill> getBillsByPatientId(Patient patientId) {
        return billRepository.findByPatient(patientId);
    }
    public Bill getBillById(Integer id) {
        return billRepository.findById(id).orElse(null);
    }
 
   
}