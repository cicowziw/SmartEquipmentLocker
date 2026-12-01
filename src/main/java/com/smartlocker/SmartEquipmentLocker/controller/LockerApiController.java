package com.smartlocker.SmartEquipmentLocker.controller;

import com.smartlocker.SmartEquipmentLocker.service.LockerService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LockerApiController {

	private final LockerService lockerService;

	public LockerApiController(LockerService lockerService) {
		this.lockerService = lockerService;
	}

	// kirim perintah buka atau tolak ke esp32
	@GetMapping("/locker/command")
	public Map<String, Object> getLockerCommand() {
		return lockerService.ambilPerintahEsp32();
	}

	// terima konfirmasi dari esp32 saat pintu tertutup
	@PostMapping("/locker/confirm")
	public Map<String, String> confirmDoorLocked(@RequestBody(required = false) Map<String, Object> payload) {
		System.out.println("Konfirmasi dari ESP32: Pintu tertutup & terkunci -> " + payload);
		Map<String, String> res = new HashMap<>();
		res.put("status", "OK");
		return res;
	}

	// terima scan rfid dari esp32 (otomatis deteksi kartu mahasiswa atau tag alat)
	@PostMapping("/rfid/scan")
	public Map<String, Object> scanRfid(@RequestBody Map<String, Object> payload) {
		System.out.println("Scan RFID diterima: " + payload);
		String uid = String.valueOf(payload.getOrDefault("uid", payload.getOrDefault("rfidUid", ""))).trim();

		// cek apakah uid milik kartu mahasiswa untuk pengambilan alat
		Map<String, Object> hasilUser = lockerService.prosesScanRfid(uid);
		if ("APPROVED".equals(hasilUser.get("status"))) {
			return hasilUser;
		}

		// cek apakah uid milik tag alat untuk validasi pengembalian anti swap
		return lockerService.prosesPengembalianRfid(uid);
	}
}