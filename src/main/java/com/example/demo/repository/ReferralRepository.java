package com.example.demo.repository;

import com.example.demo.model.Referral;
import com.example.demo.model.Referral.ReferralStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReferralRepository extends JpaRepository<Referral, Long> {
    List<Referral> findByPatientId(Long patientId);
}

