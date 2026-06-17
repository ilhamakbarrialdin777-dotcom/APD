package com.example.data.repository

import com.example.data.dao.ApdDao
import com.example.data.model.ApdInventory
import com.example.data.model.ApdRequest
import com.example.data.model.AuditLog
import kotlinx.coroutines.flow.Flow

class ApdRepository(private val apdDao: ApdDao) {

    val allInventory: Flow<List<ApdInventory>> = apdDao.getAllInventory()
    val allRequests: Flow<List<ApdRequest>> = apdDao.getAllRequests()
    val allAuditLogs: Flow<List<AuditLog>> = apdDao.getAllAuditLogs()

    suspend fun getInventoryByBarcode(barcode: String): ApdInventory? {
        return apdDao.getInventoryByBarcode(barcode)
    }

    suspend fun getAllInventoryList(): List<ApdInventory> {
        return apdDao.getAllInventoryList()
    }

    suspend fun getRequestById(id: Int): ApdRequest? {
        return apdDao.getRequestById(id)
    }

    suspend fun getAllRequestsList(): List<ApdRequest> {
        return apdDao.getAllRequestsList()
    }

    /**
     * Checks if the worker has an unreturned/unverified APD of a specific type.
     * Returns the unreturned ApdRequest if found, null otherwise.
     */
    suspend fun checkHasUnreturnedApd(workerId: String, pydType: String): ApdRequest? {
        val requests = apdDao.getRequestsByWorkerAndType(workerId, pydType)
        // Find any active request that was approved/assigned or waiting for return/verification
        // and has not been marked as returned and verified.
        return requests.firstOrNull { req ->
            val hasNotReturned = (req.status == "PENDING_RETURN" || 
                                  req.status == "APPROVED_NEW" || 
                                  req.status == "COMPLETED" || 
                                  req.status == "PENDING_VERIFICATION") && 
                                 req.returnTimestamp == null
            hasNotReturned
        }
    }

    suspend fun insertRequest(request: ApdRequest): Long {
        return apdDao.insertRequest(request)
    }

    suspend fun updateRequest(request: ApdRequest) {
        apdDao.updateRequest(request)
    }

    suspend fun updateStock(barcode: String, newStock: Int) {
        apdDao.updateStock(barcode, newStock)
    }

    suspend fun insertInventory(inventory: List<ApdInventory>) {
        apdDao.insertInventory(inventory)
    }

    suspend fun insertAuditLog(username: String, role: String, action: String, details: String) {
        val log = AuditLog(
            timestamp = System.currentTimeMillis(),
            username = username,
            role = role,
            action = action,
            details = details
        )
        apdDao.insertAuditLog(log)
    }
}
