// File: com.genc.hospmgmt.service.AdminService.java

package com.genc.hospmgmt.service;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.genc.hospmgmt.entity.Admin;
import com.genc.hospmgmt.repository.AdminRepository;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    public Optional<Admin> findByEmail(String email) {
        return adminRepository.findByEmail(email);
    }
}