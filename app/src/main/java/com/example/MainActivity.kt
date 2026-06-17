package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ApdInventory
import com.example.data.model.ApdRequest
import com.example.data.model.AuditLog
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SafetyYellow
import com.example.ui.theme.SteelGrey
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.LightIndustrial
import com.example.ui.theme.CementWhite
import com.example.ui.theme.SlateDim
import com.example.ui.theme.RiskLow
import com.example.ui.theme.RiskMedium
import com.example.ui.theme.RiskHigh
import com.example.ui.theme.RiskCritical
import com.example.ui.viewmodel.ApdViewModel
import com.example.ui.viewmodel.ApdViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as HseApplication
        val repository = app.repository

        setContent {
            MyApplicationTheme {
                val viewModel: ApdViewModel = viewModel(
                    factory = ApdViewModelFactory(repository)
                )

                val context = LocalContext.current
                val notificationState by viewModel.notification.collectAsStateWithLifecycle()
                val successState by viewModel.showSuccessBar.collectAsStateWithLifecycle()

                // Display dynamic alerts
                LaunchedEffect(notificationState) {
                    notificationState?.let {
                        Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                        viewModel.dismissNotification()
                    }
                }

                LaunchedEffect(successState) {
                    successState?.let {
                        Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                        viewModel.dismissSuccess()
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppContent(viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: ApdViewModel) {
    val currentRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val requests by viewModel.requests.collectAsStateWithLifecycle()
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("dashboard") }

    Scaffold(
        topBar = {
            Column {
                // Header PT Watu Perkasa Abadi & User Account Status
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DeepCarbon,
                        titleContentColor = SafetyYellow
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WpaLogo(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "PT. WATU PERKASA ABADI",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Portal HSE K3 Digital • Koordinator: Ilham Akbar Rialdin",
                                    fontSize = 10.sp,
                                    color = SlateDim,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    },
                    actions = {
                        // Indicators for role
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SafetyYellow)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = currentRole.uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                )

                // Role Selector Strip at Top
                Surface(
                    color = SteelGrey,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)) {
                        Text(
                            text = "Level Akses Sistem (Pilih untuk Simulasi Alur Kerja):",
                            fontSize = 11.sp,
                            color = SlateDim,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val roles = listOf("Worker", "Supervisor", "Store", "HSE", "Management")
                            roles.forEach { role ->
                                val isSelected = currentRole == role
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) SafetyYellow else LightIndustrial)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) Color.White else Color.Transparent,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable {
                                            viewModel.switchRole(role)
                                            // Auto adjust active tab for the role experience
                                            activeTab = when (role) {
                                                "Worker" -> "permohonan"
                                                "Store" -> "stok"
                                                "HSE" -> "hse"
                                                else -> "dashboard"
                                            }
                                        }
                                        .padding(vertical = 8.dp)
                                        .testTag("role_chip_$role"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (role) {
                                            "Worker" -> "Pekerja"
                                            "Supervisor" -> "Pengawas"
                                            "Store" -> "Gudang"
                                            "HSE" -> "HSE"
                                            "Management" -> "Direksi"
                                            else -> role
                                        },
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else CementWhite,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Context sensitive bottom navigation or general
            NavigationBar(
                containerColor = SteelGrey,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == "dashboard",
                    label = { Text("Dashboard K3", fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    onClick = { activeTab = "dashboard" },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = SafetyYellow,
                        indicatorColor = SafetyYellow,
                        unselectedIconColor = SlateDim,
                        unselectedTextColor = SlateDim
                    )
                )

                // Worker Submit / Report tab
                NavigationBarItem(
                    selected = activeTab == "permohonan",
                    label = { Text("Lapor & Request", fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = "Lapor") },
                    onClick = { activeTab = "permohonan" },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = SafetyYellow,
                        indicatorColor = SafetyYellow,
                        unselectedIconColor = SlateDim,
                        unselectedTextColor = SlateDim
                    )
                )

                // Store keeper tab
                if (currentRole == "Store" || currentRole == "HSE" || currentRole == "Management") {
                    NavigationBarItem(
                        selected = activeTab == "stok",
                        label = { Text("Gudang APD", fontSize = 11.sp) },
                        icon = { Icon(Icons.Default.Storage, contentDescription = "Gudang") },
                        onClick = { activeTab = "stok" },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = SafetyYellow,
                            indicatorColor = SafetyYellow,
                            unselectedIconColor = SlateDim,
                            unselectedTextColor = SlateDim
                        )
                    )
                }

                // HSE controller tab
                NavigationBarItem(
                    selected = activeTab == "hse",
                    label = { Text("HSE & Audit", fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.Shield, contentDescription = "HSE") },
                    onClick = { activeTab = "hse" },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = SafetyYellow,
                        indicatorColor = SafetyYellow,
                        unselectedIconColor = SlateDim,
                        unselectedTextColor = SlateDim
                    )
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(DeepCarbon)
        ) {
            when (activeTab) {
                "dashboard" -> DashboardScreen(viewModel, requests, currentRole)
                "permohonan" -> RequestFormScreen(viewModel, currentRole, requests)
                "stok" -> StorekeeperScreen(viewModel, inventory, requests, currentRole)
                "hse" -> HseOfficerScreen(viewModel, requests, auditLogs, currentRole)
            }
        }
    }
}

// ==========================================
// 1. DASHBOARD SCREEN (K3 STATS & KPI TILES)
// ==========================================
@Composable
fun DashboardScreen(viewModel: ApdViewModel, requests: List<ApdRequest>, role: String) {
    val scrollState = rememberScrollState()

    // Calculate dynamic stats
    val totalKeluar = requests.size
    val totalKembali = requests.count { it.status == "RETURNED_AND_VERIFIED" || it.status == "COMPLETED" }
    val rusak = requests.count { it.condition.contains("Rusak", ignoreCase = true) || it.returnCondition?.contains("Rusak", ignoreCase = true) == true }
    val scrap = requests.count { it.returnVerificationRating == "Scrap" || it.condition == "Scrap" }
    val hilang = requests.count { it.condition == "Hilang" || it.returnVerificationRating == "Hilang" }
    
    val totalPekerjaUnique = requests.map { it.workerId }.distinct().size
    val complianceRate = if (totalKeluar > 0) {
        ((totalKembali.toFloat() / totalKeluar.toFloat()) * 100).toInt()
    } else 100

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Banner
        Surface(
            color = SteelGrey,
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Selamat Datang di Portal WPA",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = SafetyYellow
                    )
                    Text(
                        text = "Sistem distribusi safety gear K3 zero-incident. Mengawasi kesehatan operasional tambang batubara & nikel.",
                        fontSize = 12.sp,
                        color = CementWhite,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                // Beautiful safety helmet icon drawn or custom
                Icon(
                    imageVector = Icons.Default.Engineering,
                    contentDescription = "Helmet Master",
                    tint = SafetyYellow,
                    modifier = Modifier.size(54.dp)
                )
            }
        }

        // Row of main metrics count (2 column grid)
        Text(
            text = "MATRIKS KEPATUHAN ALAT PELINDUNG DIRI",
            fontWeight = FontWeight.Bold,
            color = CementWhite,
            fontSize = 13.sp,
            letterSpacing = 0.5.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiCard(
                title = "Total Distribusi",
                value = "$totalKeluar Unit",
                icon = Icons.Default.TrendingUp,
                color = SafetyYellow,
                modifier = Modifier.weight(1f)
            )

            KpiCard(
                title = "Fisik Kembali",
                value = "$totalKembali Unit",
                icon = Icons.Default.AssignmentReturned,
                color = RiskLow,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiCard(
                title = "Unit Rusak/Terkikis",
                value = "$rusak Unit",
                icon = Icons.Default.Build,
                color = RiskMedium,
                modifier = Modifier.weight(1f)
            )

            KpiCard(
                title = "Status Scrap/Hancur",
                value = "$scrap Unit",
                icon = Icons.Default.DeleteForever,
                color = RiskHigh,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiCard(
                title = "Investigasi Hilang",
                value = "$hilang Unit",
                icon = Icons.Default.ReportProblem,
                color = RiskCritical,
                modifier = Modifier.weight(1f)
            )

            KpiCard(
                title = "Pekerja Terproteksi",
                value = "$totalPekerjaUnique Orang",
                icon = Icons.Default.People,
                color = CementWhite,
                modifier = Modifier.weight(1f)
            )
        }

        // Custom Visual gauge of Compliance
        Surface(
            color = SteelGrey,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "INDeks kepatuhan penukaran apd",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = SlateDim
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(80.dp)) {
                            // Track
                            drawCircle(
                                color = LightIndustrial,
                                style = Stroke(width = 8.dp.toPx())
                            )
                            // Progress
                            drawArc(
                                color = if (complianceRate >= 80) RiskLow else if (complianceRate >= 50) RiskMedium else RiskHigh,
                                startAngle = -90f,
                                sweepAngle = (complianceRate.toFloat() / 100f) * 360f,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "$complianceRate%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = CementWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Rasio Pengembalian APD Lama",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CementWhite
                        )
                        Text(
                            text = "Sesuai regulasi HSE PT. WPA, setiap pekerja lapangan wajib melakukan retur fisik APD lama sebelum mendapatkan unit segel baru.",
                            fontSize = 11.sp,
                            color = SlateDim,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // Department and Area Analysis Cards (WPA Mining Demographics)
        Surface(
            color = SteelGrey,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "REKAP DISIPLIN AREA KERJA (MINING SITE)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = SafetyYellow
                )

                Divider(color = LightIndustrial)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Departemen Paling Disiplin", color = SlateDim, fontSize = 12.sp)
                    Text("Maintenance (Workshop Main)", color = RiskLow, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Rasio Kerusakan Tertinggi", color = SlateDim, fontSize = 12.sp)
                    Text("Port Coal Jetty B (Korosi Air Laut)", color = RiskHigh, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Penerapan Digital Signature", color = SlateDim, fontSize = 12.sp)
                    Text("100% Wajib Verifikasi NIP", color = RiskLow, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Status Laporan Kerusakan", color = SlateDim, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusChip(text = "Open: ${requests.count { it.followUpStatus == "Open" }}", color = RiskHigh)
                        StatusChip(text = "Progress: ${requests.count { it.followUpStatus == "On-Progress" }}", color = RiskMedium)
                        StatusChip(text = "Closed: ${requests.count { it.followUpStatus == "Closed" }}", color = RiskLow)
                    }
                }
            }
        }

        // Live list of last 3 requests
        Text(
            text = "TRANSAKSI TERBARU GUDANG APD",
            fontWeight = FontWeight.Bold,
            color = CementWhite,
            fontSize = 13.sp,
            letterSpacing = 0.5.sp
        )

        if (requests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada transaksi terdaftar.",
                    color = SlateDim,
                    fontSize = 12.sp
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                requests.take(3).forEach { req ->
                    RequestItemRow(req)
                }
            }
        }
    }
}

@Composable
fun KpiCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = SteelGrey,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = CementWhite
            )
        }
    }
}

