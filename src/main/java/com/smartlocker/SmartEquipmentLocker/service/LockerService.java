package com.smartlocker.SmartEquipmentLocker.service;

import com.smartlocker.SmartEquipmentLocker.entity.Equipment;
import com.smartlocker.SmartEquipmentLocker.entity.Rental;
import com.smartlocker.SmartEquipmentLocker.entity.User;
import com.smartlocker.SmartEquipmentLocker.repository.EquipmentRepository;
import com.smartlocker.SmartEquipmentLocker.repository.RentalRepository;
import com.smartlocker.SmartEquipmentLocker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class LockerService {

	private final EquipmentRepository equipmentRepository;
	private final RentalRepository rentalRepository;
	private final UserRepository userRepository;

	// antrean perintah untuk esp32
	private int pendingLockerId = 0;
	private String pendingCommand = "NONE";

	public LockerService(EquipmentRepository equipmentRepository,
	                     RentalRepository rentalRepository,
	                     UserRepository userRepository) {
		this.equipmentRepository = equipmentRepository;
		this.rentalRepository = rentalRepository;
		this.userRepository = userRepository;
	}

	// ambil semua data peralatan dari database
	public List<Equipment> getAllEquipment() {
		return equipmentRepository.findAll();
	}

	// ambil semua riwayat peminjaman dari database
	public List<Rental> getAllRentals() {
		return rentalRepository.findAll();
	}

	// cek status antrean perintah esp32 untuk dashboard admin
	public String getStatusAntrean() {
		if ("NONE".equals(pendingCommand)) {
			return "NONE (Menunggu perintah)";
		}
		if ("DENIED".equals(pendingCommand)) {
			return "DENIED (Sinyal ditolak dikirim ke ESP32)";
		}
		return pendingCommand + " -> Locker 0" + pendingLockerId;
	}

	// cari nama mahasiswa yang sedang meminjam alat di loker tertentu
	public String getPeminjamAktif(int lockerNumber) {
		List<Rental> semuaPinjam = rentalRepository.findAll();
		String peminjam = "-";
		for (Rental r : semuaPinjam) {
			if (r.getEquipment() != null && r.getEquipment().getLockerNumber() == lockerNumber
					&& "APPROVED".equals(r.getStatus())
					&& r.getUser() != null) {
				peminjam = r.getUser().getNama();
			}
		}
		return peminjam;
	}

	// ajukan peminjaman berdasarkan user yang sedang login
	public void ajukanPeminjaman(Long userId, Long equipmentId, String keperluan) {
		Equipment alat = equipmentRepository.findById(equipmentId).orElseThrow();
		User mahasiswa = userRepository.findById(userId).orElseThrow();

		Rental rental = new Rental();
		rental.setUser(mahasiswa);
		rental.setEquipment(alat);
		rental.setKeperluan(keperluan);
		rental.setStatus("PENDING");
		rentalRepository.save(rental);
	}

	// ajukan peminjaman versi lama (cadangan)
	public void ajukanPeminjaman(Long equipmentId, String keperluan) {
		Equipment alat = equipmentRepository.findById(equipmentId).orElseThrow();
		User mahasiswa = userRepository.findAll().stream().findFirst().orElseThrow();

		Rental rental = new Rental();
		rental.setUser(mahasiswa);
		rental.setEquipment(alat);
		rental.setKeperluan(keperluan);
		rental.setStatus("PENDING");
		rentalRepository.save(rental);
	}

	// admin menyetujui peminjaman
	public void accPeminjaman(Long rentalId) {
		Rental rental = rentalRepository.findById(rentalId).orElseThrow();
		rental.setStatus("APPROVED");
		rentalRepository.save(rental);

		Equipment alat = rental.getEquipment();
		alat.setStatus("DIPINJAM");
		equipmentRepository.save(alat);

		setPerintahBukaLocker(alat.getLockerNumber());
	}

	// admin menolak peminjaman
	public void tolakPeminjaman(Long rentalId) {
		Rental rental = rentalRepository.findById(rentalId).orElseThrow();
		rental.setStatus("DENIED");
		rentalRepository.save(rental);

		this.pendingLockerId = 0;
		this.pendingCommand = "DENIED";
	}

	// admin mengembalikan status alat menjadi tersedia
	public void kembalikanAlat(Long rentalId) {
		Rental rental = rentalRepository.findById(rentalId).orElseThrow();
		rental.setStatus("RETURNED");
		rentalRepository.save(rental);

		Equipment alat = rental.getEquipment();
		if (alat != null) {
			alat.setStatus("TERSEDIA");
			equipmentRepository.save(alat);
		}
	}

	// kirim perintah buka loker ke esp32
	public void setPerintahBukaLocker(int lockerNumber) {
		this.pendingLockerId = lockerNumber;
		this.pendingCommand = "APPROVED";
	}

	// endpoint yang dibaca esp32 tiap 2 detik lalu di-reset ke NONE
	public synchronized Map<String, Object> ambilPerintahEsp32() {
		Map<String, Object> response = new HashMap<>();
		response.put("lockerId", pendingLockerId);
		response.put("command", pendingCommand);

		this.pendingLockerId = 0;
		this.pendingCommand = "NONE";

		return response;
	}

	// validasi kartu rfid mahasiswa saat tap di esp32
	public Map<String, Object> prosesScanRfid(String uid) {
		Map<String, Object> response = new HashMap<>();
		if (uid == null || uid.isBlank()) {
			response.put("status", "DENIED");
			response.put("lockerId", 0);
			response.put("message", "UID kartu kosong");
			return response;
		}

		String cleanUid = uid.trim();
		Optional<User> userOpt = userRepository.findAll().stream()
				.filter(u -> u.getRfidUid() != null && cleanUid.equalsIgnoreCase(u.getRfidUid().trim()))
				.findFirst();

		if (userOpt.isPresent()) {
			User user = userOpt.get();
			List<Rental> semuaPinjam = rentalRepository.findAll();

			for (Rental r : semuaPinjam) {
				if (r.getUser() != null && r.getUser().getId().equals(user.getId())
						&& "APPROVED".equals(r.getStatus())
						&& r.getEquipment() != null) {
					int lockerNum = r.getEquipment().getLockerNumber();
					response.put("status", "APPROVED");
					response.put("lockerId", lockerNum);
					response.put("message", "Akses diterima untuk " + user.getNama());
					return response;
				}
			}

			response.put("status", "DENIED");
			response.put("lockerId", 0);
			response.put("message", "Kartu milik " + user.getNama() + " belum memiliki peminjaman yang di-ACC");
			return response;
		}

		response.put("status", "DENIED");
		response.put("lockerId", 0);
		response.put("message", "Kartu tidak terdaftar");
		return response;
	}

	// validasi tag rfid alat di kolom rfid_tag (atau tag_rfid) untuk pengembalian
	public Map<String, Object> prosesPengembalianRfid(String uid) {
		Map<String, Object> response = new HashMap<>();
		if (uid == null || uid.isBlank()) {
			response.put("status", "DENIED");
			response.put("lockerId", 0);
			response.put("message", "UID tag alat kosong");
			return response;
		}

		String cleanUid = uid.trim();
		List<Equipment> semuaAlat = equipmentRepository.findAll();

		for (Equipment alat : semuaAlat) {
			String dbRfidTag = alat.getRfidTag() != null ? alat.getRfidTag().trim() : "";
			String dbTagRfid = alat.getTagRfid() != null ? alat.getTagRfid().trim() : "";

			boolean cocok = (!dbRfidTag.isEmpty() && cleanUid.equalsIgnoreCase(dbRfidTag))
					|| (!dbTagRfid.isEmpty() && cleanUid.equalsIgnoreCase(dbTagRfid));

			if (cocok) {
				alat.setStatus("TERSEDIA");
				equipmentRepository.save(alat);

				// ubah status rental aktif terkait alat ini menjadi RETURNED jika ada
				List<Rental> semuaPinjam = rentalRepository.findAll();
				for (Rental r : semuaPinjam) {
					if (r.getEquipment() != null && r.getEquipment().getId().equals(alat.getId())
							&& "APPROVED".equals(r.getStatus())) {
						r.setStatus("RETURNED");
						rentalRepository.save(r);
					}
				}

				response.put("status", "APPROVED");
				response.put("lockerId", alat.getLockerNumber());
				response.put("message", "Pengembalian diterima: " + alat.getNamaAlat());
				return response;
			}
		}

		response.put("status", "DENIED");
		response.put("lockerId", 0);
		response.put("message", "UID tidak dikenali sebagai kartu user maupun tag alat");
		return response;
	}
}