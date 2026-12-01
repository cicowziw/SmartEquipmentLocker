package com.smartlocker.SmartEquipmentLocker.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

	// primary key otomatis bertambah
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// data profil dan login pengguna
	private String nama;

	@Column(unique = true)
	private String email;

	private String password;

	// role pengguna: MAHASISWA atau ADMIN
	private String role;

	// kode kartu rfid (boleh kosong dulu sebelum rfid disolder)
	@Column(unique = true)
	private String rfidUid;

	// constructor kosong wajib untuk jpa
	public User() {
	}

	// constructor untuk mengisi data awal
	public User(String nama, String email, String password, String role, String rfidUid) {
		this.nama = nama;
		this.email = email;
		this.password = password;
		this.role = role;
		this.rfidUid = rfidUid;
	}

	// getter dan setter
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getNama() { return nama; }
	public void setNama(String nama) { this.nama = nama; }

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }

	public String getRole() { return role; }
	public void setRole(String role) { this.role = role; }

	public String getRfidUid() { return rfidUid; }
	public void setRfidUid(String rfidUid) { this.rfidUid = rfidUid; }
}

