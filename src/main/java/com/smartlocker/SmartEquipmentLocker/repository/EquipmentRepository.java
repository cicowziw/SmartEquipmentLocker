package com.smartlocker.SmartEquipmentLocker.repository;

import com.smartlocker.SmartEquipmentLocker.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

// jembatan akses tabel equipment ke mysql
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
}