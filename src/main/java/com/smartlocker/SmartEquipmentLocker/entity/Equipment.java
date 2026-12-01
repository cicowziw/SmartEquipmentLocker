// lokasi package entity untuk model data peralatan loker
package com.smartlocker.SmartEquipmentLocker.entity;

// import anotasi dan fitur jpa/jakarta persistence untuk pemetaan tabel database
import jakarta.persistence.*;

// menandakan kelas ini sebagai entity jpa yang dipetakan ke tabel database
@Entity
// menentukan nama tabel di database mysql yaitu equipment
@Table(name = "equipment")
public class Equipment {

	// menandakan kolom ini sebagai primary key tabel
	@Id
	// mengatur nilai id agar otomatis bertambah (auto increment) di database
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// memetakan properti namaAlat ke kolom nama_alat
	@Column(name = "nama_alat")
	private String namaAlat;

	// memetakan properti kategori ke kolom kategori
	@Column(name = "kategori")
	private String kategori;

	// memetakan properti deskripsi ke kolom deskripsi
	@Column(name = "deskripsi")
	private String deskripsi;

	// memetakan properti lockerNumber ke kolom locker_number (nomor loker)
	@Column(name = "locker_number")
	private int lockerNumber;

	// memetakan properti status ke kolom status ketersediaan/peminjaman alat
	@Column(name = "status")
	private String status;

	// memetakan langsung ke kolom rfid_tag di tabel equipment
	@Column(name = "rfid_tag")
	private String rfidTag;

	// mengambil nilai id peralatan
	public Long getId() {
		return id;
	}

	// mengisi atau mengubah nilai id peralatan
	public void setId(Long id) {
		this.id = id;
	}

	// mengambil nilai nama alat
	public String getNamaAlat() {
		return namaAlat;
	}

	// mengisi atau mengubah nilai nama alat
	public void setNamaAlat(String namaAlat) {
		this.namaAlat = namaAlat;
	}

	// mengambil nilai kategori alat
	public String getKategori() {
		return kategori;
	}

	// mengisi atau mengubah nilai kategori alat
	public void setKategori(String kategori) {
		this.kategori = kategori;
	}

	// mengambil nilai deskripsi alat
	public String getDeskripsi() {
		return deskripsi;
	}

	// mengisi atau mengubah nilai deskripsi alat
	public void setDeskripsi(String deskripsi) {
		this.deskripsi = deskripsi;
	}

	// mengambil nomor loker tempat alat disimpan
	public int getLockerNumber() {
		return lockerNumber;
	}

	// mengisi atau mengubah nomor loker tempat alat disimpan
	public void setLockerNumber(int lockerNumber) {
		this.lockerNumber = lockerNumber;
	}

	// mengambil status alat saat ini
	public String getStatus() {
		return status;
	}

	// mengisi atau mengubah status alat saat ini
	public void setStatus(String status) {
		this.status = status;
	}

	// mengambil nilai tag rfid alat
	public String getRfidTag() {
		return rfidTag;
	}

	// mengisi atau mengubah nilai tag rfid alat
	public void setRfidTag(String rfidTag) {
		this.rfidTag = rfidTag;
	}

	// getter cadangan agar pemanggilan getTagRfid() tetap mengarah ke rfidTag
	public String getTagRfid() {
		return rfidTag;
	}

	// setter cadangan agar pemanggilan setTagRfid() tetap mengisi rfidTag
	public void setTagRfid(String tagRfid) {
		this.rfidTag = tagRfid;
	}
}