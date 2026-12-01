package com.smartlocker.SmartEquipmentLocker.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "rentals")
public class Rental {

	// primary key transaksi peminjaman
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// relasi ke mahasiswa yang meminjam
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	// relasi ke alat yang dipinjam
	@ManyToOne
	@JoinColumn(name = "equipment_id")
	private Equipment equipment;

	// detail jadwal dan keperluan
	private LocalDate tanggalPinjam;
	private LocalDate tanggalKembali;
	private String keperluan;

	// status: PENDING, APPROVED, REJECTED, RENTED, RETURNED
	private String status;

	// constructor kosong wajib untuk jpa
	public Rental() {
	}

	// constructor lengkap
	public Rental(User user, Equipment equipment, LocalDate tanggalPinjam, LocalDate tanggalKembali, String keperluan, String status) {
		this.user = user;
		this.equipment = equipment;
		this.tanggalPinjam = tanggalPinjam;
		this.tanggalKembali = tanggalKembali;
		this.keperluan = keperluan;
		this.status = status;
	}

	// getter dan setter
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public User getUser() { return user; }
	public void setUser(User user) { this.user = user; }

	public Equipment getEquipment() { return equipment; }
	public void setEquipment(Equipment equipment) { this.equipment = equipment; }

	public LocalDate getTanggalPinjam() { return tanggalPinjam; }
	public void setTanggalPinjam(LocalDate tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }

	public LocalDate getTanggalKembali() { return tanggalKembali; }
	public void setTanggalKembali(LocalDate tanggalKembali) { this.tanggalKembali = tanggalKembali; }

	public String getKeperluan() { return keperluan; }
	public void setKeperluan(String keperluan) { this.keperluan = keperluan; }

	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
}