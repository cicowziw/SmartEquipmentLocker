package com.smartlocker.SmartEquipmentLocker.repository;

import com.smartlocker.SmartEquipmentLocker.entity.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// jembatan akses tabel rentals ke mysql
public interface RentalRepository extends JpaRepository<Rental, Long> {
	List<Rental> findByStatus(String status);
}