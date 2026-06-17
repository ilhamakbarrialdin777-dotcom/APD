package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiManager
import com.example.data.model.ApdInventory
import com.example.data.model.ApdRequest
import com.example.data.model.AuditLog
import com.example.data.repository.ApdRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ApdViewModel(private val repository: ApdRepository) : ViewModel() {

    // Roles: "Worker", "Supervisor", "Store", "HSE", "Management"
    private val _currentUserRole = MutableStateFlow("HSE") // Initial state: HSE Ilham Akbar Rialdin
    val currentUserRole: StateFlow<String> = _currentUserRole.asStateFlow()

    val inventory: StateFlow<List<ApdInventory>> = repository.allInventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val requests: StateFlow<List<ApdRequest>> = repository.allRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state feedback
    private val _notification = MutableStateFlow<String?>(null)
    val notification: StateFlow<String?> = _notification.asStateFlow()

    private val _showSuccessBar = MutableStateFlow<String?>(null)
    val showSuccessBar: StateFlow<String?> = _showSuccessBar.asStateFlow()

    // Gemini Compliance Analysis State
    private val _geminiAnalysis = MutableStateFlow("")
    val geminiAnalysis: StateFlow<String> = _geminiAnalysis.asStateFlow()

    private val _isLoadingAnalysis = MutableStateFlow(false)
    val isLoadingAnalysis: StateFlow<Boolean> = _isLoadingAnalysis.asStateFlow()

    fun switchRole(newRole: String) {
        _currentUserRole.value = newRole
        viewModelScope.launch {
            repository.insertAuditLog(
                username = getRoleUser(newRole),
                role = newRole,
                action = "Ganti Akses Sistem",
                details = "User beralih kewenangan masuk sebagai level $newRole."
            )
        }
    }

    private fun getRoleUser(role: String): String {
        return when (role) {
            "Worker" -> "Ahmad Rifai Pekerja"
            "Supervisor" -> "Iwan Setiawan Pengawas"
            "Store" -> "Hasan Warehouse"
            "HSE" -> "Ilham Akbar Rialdin"
            "Management" -> "Direksi WPA"
            else -> "Safety Operator"
        }
    }

    fun dismissNotification() {
        _notification.value = null
    }

    fun dismissSuccess() {
        _showSuccessBar.value = null
    }

    /**
     * Rules constraint: Prevent new PPE is older PPE of the same category hasn't been verified/returned.
     */
    fun checkUnreturnedAndSubmit(
        workerName: String,
        workerId: String,
        department: String,
        contractor: String,
        locationField: String,
        pydType: String,
        condition: String,
        riskLevel: String,
        description: String,
        temporaryAction: String,
        recommendation: String,
        photoUrl: String,
        supervisorName: String,
        digitalSignature: String,
        isNewRequest: Boolean
    ) {
        viewModelScope.launch {
            // If they are requesting a NEW item, let's check if they have unreturned PPE of that type
            if (isNewRequest) {
                val existingUnreturned = repository.checkHasUnreturnedApd(workerId, pydType)
                if (existingUnreturned != null) {
                    // BLOCK! Present warning
                    _notification.value = "APD sebelumnya belum dikembalikan ke store, pengeluaran APD baru tidak dapat diproses."
                    repository.insertAuditLog(
                        username = workerName,
                        role = "Worker",
                        action = "Permintaan Ditolak Sistem",
                        details = "NIP $workerId mengajukan penukaran $pydType baru tetapi ditolak karena APD lama berpindah tangan atau belum teregistrasi kembali."
                    )
                    return@launch
                }
            }

            // Create unique auto numbering report ID
            val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
            val dateStr = sdf.format(Date())
            val randomNum = (1000..9999).random()
            val reportNum = "WPA-APD-$dateStr-$randomNum"

            // Save Request to DB
            val request = ApdRequest(
                reportNumber = reportNum,
                workerName = workerName,
                workerId = workerId,
                department = department,
                contractor = contractor,
                locationField = locationField,
                timestamp = System.currentTimeMillis(),
                pydType = pydType,
                barcode = "PENDING_SCAN", // To be filled by warehouse operator upon delivery
                condition = condition,
                riskLevel = riskLevel,
                description = description,
                temporaryAction = temporaryAction,
                recommendation = recommendation,
                photoUrl = if (photoUrl.isEmpty()) "placeholder_damage.png" else photoUrl,
                supervisorName = supervisorName,
                storeOfficerName = "Menunggu Verifikasi",
                digitalSignature = digitalSignature,
                status = if (isNewRequest) "PENDING_VERIFICATION" else "PENDING_RETURN",
                isNewRequest = isNewRequest,
                followUpStatus = "Open"
            )

            repository.insertRequest(request)
            
            repository.insertAuditLog(
                username = workerName,
                role = "Worker",
                action = "Mengajukan Penukaran APD",
                details = "Membuat formulir APD $pydType baru dengan nomor $reportNum."
            )

            _showSuccessBar.value = "Form pelaporan $reportNum berhasil diajukan! Silakan temui petugas Store untuk penyerahan fisik."
        }
    }

    /**
     * Storekeeper accepts, inspects, and validates the return of the client's old APD
     */
    fun verifyReturnedApd(
        requestId: Int,
        returnCondition: String,
        returnRating: String, // Baik, Rusak, Scrap, Hilang
        returnPhoto: String,
        storeOfficer: String
    ) {
        viewModelScope.launch {
            val req = repository.getRequestById(requestId) ?: return@launch
            
            val updated = req.copy(
                status = "RETURNED_AND_VERIFIED", // Release the block!
                returnTimestamp = System.currentTimeMillis(),
                returnCondition = returnCondition,
                returnPhotoUrl = if (returnPhoto.isEmpty()) "placeholder_return.png" else returnPhoto,
                returnStoreOfficer = storeOfficer,
                returnVerificationRating = returnRating,
                followUpStatus = "On-Progress"
            )

            repository.updateRequest(updated)

            repository.insertAuditLog(
                username = storeOfficer,
                role = "Store",
                action = "Verifikasi Retur APD",
                details = "Penerimaan fisik APD lama untuk lap: ${req.reportNumber}. Penilaian kondisi: $returnRating."
            )

            _showSuccessBar.value = "Fisik APD lama telah berhasil diverifikasi dan diregistrasi sebagai returned. Sekarang request APD baru siap mendapat approval pengeluaran."
        }
    }

    /**
     * Storekeeper approves the delivery of a brand-new high-quality APD unit, auto-deducting stock.
     */
    fun approveNewApdDelivery(
        requestId: Int,
        barcodeToAssign: String,
        storeOfficer: String
    ) {
        viewModelScope.launch {
            val req = repository.getRequestById(requestId) ?: return@launch
            
            // Fetch inventory item
            val item = repository.getInventoryByBarcode(barcodeToAssign)
            if (item == null) {
                _notification.value = "Item gudang dengan Barcode/QR $barcodeToAssign tidak terdaftar di sistem stok."
                return@launch
            }

            if (item.stock <= 0) {
                _notification.value = "Stok Kritis! Maaf tipe APD ${item.name} habis di rak. Silakan lakukan restock di Warehouse."
                return@launch
            }

            // Deduct stock
            val newStock = item.stock - 1
            repository.updateStock(barcodeToAssign, newStock)

            // Complete the Request
            val updated = req.copy(
                status = "COMPLETED",
                barcode = barcodeToAssign,
                storeOfficerName = storeOfficer,
                followUpStatus = "Closed"
            )

            repository.updateRequest(updated)

            repository.insertAuditLog(
                username = storeOfficer,
                role = "Store",
                action = "Distribusi APD Baru",
                details = "Menyerahkan unit APD baru barcode $barcodeToAssign kepada ${req.workerName}. Stok berkurang menjadi $newStock."
            )

            _showSuccessBar.value = "Approval berhasil! APD dengan QR $barcodeToAssign telah diserah-terimakan. Laporan ditutup (Closed)."
        }
    }

    /**
     * Restock APD to real-time inventory
     */
    fun adjustStock(barcode: String, qtyToAdd: Int, storeOfficer: String) {
        viewModelScope.launch {
            val item = repository.getInventoryByBarcode(barcode) ?: return@launch
            val newStock = item.stock + qtyToAdd
            repository.updateStock(barcode, newStock)

            repository.insertAuditLog(
                username = storeOfficer,
                role = "Store",
                action = "Penyesuaian Stok Gudang",
                details = "Menambah stok APD $barcode (${item.name}) sebanyak +$qtyToAdd buah. Stok baru: $newStock."
            )

            _showSuccessBar.value = "Stok untuk item ${item.name} berhasil disesuaikan!"
        }
    }

    /**
     * HSE / Management triggers AI-engine to audit safety data
     */
    fun triggerAiAudit() {
        viewModelScope.launch {
            _isLoadingAnalysis.value = true
            val currentRequests = requests.value
            val analysisText = GeminiManager.analyzeHseReports(currentRequests)
            _geminiAnalysis.value = analysisText
            _isLoadingAnalysis.value = false

            repository.insertAuditLog(
                username = "Ilham Akbar Rialdin",
                role = "HSE",
                action = "Analisis Kepatuhan AI",
                details = "Menjalankan diagnostik otomatis tren kerusakan APD melalui generator Gemini 3.5 AI."
            )
        }
    }
}

class ApdViewModelFactory(private val repository: ApdRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ApdViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ApdViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
