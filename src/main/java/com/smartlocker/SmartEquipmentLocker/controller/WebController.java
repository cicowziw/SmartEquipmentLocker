package com.smartlocker.SmartEquipmentLocker.controller;

import com.smartlocker.SmartEquipmentLocker.entity.Equipment;
import com.smartlocker.SmartEquipmentLocker.entity.User;
import com.smartlocker.SmartEquipmentLocker.repository.UserRepository;
import com.smartlocker.SmartEquipmentLocker.service.LockerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class WebController {

	private final LockerService lockerService;
	private final UserRepository userRepository;
	// Menyimpan nama pengguna aktif untuk ditampilkan di dashboard saat pengujian
	private String namaUserAktif = "Mahasiswa 1";

	public WebController(LockerService lockerService, UserRepository userRepository) {
		this.lockerService = lockerService;
		this.userRepository = userRepository;
	}

	@GetMapping("/")
	public String halamanUtamaLogin() {
		return "login";
	}

	@GetMapping("/login")
	public String halamanLogin() {
		return "login";
	}

	// Mengecek email dan password ke tabel users di database MySQL
	@PostMapping("/login")
	public String prosesLogin(@RequestParam String email,
	                          @RequestParam String password,
	                          Model model) {
		Optional<User> userOpt = userRepository.findAll().stream()
				.filter(u -> email.trim().equalsIgnoreCase(u.getEmail()) && password.equals(u.getPassword()))
				.findFirst();

		if (userOpt.isEmpty()) {
			model.addAttribute("errorPesan", "Email atau password tidak sesuai.");
			return "login";
		}

		User user = userOpt.get();
		this.namaUserAktif = user.getNama();

		if ("ADMIN".equalsIgnoreCase(user.getRole())) {
			return "redirect:/admin";
		}
		return "redirect:/dashboard";
	}

	@GetMapping("/dashboard")
	public String dashboardMahasiswa(Model model) {
		model.addAttribute("namaUser", namaUserAktif);
		long jumlahAktif = lockerService.getAllRentals().stream()
				.filter(r -> "APPROVED".equals(r.getStatus()))
				.count();
		model.addAttribute("jumlahAktif", jumlahAktif);
		return "home";
	}

	@GetMapping("/equipment")
	public String daftarPeralatan(Model model) {
		model.addAttribute("daftarAlat", lockerService.getAllEquipment());
		return "equipment-list";
	}

	@GetMapping("/equipment/detail/{id}")
	public String detailPeralatan(@PathVariable Long id, Model model) {
		Equipment alatDipilih = lockerService.getAllEquipment().stream()
				.filter(e -> e.getId().equals(id))
				.findFirst()
				.orElse(null);

		if (alatDipilih == null) {
			return "redirect:/equipment";
		}

		model.addAttribute("alat", alatDipilih);
		return "equipment-detail";
	}

	@GetMapping("/booking")
	public String formBooking(@RequestParam(required = false) Long equipmentId, Model model) {
		model.addAttribute("daftarAlat", lockerService.getAllEquipment());
		model.addAttribute("selectedEquipmentId", equipmentId);
		return "booking";
	}

	// Menyimpan pengajuan peminjaman hanya berdasarkan alat dan keperluan
	@PostMapping("/booking")
	public String simpanBooking(@RequestParam Long equipmentId,
	                            @RequestParam String keperluan) {
		lockerService.ajukanPeminjaman(equipmentId, keperluan);
		return "redirect:/my-rentals";
	}

	@GetMapping("/my-rentals")
	public String peminjamanSaya(Model model) {
		model.addAttribute("daftarPinjam", lockerService.getAllRentals());
		return "my-rentals";
	}

	@GetMapping("/history")
	public String riwayatPenggunaan(Model model) {
		model.addAttribute("daftarRiwayat", lockerService.getAllRentals());
		return "history";
	}

	@GetMapping("/legacy-pinjam")
	public String halamanMahasiswaLama(Model model) {
		model.addAttribute("daftarAlat", lockerService.getAllEquipment());
		model.addAttribute("daftarPinjam", lockerService.getAllRentals());
		return "mahasiswa-pinjam";
	}

	@PostMapping("/pinjam")
	public String prosesPinjam(@RequestParam Long equipmentId, @RequestParam String keperluan) {
		lockerService.ajukanPeminjaman(equipmentId, keperluan);
		return "redirect:/my-rentals";
	}

	@GetMapping("/admin")
	public String halamanAdmin(Model model) {
		model.addAttribute("statusAntrean", lockerService.getStatusAntrean());
		model.addAttribute("daftarPinjam", lockerService.getAllRentals());
		model.addAttribute("daftarAlat", lockerService.getAllEquipment());
		model.addAttribute("peminjamLocker1", lockerService.getPeminjamAktif(1));
		model.addAttribute("peminjamLocker2", lockerService.getPeminjamAktif(2));
		return "admin";
	}

	@PostMapping("/admin/unlock/{lockerNumber}")
	public String remoteUnlock(@PathVariable int lockerNumber) {
		lockerService.setPerintahBukaLocker(lockerNumber);
		return "redirect:/admin";
	}

	@PostMapping("/admin/acc/{id}")
	public String accPinjam(@PathVariable Long id) {
		lockerService.accPeminjaman(id);                                                
		return "redirect:/admin";
	}

	@PostMapping("/admin/tolak/{id}")
	public String tolakPinjam(@PathVariable Long id) {
		lockerService.tolakPeminjaman(id);
		return "redirect:/admin";
	}

	@PostMapping("/admin/return/{id}")
	public String kembalikanAlat(@PathVariable Long id) {
		lockerService.kembalikanAlat(id);
		return "redirect:/admin";
	}
}