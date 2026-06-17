package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "apd_inventory")
data class ApdInventory(
    @PrimaryKey val barcode: String,
    val name: String,
    val type: String, // Helm, Safety Shoes, Safety Glasses, Sarung Tangan, Rompi Reflektif, Earplug, Respirator, Full Body Harness, Lainnya
    val stock: Int,
    val minStock: Int,
    val location: String
)

@Entity(tableName = "apd_requests")
data class ApdRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reportNumber: String, // WPA-APD-YYYYMMDD-XXXX
    val workerName: String,
    val workerId: String, // NIK
    val department: String,
    val contractor: String,
    val locationField: String, // Lokasi Kerja
    val timestamp: Long, // Tanggal & Jam otomatis
    val pydType: String, // Jenis APD (Helm, dll)
    val barcode: String, // Barcode APD baru
    val condition: String, // Baik, Rusak Ringan, Rusak Berat, Tidak Layak Pakai, Hilang, Masih Layak, Scrap
    val riskLevel: String, // Rendah, Sedang, Tinggi, Kritis
    val description: String, // Deskripsi Kerusakan
    val temporaryAction: String, // Tindakan Sementara
    val recommendation: String, // Rekomendasi perbaikan
    val photoUrl: String, // Foto APD
    val supervisorName: String,
    val storeOfficerName: String,
    val digitalSignature: String, // Base64 or Text representation
    val status: String, // "PENDING_RETURN", "PENDING_VERIFICATION", "RETURNED_AND_VERIFIED", "APPROVED_NEW", "REJECTED", "COMPLETED"
    val isNewRequest: Boolean,
    
    // Return Info (For returning old APD)
    val returnTimestamp: Long? = null,
    val returnCondition: String? = null, // Kondisi saat dikembalikan
    val returnPhotoUrl: String? = null,
    val returnStoreOfficer: String? = null,
    val returnVerificationRating: String? = null, // Penilaian kondisi APD lama: Baik, Rusak, Scrap, Hilang
    
    val followUpStatus: String = "Open" // Open, On-Progress, Closed
)

@Entity(tableName = "audit_log")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val username: String,
    val role: String, // Worker, Supervisor, Store, HSE, Management
    val action: String,
    val details: String
)
