package com.smartlocker.SmartEquipmentLocker.repository;

import com.smartlocker.SmartEquipmentLocker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
	// mencari user berdasarkan kartu rfid
	Optional<User> findByRfidUid(String rfidUid);

	// mencari user berdasarkan email, password, dan role untuk proses login
	Optional<User> findByEmailAndPasswordAndRole(String email, String password, String role);
}