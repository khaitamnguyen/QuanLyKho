package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.DonBan;

public interface DonBanRepository extends JpaRepository<DonBan, String> {

}