@Composable
fun StatusChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.2f))
            .border(1.dp, color, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = text, color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

// ==========================================
// 2. REPORT & REQUEST APD FORM (WORKER VIEW)
// ==========================================
@Composable
fun RequestFormScreen(viewModel: ApdViewModel, role: String, requests: List<ApdRequest>) {
    var workerName by remember { mutableStateOf("") }
    var workerId by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("Produksi (Pit)") }
    var contractor by remember { mutableStateOf("PT. Watu Perkasa Abadi") }
    var locationField by remember { mutableStateOf("") }
    var pydType by remember { mutableStateOf("Helm") }
    var condition by remember { mutableStateOf("Rusak Ringan") }
    var riskLevel by remember { mutableStateOf("Rendah") }
    var description by remember { mutableStateOf("") }
    var temporaryAction by remember { mutableStateOf("") }
    var recommendation by remember { mutableStateOf("") }
    var supervisorName by remember { mutableStateOf("") }
    var signature by remember { mutableStateOf("") }

    var isNewReq by remember { mutableStateOf(true) } // true for requesting replacement APD, false for report only

    // Simulated image asset state
    var simulatedPhotoState by remember { mutableStateOf("") }

    val ppeTypes = listOf("Helm", "Safety Shoes", "Safety Glasses", "Sarung Tangan", "Rompi reflektif", "Earplug", "Respirator", "Full Body Harness", "APD lainnya")
    val conditions = listOf("Baik", "Rusak Ringan", "Rusak Berat", "Tidak Layak Pakai", "Hilang", "Masih Layak", "Scrap")
    val riskLevels = listOf("Rendah", "Sedang", "Tinggi", "Kritis")
    val contractors = listOf("PT. Watu Perkasa Abadi", "PT. Pamapersada", "PT. United Tractors", "Sub-Kontraktor Lokal")
    val departments = listOf("Produksi (Pit)", "Maintenance (Workshop)", "Logistik & Hauling", "Explorasi & Survey", "Admin & HSE")

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Title
        Text(
            text = "FORM PELAPORAN KONDISI & PERMINTAAN APD BARU",
            fontWeight = FontWeight.Black,
            fontSize = 15.sp,
            color = SafetyYellow,
            letterSpacing = 0.5.sp
        )

        Text(
            text = "Gunakan form ini untuk merekrut penggantian APD orisinal. Sistem secara otomatis menolak pengajuan baru jika APD lama Anda terdaftar belum dikembalikan.",
            color = SlateDim,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )

        Surface(
            color = SteelGrey,
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Selector: Request New or Just Condition Report
                Text(
                    text = "Pilih Jenis Pelaporan:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = CementWhite
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { isNewReq = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isNewReq) SafetyYellow else LightIndustrial,
                            contentColor = if (isNewReq) Color.Black else CementWhite
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Minta APD Baru (Tukar)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { isNewReq = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isNewReq) SafetyYellow else LightIndustrial,
                            contentColor = if (!isNewReq) Color.Black else CementWhite
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Lapor Kondisi APD", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Divider(color = LightIndustrial)

                // 1. Identitas Pekerja
                SectionHeader("I. IDENTITAS PEKERJA LAPANGAN")

                OutlinedTextField(
                    value = workerName,
                    onValueChange = { workerName = it },
                    label = { Text("Nama Lengkap Pekerja", fontSize = 12.sp) },
                    textColor = CementWhite,
                    modifier = Modifier.fillMaxWidth().testTag("form_worker_name"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyYellow,
                        unfocusedBorderColor = SlateDim,
                        focusedLabelColor = SafetyYellow,
                        unfocusedLabelColor = SlateDim
                    )
                )

                OutlinedTextField(
                    value = workerId,
                    onValueChange = { workerId = it },
                    label = { Text("NIK / ID Pekerja (NIP K3)", fontSize = 12.sp) },
                    textColor = CementWhite,
                    modifier = Modifier.fillMaxWidth().testTag("form_worker_id"),
                    placeholder = { Text("Contoh: NIK-450", color = SlateDim, fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyYellow,
                        unfocusedBorderColor = SlateDim,
                        focusedLabelColor = SafetyYellow,
                        unfocusedLabelColor = SlateDim
                    )
                )

                // Contractor selector
                Text("Kontraktor Lapangan:", fontSize = 12.sp, color = SlateDim)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    contractors.forEach { con ->
                        val isSel = contractor == con
                        AssistChip(
                            onClick = { contractor = con },
                            label = { Text(con, fontSize = 10.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSel) SafetyYellow else LightIndustrial,
                                labelColor = if (isSel) Color.Black else CementWhite
                            ),
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }

                // Department selector
                Text("Departemen Organisasi:", fontSize = 12.sp, color = SlateDim)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    departments.forEach { dept ->
                        val isSel = department == dept
                        AssistChip(
                            onClick = { department = dept },
                            label = { Text(dept, fontSize = 10.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSel) SafetyYellow else LightIndustrial,
                                labelColor = if (isSel) Color.Black else CementWhite
                            ),
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = locationField,
                    onValueChange = { locationField = it },
                    label = { Text("Lokasi Kerja Real-Time", fontSize = 12.sp) },
                    textColor = CementWhite,
                    placeholder = { Text("Contoh: Pit Charlie Barat", color = SlateDim, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("form_location"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyYellow,
                        unfocusedBorderColor = SlateDim,
                        focusedLabelColor = SafetyYellow,
                        unfocusedLabelColor = SlateDim
                    )
                )

                // 2. Kategori APD & Kondisi Fisik
                SectionHeader("II. KLASIFIKASI ALAT PELINDUNG DIRI")

                // PPE Type selector
                Text("Jenis APD:", fontSize = 12.sp, color = SlateDim)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    ppeTypes.forEach { type ->
                        val isSel = pydType == type
                        AssistChip(
                            onClick = { pydType = type },
                            label = { Text(type, fontSize = 11.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSel) SafetyYellow else LightIndustrial,
                                labelColor = if (isSel) Color.Black else CementWhite
                            ),
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }

                // Condition selection
                Text("Kondisi APD Saat Ini:", fontSize = 12.sp, color = SlateDim)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    conditions.forEach { cond ->
                        val isSel = condition == cond
                        AssistChip(
                            onClick = { condition = cond },
                            label = { Text(cond, fontSize = 11.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSel) SafetyYellow else LightIndustrial,
                                labelColor = if (isSel) Color.Black else CementWhite
                            ),
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }

                // Risk selection
                Text("Tingkat Risiko Kerja Berdasarkan Kondisi APD:", fontSize = 12.sp, color = SlateDim)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    riskLevels.forEach { risk ->
                        val isSel = riskLevel == risk
                        val chipColor = when (risk) {
                            "Rendah" -> RiskLow
                            "Sedang" -> RiskMedium
                            "Tinggi" -> RiskHigh
                            "Kritis" -> RiskCritical
                            else -> SafetyYellow
                        }
                        AssistChip(
                            onClick = { riskLevel = risk },
                            label = { Text(risk, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSel) chipColor else LightIndustrial,
                                labelColor = if (isSel) Color.White else CementWhite
                            ),
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }

                // 3. Deskripsi & Tindakan Detil
                SectionHeader("III. DESKRIPSI KERUSAKAN & REKOMENDASI")

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi Kerusakan / Temuan Lapangan", fontSize = 12.sp) },
                    textColor = CementWhite,
                    modifier = Modifier.fillMaxWidth().testTag("form_desc"),
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyYellow,
                        unfocusedBorderColor = SlateDim,
                        focusedLabelColor = SafetyYellow,
                        unfocusedLabelColor = SlateDim
                    )
                )

                OutlinedTextField(
                    value = temporaryAction,
                    onValueChange = { temporaryAction = it },
                    label = { Text("Tindakan Sementara Pekerja", fontSize = 12.sp) },
                    textColor = CementWhite,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyYellow,
                        unfocusedBorderColor = SlateDim,
                        focusedLabelColor = SafetyYellow,
                        unfocusedLabelColor = SlateDim
                    )
                )

                OutlinedTextField(
                    value = recommendation,
                    onValueChange = { recommendation = it },
                    label = { Text("Rekomendasi Perbaikan HSE", fontSize = 12.sp) },
                    textColor = CementWhite,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyYellow,
                        unfocusedBorderColor = SlateDim,
                        focusedLabelColor = SafetyYellow,
                        unfocusedLabelColor = SlateDim
                    )
                )

                // 4. Bukti Foto (Simulated Camera Upload)
                SectionHeader("IV. BUKTI FOTO FISIK APD")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            // Load a smart simulated damage photo title
                            simulatedPhotoState = "wpa_img_damage_${pydType.lowercase()}_${System.currentTimeMillis().toString().takeLast(4)}.jpg"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LightIndustrial),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = "Camera", tint = SafetyYellow)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ambil Foto K3", color = CementWhite, fontSize = 11.sp)
                    }
                    Text(
                        text = if (simulatedPhotoState.isEmpty()) "Belum ada foto terpilih" else "Terpilih: $simulatedPhotoState",
                        fontSize = 10.sp,
                        color = if (simulatedPhotoState.isEmpty()) SlateDim else SafetyYellow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 5. Pengawas Lapangan & Tanda Tangan
                SectionHeader("V. PENGESAHAN & SIGNATURE")

                OutlinedTextField(
                    value = supervisorName,
                    onValueChange = { supervisorName = it },
                    label = { Text("Nama Pengawas Lapangan (Supervisor)", fontSize = 12.sp) },
                    textColor = CementWhite,
                    modifier = Modifier.fillMaxWidth().testTag("form_supervisor"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyYellow,
                        unfocusedBorderColor = SlateDim,
                        focusedLabelColor = SafetyYellow,
                        unfocusedLabelColor = SlateDim
                    )
                )

                OutlinedTextField(
                    value = signature,
                    onValueChange = { signature = it },
                    label = { Text("Ketik Nama Digital Signature Anda", fontSize = 12.sp) },
                    textColor = CementWhite,
                    modifier = Modifier.fillMaxWidth().testTag("form_sig"),
                    placeholder = { Text("Tulis nama sbg tanda tangan K3 sah", color = SlateDim, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyYellow,
                        unfocusedBorderColor = SlateDim,
                        focusedLabelColor = SafetyYellow,
                        unfocusedLabelColor = SlateDim
                    )
                )

                // Electronic signature block display
                if (signature.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LightIndustrial)
                            .border(1.dp, SafetyYellow, RoundedCornerShape(4.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "/ Signed digitally: $signature /",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = SafetyYellow,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // BUTTON SUBMIT SAFETY REPORT
                Button(
                    onClick = {
                        if (workerName.isEmpty() || workerId.isEmpty() || locationField.isEmpty() || supervisorName.isEmpty() || signature.isEmpty()) {
                            viewModel.dismissNotification() // force reset
                            viewModel.checkUnreturnedAndSubmit(
                                "", "", "", "", "", "", "", "", "", "", "", "", "", "", false
                            ) // Trigger missing check or Toast
                            return@Button
                        }
                        
                        viewModel.checkUnreturnedAndSubmit(
                            workerName = workerName,
                            workerId = workerId,
                            department = department,
                            contractor = contractor,
                            locationField = locationField,
                            pydType = pydType,
                            condition = condition,
                            riskLevel = riskLevel,
                            description = description,
                            temporaryAction = temporaryAction,
                            recommendation = recommendation,
                            photoUrl = simulatedPhotoState,
                            supervisorName = supervisorName,
                            digitalSignature = signature,
                            isNewRequest = isNewReq
                        )

                        // Clear inputs upon success (Note: in production VM can reset)
                        if (viewModel.notification.value == null) {
                            workerName = ""
                            locationField = ""
                            description = ""
                            temporaryAction = ""
                            recommendation = ""
                            signature = ""
                            simulatedPhotoState = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyYellow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_form_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isNewReq) "AJUKAN PENUKARAN APD BARU" else "LAPORKAN TEMUAN APD",
                        fontWeight = FontWeight.Black,
                        color = Color.Black,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        color = SafetyYellow,
        modifier = Modifier.padding(top = 8.dp)
    )
}

// ==========================================
// 3. STOREKEEPER & WAREHOUSE INVENTORY SCREEN
// ==========================================
@Composable
fun StorekeeperScreen(viewModel: ApdViewModel, inventory: List<ApdInventory>, requests: List<ApdRequest>, role: String) {
    var activeSubTab by remember { mutableStateOf("realtime_stock") }
    
    // Dialog control for returns
    var selectedRequestForReturnVerify by remember { mutableStateOf<ApdRequest?>(null) }
    var returnConditionInput by remember { mutableStateOf("Rusak Berat") }
    var returnRatingInput by remember { mutableStateOf("Scrap") }
    var returnPhotoInput by remember { mutableStateOf("") }

    // Dialog control for release of new APD
    var selectedRequestForRelease by remember { mutableStateOf<ApdRequest?>(null) }
    var barcodeToAssignInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Warning if user is not in Storekeeper role
        if (role != "Store" && role != "HSE" && role != "Management") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(RiskMedium.copy(alpha = 0.2f))
                    .border(1.dp, RiskMedium, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "Akses Terbatas: Menu Gudang optimal diakses oleh Petugas Store/Gudang. Silakan switch akses di bar atas.",
                    color = CementWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { activeSubTab = "realtime_stock" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "realtime_stock") SafetyYellow else LightIndustrial,
                    contentColor = if (activeSubTab == "realtime_stock") Color.Black else CementWhite
                ),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Stok Realtime", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { activeSubTab = "verifikasi_retur" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "verifikasi_retur") SafetyYellow else LightIndustrial,
                    contentColor = if (activeSubTab == "verifikasi_retur") Color.Black else CementWhite
                ),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Dermaga Retur APD", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (activeSubTab == "realtime_stock") {
            Text(
                text = "KONTROL DAN PENYESUAIAN STOK APD BARU",
                fontWeight = FontWeight.Bold,
                color = CementWhite,
                fontSize = 13.sp
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(inventory) { item ->
                    val isCritical = item.stock <= item.minStock
                    Surface(
                        color = SteelGrey,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.Bold,
                                    color = CementWhite,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Barcode: ${item.barcode} • Lokasi: ${item.location}",
                                    fontSize = 11.sp,
                                    color = SlateDim
                                )
                                if (isCritical) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(RiskCritical)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Stok Kritis / Batas Minimum (${item.minStock})", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.width(10.dp))
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${item.stock} Unit",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isCritical) RiskHigh else RiskLow
                                )
                                
                                // Restock action buttons
                                if (role == "Store" || role == "HSE") {
                                    Row(
                                        modifier = Modifier.padding(top = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(SafetyYellow)
                                                .clickable { viewModel.adjustStock(item.barcode, 5, "Hasan Warehouse") },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("+5", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(RiskHigh)
                                                .clickable { 
                                                    if (item.stock >= 5) {
                                                        viewModel.adjustStock(item.barcode, -5, "Hasan Warehouse") 
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("-5", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // VERIFIKASI RETUR & DISPENSASI APPROVAL BARU
            Text(
                text = "ANTREAN VERIFIKASI RETUR DAN APPROVAL APD BARU",
                fontWeight = FontWeight.Bold,
                color = CementWhite,
                fontSize = 13.sp
            )

            val pendingVerify = requests.filter { it.status == "PENDING_VERIFICATION" || it.status == "PENDING_RETURN" }
            val verifyingReturned = requests.filter { it.status == "RETURNED_AND_VERIFIED" }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Pending Section
                item {
                    Text("1. PENERIMAAN APD BEKAS (VERIFIKASI FISIK & FOTO)", color = SafetyYellow, fontWeight = FontWeight.Black, fontSize = 11.sp)
                }

                if (pendingVerify.isEmpty()) {
                    item {
                        Surface(color = SteelGrey, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("Tidak ada antrean retur APD lama saat ini.", color = SlateDim, modifier = Modifier.padding(14.dp), fontSize = 12.sp)
                        }
                    }
                } else {
                    items(pendingVerify) { req ->
                        Surface(
                            color = SteelGrey,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                RequestItemHeader(req)
                                Text(
                                    text = "Mengajukan penukaran ${req.pydType} baru. Alasan sobek/damage: ${req.description}",
                                    fontSize = 11.sp,
                                    color = CementWhite,
                                    modifier = Modifier.padding(vertical = 5.dp)
                                )
                                if (role == "Store" || role == "HSE") {
                                    Button(
                                        onClick = { selectedRequestForReturnVerify = req },
                                        colors = ButtonDefaults.buttonColors(containerColor = SafetyYellow),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Fisik Diterima & Verifikasi APD Lama", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }

                // Ready to release section
                item {
                    Text("2. PENGELUARAN UNIT APD BARU (APPROVAL & DEKREMEN STOK)", color = RiskLow, fontWeight = FontWeight.Black, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
                }

                if (verifyingReturned.isEmpty()) {
                    item {
                        Surface(color = SteelGrey, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("Belum ada APD lama yang divalidasi sebagai 'Returned'.", color = SlateDim, modifier = Modifier.padding(14.dp), fontSize = 12.sp)
                        }
                    }
                } else {
                    items(verifyingReturned) { req ->
                        Surface(
                            color = SteelGrey,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                RequestItemHeader(req)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 5.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, "Returned Sah", tint = RiskLow, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Retur Terverifikasi oleh ${req.returnStoreOfficer} (${req.returnVerificationRating})",
                                        fontSize = 11.sp,
                                        color = RiskLow,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (role == "Store" || role == "HSE") {
                                    Button(
                                        onClick = { 
                                            selectedRequestForRelease = req
                                            // Match available item barcode based on type
                                            barcodeToAssignInput = when (req.pydType) {
                                                "Helm" -> "WPA-HELM-001"
                                                "Safety Shoes" -> "WPA-SHOE-001"
                                                "Safety Glasses" -> "WPA-GLAS-001"
                                                "Sarung Tangan" -> "WPA-GLOV-001"
                                                "Rompi reflektif" -> "WPA-VEST-001"
                                                "Earplug" -> "WPA-EARP-001"
                                                "Respirator" -> "WPA-RESP-001"
                                                "Full Body Harness" -> "WPA-HARN-001"
                                                else -> "WPA-OTHR-001"
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = RiskLow),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Keluarkan unit baru & Approve Delivery", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Return Verification Dialog
        selectedRequestForReturnVerify?.let { req ->
            AlertDialog(
                onDismissRequest = { selectedRequestForReturnVerify = null },
                containerColor = SteelGrey,
                title = { Text("Verifikasi Fisik & Foto APD Bekas", color = SafetyYellow, fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Menerima penukaran APD lama dari ${req.workerName} (NIP: ${req.workerId}).", color = CementWhite, fontSize = 11.sp)
                        
                        OutlinedTextField(
                            value = returnConditionInput,
                            onValueChange = { returnConditionInput = it },
                            label = { Text("Kondisi Fisik Saat Kembali", fontSize = 11.sp) },
                            textColor = CementWhite
                        )

                        Text("Penilaian Kondisi (Klasifikasi Store):", fontSize = 11.sp, color = SlateDim)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            val ratings = listOf("Baik", "Rusak", "Scrap", "Hilang")
                            ratings.forEach { score ->
                                val isSel = returnRatingInput == score
                                AssistChip(
                                    onClick = { returnRatingInput = score },
                                    label = { Text(score, fontSize = 10.sp) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = if (isSel) SafetyYellow else LightIndustrial,
                                        labelColor = if (isSel) Color.Black else CementWhite
                                    ),
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { returnPhotoInput = "wpa_verify_retur_${System.currentTimeMillis().toString().takeLast(4)}.jpg" },
                            colors = ButtonDefaults.buttonColors(containerColor = LightIndustrial)
                        ) {
                            Icon(Icons.Default.PhotoCamera, "Take photo", tint = SafetyYellow, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload Foto Retur", color = CementWhite, fontSize = 10.sp)
                        }

                        if (returnPhotoInput.isNotEmpty()) {
                            Text("Foto terdaftar: $returnPhotoInput", color = SafetyYellow, fontSize = 10.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.verifyReturnedApd(
                                requestId = req.id,
                                returnCondition = returnConditionInput,
                                returnRating = returnRatingInput,
                                returnPhoto = returnPhotoInput,
                                storeOfficer = "Hasan Warehouse"
                            )
                            selectedRequestForReturnVerify = null
                        }
                    ) {
                        Text("Terima & Validasi Retur", color = SafetyYellow, fontWeight = FontWeight.Black)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedRequestForReturnVerify = null }) {
                        Text("Batal", color = SlateDim)
                    }
                }
            )
        }

        // New APD Release Dialog
        selectedRequestForRelease?.let { req ->
            AlertDialog(
                onDismissRequest = { selectedRequestForRelease = null },
                containerColor = SteelGrey,
                title = { Text("Pelepasan Alat Pelindung Diri Baru", color = RiskLow, fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Gudang bersiap mendistribusikan unit baru APD ${req.pydType} untuk ${req.workerName}.", color = CementWhite, fontSize = 11.sp)
                        
                        OutlinedTextField(
                            value = barcodeToAssignInput,
                            onValueChange = { barcodeToAssignInput = it },
                            label = { Text("Registrasi Barcode/QR Baru", fontSize = 11.sp) },
                            textColor = CementWhite
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.approveNewApdDelivery(
                                requestId = req.id,
                                barcodeToAssign = barcodeToAssignInput,
                                storeOfficer = "Hasan Warehouse"
                            )
                            selectedRequestForRelease = null
                        }
                    ) {
                        Text("Distribusikan & Approve", color = RiskLow, fontWeight = FontWeight.Black)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedRequestForRelease = null }) {
                        Text("Batal", color = SlateDim)
                    }
                }
            )
        }
    }
}

// ==========================================
// 4. HSE OFFICER SCREEN & AI GEMINI COMPLIANCE
// ==========================================
@Composable
fun HseOfficerScreen(viewModel: ApdViewModel, requests: List<ApdRequest>, auditLogs: List<AuditLog>, role: String) {
    var searchWorker by remember { mutableStateOf("") }
    var activeSubView by remember { mutableStateOf("compliancy_list") }

    val geminiAnalysisText by viewModel.geminiAnalysis.collectAsStateWithLifecycle()
    val isLoadingAnalysis by viewModel.isLoadingAnalysis.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Option menu switcher
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { activeSubView = "compliancy_list" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubView == "compliancy_list") SafetyYellow else LightIndustrial,
                    contentColor = if (activeSubView == "compliancy_list") Color.Black else CementWhite
                ),
                modifier = Modifier.weight(1.3f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Cari & Laporan", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { activeSubView = "gemini_trend" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubView == "gemini_trend") SafetyYellow else LightIndustrial,
                    contentColor = if (activeSubView == "gemini_trend") Color.Black else CementWhite
                ),
                modifier = Modifier.weight(1.4f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Analisis Tren AI", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { activeSubView = "audit_trails" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubView == "audit_trails") SafetyYellow else LightIndustrial,
                    contentColor = if (activeSubView == "audit_trails") Color.Black else CementWhite
                ),
                modifier = Modifier.weight(1.1f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Audit Logs", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (activeSubView == "compliancy_list") {
            // SEARCH & FILTER COMPONENT
            Text(
                text = "PENCATATAN DAN INVESTIGASI KEPATUHAN APD INDIVIDUAL",
                fontWeight = FontWeight.Bold,
                color = CementWhite,
                fontSize = 12.sp
            )

            OutlinedTextField(
                value = searchWorker,
                onValueChange = { searchWorker = it },
                label = { Text("Cari Berdasarkan Pekerja, Barcode, NIP", fontSize = 12.sp) },
                textColor = CementWhite,
                leadingIcon = { Icon(Icons.Default.Search, "Search", tint = SafetyYellow) },
                modifier = Modifier.fillMaxWidth().testTag("hse_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SafetyYellow,
                    unfocusedBorderColor = SlateDim,
                    focusedLabelColor = SafetyYellow,
                    unfocusedLabelColor = SlateDim
                )
            )

            // Filtered results
            val filteredRequests = requests.filter { 
                it.workerName.contains(searchWorker, ignoreCase = true) || 
                it.workerId.contains(searchWorker, ignoreCase = true) || 
                it.barcode.contains(searchWorker, ignoreCase = true) ||
                it.reportNumber.contains(searchWorker, ignoreCase = true)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredRequests.isEmpty()) {
                    item {
                        Surface(color = SteelGrey, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("Tidak ada laporan / pencatatan yang cocok dengan pencarian Anda.", color = SlateDim, modifier = Modifier.padding(14.dp), fontSize = 12.sp)
                        }
                    }
                } else {
                    items(filteredRequests) { req ->
                        Surface(
                            color = SteelGrey,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                RequestItemHeader(req)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("NIK: ${req.workerId} • Kontraktor: ${req.contractor}", color = SlateDim, fontSize = 11.sp)
                                        Text("Lokasi tambang: ${req.locationField}", color = SlateDim, fontSize = 11.sp)
                                        Text("Kerusakan: ${req.description}", color = CementWhite, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                        if (req.returnTimestamp != null) {
                                            Text(
                                                text = "Retur Fisik: Terverifikasi (${req.returnVerificationRating})",
                                                color = RiskLow,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        } else if (req.isNewRequest) {
                                            Text(
                                                text = "Notifikasi K3: Belum mengembalikan APD lama!",
                                                color = RiskHigh,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    // Visual risk flag
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when (req.riskLevel) {
                                                    "Rendah" -> RiskLow.copy(alpha = 0.2f)
                                                    "Sedang" -> RiskMedium.copy(alpha = 0.2f)
                                                    "Tinggi" -> RiskHigh.copy(alpha = 0.2f)
                                                    "Kritis" -> RiskCritical.copy(alpha = 0.2f)
                                                    else -> LightIndustrial
                                                }
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = when (req.riskLevel) {
                                                    "Rendah" -> RiskLow
                                                    "Sedang" -> RiskMedium
                                                    "Tinggi" -> RiskHigh
                                                    "Kritis" -> RiskCritical
                                                    else -> SlateDim
                                                },
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "RISIKO: ${req.riskLevel.uppercase()}",
                                            color = when (req.riskLevel) {
                                                "Rendah" -> RiskLow
                                                "Sedang" -> RiskMedium
                                                "Tinggi" -> RiskHigh
                                                "Kritis" -> RiskCritical
                                                else -> CementWhite
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (activeSubView == "gemini_trend") {
            // GEMINI COMPLIANCE ANALYSIS & HSE AUTOMATIC trend
            Text(
                text = "ANALISIS OTOMATIS TREN KERUSAKAN & INSTAN AUDIT APD (GEMINI-3.5)",
                fontWeight = FontWeight.Bold,
                color = CementWhite,
                fontSize = 12.sp
            )

            Button(
                onClick = { viewModel.triggerAiAudit() },
                enabled = !isLoadingAnalysis,
                colors = ButtonDefaults.buttonColors(containerColor = SafetyYellow),
                modifier = Modifier.fillMaxWidth().testTag("trigger_ai_audit_btn"),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isLoadingAnalysis) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Artificial Intelligence Sedang Mengaudit...", color = Color.Black, fontSize = 11.sp)
                } else {
                    Icon(Icons.Default.Analytics, "AI Audit", tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("JALANKAN ANALISIS TREN KERUSAKAN GEOMINERAL & APD", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }

            Surface(
                color = SteelGrey,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    if (geminiAnalysisText.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 30.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Psychology, "AI", tint = SlateDim, modifier = Modifier.size(50.dp))
                            Text(
                                text = "Klik tombol di atas untuk memerintahkan AI menganalisis data kerusakan tambang, area kritis penukaran APD, & kedisiplinan pekerja lapangan.",
                                color = SlateDim,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Render Markdown Style Report
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, "AI Approved", tint = SafetyYellow, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "HASIL ANALISIS KOORDINATOR HSE - ILHAM AKBAR RIALDIN",
                                    color = SafetyYellow,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                            Divider(color = LightIndustrial)
                            
                            // Process text clean line split
                            val lines = geminiAnalysisText.split("\n")
                            lines.forEach { line ->
                                if (line.startsWith("#")) {
                                    val cleaned = line.replace("#", "").trim()
                                    Text(
                                        text = cleaned,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = SafetyYellow,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                } else if (line.startsWith("-") || line.startsWith("*")) {
                                    val cleaned = line.replace("-", "").replace("*", "").trim()
                                    Row(modifier = Modifier.padding(start = 8.dp)) {
                                        Text("• ", color = SafetyYellow, fontWeight = FontWeight.Bold)
                                        Text(cleaned, color = CementWhite, fontSize = 11.sp)
                                    }
                                } else {
                                    Text(line, color = CementWhite, fontSize = 11.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // AUDIT TRAIL SCREEN
            Text(
                text = "AUDIT TRAIL LOG AKTIVITAS PORTAL K3/HSE",
                fontWeight = FontWeight.Bold,
                color = CementWhite,
                fontSize = 12.sp
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(auditLogs) { log ->
                    val dateFormatted = try {
                        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                        sdf.format(Date(log.timestamp))
                    } catch (e: Exception) {
                        "-"
                    }

                    Surface(
                        color = SteelGrey,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = log.action,
                                    fontWeight = FontWeight.Bold,
                                    color = SafetyYellow,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = dateFormatted,
                                    fontSize = 10.sp,
                                    color = SlateDim
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Oleh: ${log.username} (${log.role})",
                                fontSize = 11.sp,
                                color = CementWhite
                            )
                            Text(
                                text = log.details,
                                fontSize = 10.sp,
                                color = SlateDim,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// DRY HELPER COMPONENTS
// ==========================================

@Composable
fun RequestItemRow(req: ApdRequest) {
    Surface(
        color = SteelGrey,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            RequestItemHeader(req)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tukar ${req.pydType} (${req.barcode}) - Area: ${req.locationField}. Status: ${req.followUpStatus}",
                fontSize = 11.sp,
                color = SlateDim
            )
        }
    }
}

@Composable
fun RequestItemHeader(req: ApdRequest) {
    val dateStr = try {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        sdf.format(Date(req.timestamp))
    } catch (e: Exception) {
        "-"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = req.reportNumber,
                fontWeight = FontWeight.Black,
                color = SafetyYellow,
                fontSize = 12.sp
            )
            Text(
                text = "${req.workerName} • $dateStr",
                fontSize = 10.sp,
                color = SlateDim
            )
        }

        val badgeColor = when (req.status) {
            "COMPLETED" -> RiskLow
            "RETURNED_AND_VERIFIED" -> RiskLow
            "PENDING_VERIFICATION" -> RiskMedium
            "PENDING_RETURN" -> RiskHigh
            else -> SlateDim
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(badgeColor.copy(alpha = 0.15f))
                .border(1.dp, badgeColor, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = when (req.status) {
                    "PENDING_VERIFICATION" -> "MENUGGU RETUR"
                    "PENDING_RETURN" -> "WAIT RETUR"
                    "RETURNED_AND_VERIFIED" -> "SIAP DISERAHKAN"
                    "COMPLETED" -> "TERTUTUP (CLOSED)"
                    else -> req.status
                },
                color = badgeColor,
                fontWeight = FontWeight.Black,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    textColor: Color = CementWhite,
    leadingIcon: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
    minLines: Int = 1
) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        modifier = modifier,
        keyboardOptions = keyboardOptions,
        colors = colors,
        minLines = minLines,
        textStyle = LocalTextStyle.current.copy(color = textColor, fontSize = 13.sp)
    )
}

@Composable
fun MainAppRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(modifier = modifier, content = content)
}

@Composable
fun WpaLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        // Colors from logo image:
        // Blue is #0D79C1
        // Orange is #F05A28
        val wpaBlue = Color(0xFF0D79C1)
        val wpaOrange = Color(0xFFF05A28)
        
        // Let's design the slanted paths.
        // Parallel slants slope to the top-right (positive shift at top / negative at bottom relative to baseline).
        // Let's define the parallel shift 's'.
        val s = 0.22f * w 
        
        // 1. Blue Bar 1 (Leftmost):
        val b1_x_bot1 = 0.05f * w
        val b1_x_bot2 = 0.16f * w
        val b1_x_top1 = b1_x_bot1 + s
        val b1_x_top2 = b1_x_bot2 + s
        
        val p1 = Path().apply {
            moveTo(b1_x_top1, 0f)
            lineTo(b1_x_top2, 0f)
            lineTo(b1_x_bot2, h)
            lineTo(b1_x_bot1, h)
            close()
        }
        drawPath(p1, wpaBlue)
        
        // 2. Orange Bar 1:
        val o1_x_bot1 = 0.19f * w
        val o1_x_bot2 = 0.30f * w
        val o1_x_top1 = o1_x_bot1 + s
        val o1_x_top2 = o1_x_bot2 + s
        
        val p2 = Path().apply {
            moveTo(o1_x_top1, 0f)
            lineTo(o1_x_top2, 0f)
            lineTo(o1_x_bot2, h)
            lineTo(o1_x_bot1, h)
            close()
        }
        drawPath(p2, wpaOrange)
        
        // 3. Orange Bar 2 (Starts from bottom and merges into P loop):
        val o2_x_bot1 = 0.33f * w
        val o2_x_bot2 = 0.44f * w
        val o2_x_top1 = o2_x_bot1 + s
        val o2_x_top2 = o2_x_bot2 + s
        
        // P-Loop outer boundary (Orange):
        val pOuterOrange = Path().apply {
            moveTo(o2_x_bot1, h)
            lineTo(o2_x_bot2, h)
            val yMid = 0.58f * h
            val xMid2 = o2_x_bot2 + 0.42f * s
            lineTo(xMid2, yMid)
            
            // Outer bottom of P-loop horizontal extension
            val xLoopBotOuter = 0.86f * w - 0.42f * s
            lineTo(xLoopBotOuter, yMid)
            
            // Curve around the outer edge of P-loop up to the top-right
            cubicTo(
                xLoopBotOuter + 0.10f * w, yMid - 0.05f * h,
                0.86f * w + 0.02f * w, 0.10f * h,
                0.86f * w, 0f
            )
            lineTo(o2_x_top1, 0f)
            close()
        }
        
        // Inner cutout of the P loop (slanted hollow space inside the P):
        val yInTop = 0.16f * h
        val yInBot = 0.42f * h
        
        val cutLeftTop = o2_x_bot2 + 0.84f * s
        val cutLeftBot = o2_x_bot2 + 0.58f * s
        val cutRightTop = 0.73f * w
        val cutRightBot = cutRightTop - 0.26f * s
        
        val pCutout = Path().apply {
            moveTo(cutLeftTop, yInTop)
            lineTo(cutRightTop, yInTop)
            val cutMidY = 0.29f * h
            val cutMidX = (cutRightTop + cutRightBot) / 2f + 0.04f * w
            quadraticTo(cutMidX, cutMidY, cutRightBot, yInBot)
            lineTo(cutLeftBot, yInBot)
            close()
        }
        
        // Combine outer orange loop and inner cutout for transparent hole
        try {
            val finalOrangePath = Path.combine(
                operation = PathOperation.Difference,
                path1 = pOuterOrange,
                path2 = pCutout
            )
            drawPath(finalOrangePath, wpaOrange)
        } catch (e: Exception) {
            // Fallback: draw solid orange, then draw background color in cutout (safe fallback)
            drawPath(pOuterOrange, wpaOrange)
            drawPath(pCutout, Color(0xFF141416))
        }
        
        // 4. Blue Support Leg (Bottom Right of the P loop):
        val b2_y_top = 0.58f * h
        val b2_x_bot1 = 0.65f * w
        val b2_x_bot2 = 0.76f * w
        val b2_x_top1 = b2_x_bot1 + 0.42f * s
        val b2_x_top2 = b2_x_bot2 + 0.42f * s
        
        val pBlueLeg = Path().apply {
            moveTo(b2_x_top1, b2_y_top)
            lineTo(b2_x_top2, b2_y_top)
            lineTo(b2_x_bot2, h)
            lineTo(b2_x_bot1, h)
            close()
        }
        drawPath(pBlueLeg, wpaBlue)
    }
}

