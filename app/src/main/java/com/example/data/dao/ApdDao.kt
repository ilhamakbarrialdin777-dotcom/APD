package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ApdInventory
import com.example.data.model.ApdRequest
import com.example.data.model.AuditLog
import kotlinx.coroutines.flow.Flow

@Dao
interface ApdDao {

    // --- Inventory ---
    @Query("SELECT * FROM apd_inventory")
    fun getAllInventory(): Flow<List<ApdInventory>>

    @Query("SELECT * FROM apd_inventory")
    suspend fun getAllInventoryList(): List<ApdInventory>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventory(inventory: List<ApdInventory>)

    @Query("UPDATE apd_inventory SET stock = :newStock WHERE barcode = :barcode")
    suspend fun updateStock(barcode: String, newStock: Int)

    @Query("SELECT * FROM apd_inventory WHERE barcode = :barcode LIMIT 1")
    suspend fun getInventoryByBarcode(barcode: String): ApdInventory?

    // --- Requests / Reports ---
    @Query("SELECT * FROM apd_requests ORDER BY timestamp DESC")
    fun getAllRequests(): Flow<List<ApdRequest>>

    @Query("SELECT * FROM apd_requests ORDER BY timestamp DESC")
    suspend fun getAllRequestsList(): List<ApdRequest>

    @Query("SELECT * FROM apd_requests WHERE id = :id LIMIT 1")
    suspend fun getRequestById(id: Int): ApdRequest?

    @Query("SELECT * FROM apd_requests WHERE workerId = :workerId AND pydType = :pydType ORDER BY timestamp DESC")
    suspend fun getRequestsByWorkerAndType(workerId: String, pydType: String): List<ApdRequest>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: ApdRequest): Long

    @Update
    suspend fun updateRequest(request: ApdRequest)

    // --- Audit Logs ---
    @Query("SELECT * FROM audit_log ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLog)
}
