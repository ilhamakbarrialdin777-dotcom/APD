package com.example.data.database

import com.example.data.model.ApdInventory
import com.example.data.model.ApdRequest
import com.example.data.model.AuditLog
import com.example.data.repository.ApdRepository

object DatabaseSeeder {

    suspend fun seedDatabase(repository: ApdRepository) {
        val currentInventory = repository.getAllInventoryList()
        if (currentInventory.isNotEmpty()) {
            return // Skip if already seeded
        }

        // --- Seed Inventory ---
        val sampleInventory = listOf(
            ApdInventory("WPA-HELM-001", "Helm Safety Yellow Standard", "Helm", 42, 10, "Gudang Utama - Rak A"),
            ApdInventory("WPA-SHOE-001", "Safety Shoes Steel Toe K3", "Safety Shoes", 25, 5, "Gudang Utama - Rak B"),
            ApdInventory("WPA-GLAS-001", "Kacamata Safety Anti Fog", "Safety Glasses", 15, 5, "Gudang Utama - Rak C"),
            ApdInventory("WPA-GLOV-001", "Sarung Tangan Kulit Las", "Sarung Tangan", 3, 10, "Gudang Safety - Rak A"), // Critical stock
            ApdInventory("WPA-VEST-001", "Rompi Reflektif Orange High-Vis", "Rompi reflektif", 50, 15, "Gudang Utama - Rak D"),
            ApdInventory("WPA-EARP-001", "Earplug Silicon Corded", "Earplug", 8, 15, "Gudang Safety - Rak B"), // Critical stock
            ApdInventory("WPA-RESP-001", "Respirator Single Filter 3M", "Respirator", 12, 4, "Gudang Safety - Rak C"),
            ApdInventory("WPA-HARN-001", "Full Body Harness Double Lanyard", "Full Body Harness", 2, 5, "Gudang Safety - Rak D"), // Critical stock
            ApdInventory("WPA-OTHR-001", "Face Shield Pelindung Las", "APD lainnya", 4, 3, "Gudang Safety - Rak D")
        )
        repository.insertInventory(sampleInventory)

        // Time calculations
        val now = System.currentTimeMillis()
        val oneDayAgo = now - 24 * 60 * 60 * 1000
        val twoDaysAgo = now - 48 * 60 * 60 * 1000
        val threeHoursAgo = now - 3 * 60 * 60 * 1000

        // --- Seed Sample Requests ---
        val sampleRequests = listOf(
            ApdRequest(
                reportNumber = "WPA-APD-2026-0001",
                workerName = "Nugroho Prasetyo",
                workerId = "NIK-450",
                department = "Produksi (Pit)",
                contractor = "PT. Pamapersada",
                locationField = "Pit Charlie - Tambang Utara",
                timestamp = twoDaysAgo,
                pydType = "Helm",
                barcode = "WPA-HELM-001",
                condition = "Rusak Ringan",
                riskLevel = "Sedang",
                description = "Tali dagu helm kendor dan suspensi dalam sobek sedikit.",
                temporaryAction = "Mengencangkan tali seadanya.",
                recommendation = "Ganti unit helm baru demi keselamatan optimal.",
                photoUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f", // Placeholder indicator
                supervisorName = "Budi Hartono",
                storeOfficerName = "Hasan Warehouse",
                digitalSignature = "Nugroho_P_Signed",
                status = "COMPLETED", // Completed request - they have unreturned Helm!
                isNewRequest = true,
                followUpStatus = "Closed"
            ),
            ApdRequest(
                reportNumber = "WPA-APD-2026-0002",
                workerName = "Ahmad Rifai",
                workerId = "NIK-121",
                department = "Maintenance (Workshop)",
                contractor = "PT. Watu Perkasa Abadi",
                locationField = "Workshop Utama - KM 12",
                timestamp = oneDayAgo,
                pydType = "Safety Shoes",
                barcode = "WPA-SHOE-001",
                condition = "Rusak Berat",
                riskLevel = "Tinggi",
                description = "Pelat besi ujung sepatu menembus kulit luar, sol bawah lepas.",
                temporaryAction = "Diikat dengan karet pengikat ban.",
                recommendation = "Ganti segera, berpotensi mencederai jari kaki.",
                photoUrl = "https://images.unsplash.com/photo-1549298916-b41d501d3772",
                supervisorName = "Iwan Setiawan",
                storeOfficerName = "Hasan Warehouse",
                digitalSignature = "Ahmad_R_Signed",
                status = "RETURNED_AND_VERIFIED", // Returned & Verified - Ready to request new!
                isNewRequest = false,
                returnTimestamp = oneDayAgo + 2 * 60 * 60 * 1000,
                returnCondition = "Rusak Berat",
                returnPhotoUrl = "placeholder_returned.png",
                returnStoreOfficer = "Hasan Warehouse",
                returnVerificationRating = "Scrap",
                followUpStatus = "Closed"
            ),
            ApdRequest(
                reportNumber = "WPA-APD-2026-0003",
                workerName = "Ahmad Sihab",
                workerId = "NIK-332",
                department = "Logistik & Hauling",
                contractor = "PT. Watu Perkasa Abadi",
                locationField = "Port Coal Jetty B",
                timestamp = threeHoursAgo,
                pydType = "Full Body Harness",
                barcode = "WPA-HARN-001",
                condition = "Tidak Layak Pakai",
                riskLevel = "Kritis",
                description = "Strap pengikat paha sobek sebagian setelah terkena gesekan tajam.",
                temporaryAction = "Membatasi pekerjaan di ketinggian.",
                recommendation = "Scrap segera bejana pengikat, sangat membahayakan nyawa.",
                photoUrl = "placeholder_harness.png",
                supervisorName = "Suryo Utomo",
                storeOfficerName = "Waiting Officer",
                digitalSignature = "A_Sihab_Signed",
                status = "PENDING_VERIFICATION", // Worker requested, waiting for Store to verify returned APD.
                isNewRequest = true,
                followUpStatus = "On-Progress"
            )
        )

        for (req in sampleRequests) {
            repository.insertRequest(req)
        }

        // --- Seed Audit Trail ---
        repository.insertAuditLog("SYSTEM", "SYSTEM", "Database Initialized", "Inisialisasi data master stok APD dan sampel pelaporan.")
        repository.insertAuditLog("Hasan Warehouse", "Store", "Verifikasi Pengembalian APD", "Memverifikasi pengembalian Safety Shoes NIK-121 (Ahmad Rifai).")
        repository.insertAuditLog("Ilham Akbar Rialdin", "HSE", "Audit Kepatuhan Mingguan", "Mengevaluasi tren kerusakan APD kritis di area tambang dan meluncurkan kampanye K3.")
    }
}
