package id.bebassampah.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.withTransaction
import kotlinx.coroutines.launch

private val Forest = Color(0xFF176B45)
private val Green = Color(0xFF2E8B57)
private val Sage = Color(0xFFE8F3EC)
private val CanvasColor = Color(0xFFF7F9F7)
private val Ink = Color(0xFF172C22)
private val Muted = Color(0xFF718078)
private val Line = Color(0xFFE7ECE8)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BebasSampahApp() }
    }
}

@Composable
private fun BebasSampahApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var isLoggedIn by remember { mutableStateOf(false) }
    var checkingSession by remember { mutableStateOf(true) }
    var localDataReady by remember { mutableStateOf(false) }
    var accountEmail by remember { mutableStateOf("") }
    var accountId by remember { mutableStateOf("") }
    var authFeedback by remember { mutableStateOf<String?>(null) }
    var authBusy by remember { mutableStateOf(false) }
    var pendingImportEmail by remember { mutableStateOf("") }
    var pendingImportPassword by remember { mutableStateOf("") }
    var pendingExportPassword by remember { mutableStateOf<String?>(null) }
    var showAddForm by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<WasteEntry?>(null) }
    var customize by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val preferences = remember(context, accountId) { context.getSharedPreferences("eco_cycle_profile_$accountId", android.content.Context.MODE_PRIVATE) }
    val sessionPreferences = remember { context.getSharedPreferences("eco_cycle_local_auth", android.content.Context.MODE_PRIVATE) }
    val database = remember { EcoCycleDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    fun activateAccount(account: LocalAccount) {
        sessionPreferences.edit().putString("account_id", account.id).apply()
        accountId = account.id
        accountEmail = account.email
        isLoggedIn = true
        localDataReady = true
        selectedTab = 0
        authFeedback = null
    }
    val entries by database.wasteEntryDao().observeAll(accountId).collectAsState(initial = emptyList())
    val importBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val email = pendingImportEmail
        val password = pendingImportPassword
        pendingImportEmail = ""
        pendingImportPassword = ""
        if (uri != null && email.isNotBlank() && password.isNotEmpty()) {
            scope.launch {
                authBusy = true
                authFeedback = null
                try {
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: error("File backup tidak bisa dibuka.")
                    val restored = LocalAccountSecurity.openBackup(bytes, email, password)
                    val restoredAccount = database.withTransaction {
                        val byEmail = database.localAccountDao().findByEmail(restored.account.email)
                        val byId = database.localAccountDao().findById(restored.account.id)
                        require(byId == null || byId.email == restored.account.email) { "File backup tidak cocok dengan akun lokal." }
                        val account = restored.account.copy(id = byEmail?.id ?: restored.account.id)
                        database.localAccountDao().put(account)
                        database.wasteEntryDao().deleteForOwner(account.id)
                        database.pickupDao().deleteForOwner(account.id)
                        database.wasteEntryDao().insertAll(restored.entries.map { it.copy(id = 0, ownerId = account.id) })
                        database.pickupDao().insertAll(restored.pickups.map { it.copy(id = 0, ownerId = account.id) })
                        account
                    }
                    val restoredPreferences = context.getSharedPreferences("eco_cycle_profile_${restoredAccount.id}", android.content.Context.MODE_PRIVATE)
                    restoredPreferences.edit().clear().apply()
                    restored.profile.forEach { (key, value) -> restoredPreferences.edit().putString(key, value).apply() }
                    activateAccount(restoredAccount)
                    Toast.makeText(context, "Akun lokal berhasil dipulihkan.", Toast.LENGTH_LONG).show()
                } catch (error: Exception) {
                    authFeedback = error.message ?: "Backup gagal dipulihkan."
                } finally {
                    authBusy = false
                }
            }
        } else {
            authBusy = false
        }
    }
    val exportBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.ecocycle.backup")) { uri ->
        val password = pendingExportPassword
        pendingExportPassword = null
        if (uri != null && password != null) {
            scope.launch {
                authBusy = true
                try {
                    val account = database.localAccountDao().findById(accountId) ?: error("Akun lokal tidak ditemukan.")
                    val bytes = LocalAccountSecurity.createBackup(
                        account,
                        database.wasteEntryDao().getAll(accountId),
                        database.pickupDao().getAll(accountId),
                        readProfile(preferences),
                        password,
                    )
                    context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                        ?: error("File backup tidak bisa disimpan.")
                    Toast.makeText(context, "Backup terenkripsi berhasil dibuat.", Toast.LENGTH_LONG).show()
                } catch (error: Exception) {
                    Toast.makeText(context, error.message ?: "Backup gagal dibuat.", Toast.LENGTH_LONG).show()
                } finally {
                    authBusy = false
                }
            }
        }
    }
    LaunchedEffect(database, sessionPreferences) {
        val savedId = sessionPreferences.getString("account_id", null)
        val savedAccount = savedId?.let { database.localAccountDao().findById(it) }
        if (savedAccount != null) activateAccount(savedAccount) else sessionPreferences.edit().remove("account_id").apply()
        checkingSession = false
    }
    MaterialTheme {
        if (!isLoggedIn) {
            if (checkingSession) {
                Column(Modifier.fillMaxSize().background(Color.White), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Eco-Cycle", color = Forest, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Memeriksa akun lokal…", color = Muted, fontSize = 13.sp)
                }
            } else LoginScreen(
                feedback = authFeedback,
                busy = authBusy,
                onSubmit = { email, password, createAccount ->
                    scope.launch {
                        authBusy = true
                        authFeedback = null
                        try {
                            val normalizedEmail = LocalAccountSecurity.normalizeEmail(email)
                            if (createAccount) {
                                require(database.localAccountDao().findByEmail(normalizedEmail) == null) { "Email ini sudah punya akun di perangkat. Pilih Masuk." }
                                val isFirstAccount = database.localAccountDao().count() == 0
                                val account = LocalAccountSecurity.createAccount(normalizedEmail, password)
                                database.localAccountDao().insert(account)
                                if (isFirstAccount) migratePreviousLocalData(database, context, account)
                                activateAccount(account)
                            } else {
                                val account = database.localAccountDao().findByEmail(normalizedEmail)
                                    ?: error("Akun ini belum ada di perangkat. Pulihkan file backup untuk masuk di perangkat baru.")
                                require(LocalAccountSecurity.verifyPassword(account, password)) { "Email atau kata sandi salah." }
                                activateAccount(account)
                            }
                        } catch (error: Exception) {
                            authFeedback = error.message ?: "Gagal memproses akun lokal."
                        } finally {
                            authBusy = false
                        }
                    }
                },
                onImportBackup = { email, password ->
                    pendingImportEmail = email
                    pendingImportPassword = password
                    authBusy = true
                    importBackupLauncher.launch(arrayOf("*/*"))
                },
            )
            return@MaterialTheme
        }
        if (!localDataReady) {
            Column(Modifier.fillMaxSize().background(Color.White), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Eco-Cycle", color = Forest, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Menyiapkan data akun…", color = Muted, fontSize = 13.sp)
            }
            return@MaterialTheme
        }
        Scaffold(
            containerColor = CanvasColor,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Beranda", "Jadwal", "Data", "Laporan", "Profil").forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Text(listOf("⌂", "▦", "▤", "▥", "◉")[index], fontSize = 20.sp) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Forest, selectedTextColor = Forest, indicatorColor = Sage),
                        )
                    }
                }
            },
        ) { padding ->
            when (selectedTab) {
                0 -> Dashboard(Modifier.padding(padding))
                1 -> ScheduleScreen(database, accountId, Modifier.padding(padding))
                2 -> DataScreen(entries, onAdd = { showAddForm = true }, onEdit = { editingEntry = it }, onDelete = { entry -> scope.launch { database.wasteEntryDao().delete(entry) } }, modifier = Modifier.padding(padding))
                3 -> ReportScreen(entries, Modifier.padding(padding))
                else -> ProfileScreen(preferences, accountEmail, onCustomize = { customize = true }, onSignOut = {
                    sessionPreferences.edit().remove("account_id").apply()
                    accountEmail = ""
                    accountId = ""
                    isLoggedIn = false
                    localDataReady = false
                    selectedTab = 0
                }, onExportBackup = { password ->
                    pendingExportPassword = password
                    val safeEmail = accountEmail.substringBefore("@").replace(Regex("[^a-zA-Z0-9_-]"), "_")
                    exportBackupLauncher.launch("eco-cycle-$safeEmail.ecocycle")
                }, modifier = Modifier.padding(padding))
            }
        }
        if (showAddForm) AddWasteDialog(ownerId = accountId, onDismiss = { showAddForm = false }, onSave = { entry -> scope.launch { database.wasteEntryDao().insert(entry) }; showAddForm = false; selectedTab = 2 })
        editingEntry?.let { entry -> AddWasteDialog(ownerId = accountId, initial = entry, title = "Edit data sampah", onDismiss = { editingEntry = null }, onSave = { updated -> scope.launch { database.wasteEntryDao().update(updated) }; editingEntry = null }) }
        if (customize) CustomizationDialog(preferences) { customize = false }
    }
}

private val profileKeys = listOf("profile_name", "profile_email", "profile_phone", "profile_area", "target")

private fun readProfile(preferences: android.content.SharedPreferences): Map<String, String> =
    profileKeys.mapNotNull { key -> preferences.getString(key, null)?.let { key to it } }.toMap()

private suspend fun migratePreviousLocalData(
    database: EcoCycleDatabase,
    context: android.content.Context,
    account: LocalAccount,
) {
    val profilePreferences = context.getSharedPreferences("eco_cycle_profile_${account.id}", android.content.Context.MODE_PRIVATE)
    val legacyPreferences = context.getSharedPreferences("bebas_sampah", android.content.Context.MODE_PRIVATE)
    if (!legacyPreferences.getBoolean("room_migrated_v1", false)) {
        val entries = legacyPreferences.getString("entries", "").orEmpty().split("\n").mapNotNull { row ->
            val fields = row.split("|", limit = 3)
            if (fields.size == 3 && fields[1].toDoubleOrNull() != null) WasteEntry(fields[0], fields[1], fields[2], account.id) else null
        }
        val pickups = legacyPreferences.getString("pickups", "").orEmpty().split("\n").mapNotNull { row ->
            val fields = row.split("|", limit = 6)
            if (fields.size == 6) Pickup(fields[0], fields[1], fields[2], fields[3], fields[4], fields[5], account.id) else null
        }
        database.withTransaction {
            database.wasteEntryDao().insertAll(entries)
            database.pickupDao().insertAll(pickups.ifEmpty { samplePickups(account.id) })
        }
        profileKeys.forEach { key -> legacyPreferences.getString(key, null)?.let { profilePreferences.edit().putString(key, it).apply() } }
        legacyPreferences.edit().putBoolean("room_migrated_v1", true).apply()
        return
    }

    val oldOwners = database.wasteEntryDao().findAllOwners()
    if (oldOwners.size == 1 && oldOwners.single() != account.id) {
        val oldOwnerId = oldOwners.single()
        database.withTransaction {
            database.wasteEntryDao().moveToOwner(oldOwnerId, account.id)
            database.pickupDao().moveToOwner(oldOwnerId, account.id)
        }
        val oldProfile = context.getSharedPreferences("eco_cycle_profile_$oldOwnerId", android.content.Context.MODE_PRIVATE)
        profileKeys.forEach { key -> oldProfile.getString(key, null)?.let { profilePreferences.edit().putString(key, it).apply() } }
    } else if (oldOwners.isEmpty()) {
        database.pickupDao().insertAll(samplePickups(account.id))
    }
}

private fun samplePickups(ownerId: String) = listOf(
    Pickup("Bank Sampah RW 05", "Jl. Melati, Pondok Aren", "30 November 2026", "09.15", "Organik · 35 kg", "Selesai", ownerId),
    Pickup("Perumahan Graha Raya", "Blok C, Pondok Aren", "30 November 2026", "11.00", "Kertas · 18 kg", "Pending", ownerId),
    Pickup("TPS Melati", "Pondok Aren", "1 Desember 2026", "10.00", "Penjemputan terjadwal", "Terjadwal", ownerId),
)

@Composable
private fun SimpleFeatureScreen(title: String, subtitle: String, primary: String, primaryDetail: String, secondary: String, secondaryDetail: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 24.dp, vertical = 17.dp)) {
            Text(title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FeatureInfoCard(primary, primaryDetail)
            FeatureInfoCard(secondary, secondaryDetail)
            if (title == "Jadwal" || title == "Data Sampah") {
                FeatureInfoCard("Perlu perhatian", "Ada 3 data yang masih menunggu tindak lanjut")
            }
        }
    }
}

@Composable
private fun LoginScreen(
    feedback: String?,
    busy: Boolean,
    onSubmit: (String, String, Boolean) -> Unit,
    onImportBackup: (String, String) -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var createAccount by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp), verticalArrangement = Arrangement.Center) {
        Text("♻  Eco-Cycle", color = Forest, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(44.dp))
        Text(if (createAccount) "Buat akun\nEco-Cycle." else "Selamat datang\nkembali.", color = Ink, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(if (createAccount) "Daftar dengan email untuk mulai memakai Eco-Cycle." else "Masuk dengan akun Eco-Cycle Anda.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(email, { email = it.trim(); validationMessage = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(password, { password = it; validationMessage = null }, modifier = Modifier.fillMaxWidth(), label = { Text("Kata sandi") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
        (validationMessage ?: feedback)?.let { message ->
            val successMessage = validationMessage == null && listOf("Cek email", "Kalau email", "Kata sandi berhasil").any(message::startsWith)
            Text(message, color = if (successMessage) Forest else Color(0xFFB3261E), fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp))
        }
        Button(enabled = !busy, onClick = {
            when {
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> validationMessage = "Isi email yang valid dulu ya."
                password.length < 8 -> validationMessage = "Kata sandi minimal 8 karakter."
                else -> onSubmit(email, password, createAccount)
            }
        }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text(if (busy) "Tunggu sebentar…" else if (createAccount) "Buat akun" else "Masuk") }
        TextButton(enabled = !busy, onClick = { createAccount = !createAccount; validationMessage = null }) {
            Text(if (createAccount) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar", color = Forest)
        }
        Spacer(Modifier.height(18.dp))
        if (!createAccount) {
            TextButton(enabled = !busy, onClick = {
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) validationMessage = "Isi email yang dipakai pada akun backup."
                else if (password.length < 8) validationMessage = "Masukkan kata sandi akun untuk membuka backup."
                else onImportBackup(email, password)
            }, modifier = Modifier.fillMaxWidth()) { Text("Pulihkan dari backup perangkat lain", color = Forest) }
            Text("Akun disimpan di perangkat. Untuk perangkat baru, pulihkan file backup dengan email dan kata sandi yang sama.", color = Muted, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else Text("Data akun disimpan di perangkat ini.", color = Muted, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun DataScreen(entries: List<WasteEntry>, onAdd: () -> Unit, onEdit: (WasteEntry) -> Unit, onDelete: (WasteEntry) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 24.dp, vertical = 17.dp)) {
            Text("Data Sampah", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Catatan pengumpulan", color = Muted, fontSize = 12.sp)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text("＋  Tambah data") }
            if (entries.isEmpty()) FeatureInfoCard("Belum ada catatan baru", "Tambahkan data pengumpulan untuk mulai mengisi riwayat.")
            entries.forEach { entry ->
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text("${entry.category} · ${entry.weight} kg", color = Ink, fontWeight = FontWeight.SemiBold)
                        Text("${entry.location} · Baru dicatat", color = Muted, fontSize = 12.sp)
                        Row {
                            TextButton(onClick = { onEdit(entry) }) { Text("Edit", color = Forest) }
                            TextButton(onClick = { onDelete(entry) }) { Text("Hapus", color = Color(0xFFB3261E)) }
                        }
                    }
                }
            }
            FeatureInfoCard("Contoh · Organik 35 kg", "TPS Melati · Selesai · 30 Nov 2026")
            FeatureInfoCard("Contoh · Kertas 18 kg", "Graha Raya · Pending · 30 Nov 2026")
        }
    }
}

@Composable
private fun ScheduleScreen(database: EcoCycleDatabase, ownerId: String, modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf<Pickup?>(null) }
    var edit by remember { mutableStateOf<Pickup?>(null) }
    val pickups by database.pickupDao().observeAll(ownerId).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxSize()) {
        ScreenHeader("Jadwal", "Rencana dan status penjemputan")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("MINGGU INI · 24–30 NOVEMBER", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Button(onClick = { edit = Pickup("", "", "", "", "", "Terjadwal", ownerId) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text("＋  Tambah jadwal") }
            pickups.forEach { pickup ->
                Surface(onClick = { selected = pickup }, color = Color.White, shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(pickup.date, color = Muted, fontSize = 11.sp)
                            StatusPill(pickup.status)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(pickup.place, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("${pickup.time} · ${pickup.address}", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(pickup.waste, color = Forest, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Row {
                            TextButton(onClick = { edit = pickup }) { Text("Edit") }
                            TextButton(onClick = { scope.launch { database.pickupDao().delete(pickup) } }) { Text("Hapus", color = Color(0xFFB3261E)) }
                        }
                    }
                }
            }
        }
    }
    selected?.let { pickup -> AlertDialog(onDismissRequest = { selected = null }, title = { Text(pickup.place) }, text = { Text("${pickup.waste}\n${pickup.date}, ${pickup.time}\nLokasi: ${pickup.address}\nPetugas: Andi Pratama (BS-001)\nStatus: ${pickup.status}") }, confirmButton = { TextButton(onClick = { selected = null }) { Text("Tutup") } }) }
    edit?.let { old -> PickupEditor(old, onDismiss = { edit = null }, onSave = { value -> scope.launch { if (old.id == 0L) database.pickupDao().insert(value) else database.pickupDao().update(value) }; edit=null }) }
}

@Composable
private fun PickupEditor(item: Pickup, onDismiss: () -> Unit, onSave: (Pickup) -> Unit) {
    var place by remember { mutableStateOf(item.place) }; var address by remember { mutableStateOf(item.address) }
    var date by remember { mutableStateOf(item.date) }; var time by remember { mutableStateOf(item.time) }
    var waste by remember { mutableStateOf(item.waste) }; var status by remember { mutableStateOf(item.status) }
    AlertDialog(onDismissRequest=onDismiss, title={Text("Atur jadwal")}, text={ Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement=Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(place,{place=it},label={Text("Lokasi/penjemput")}); OutlinedTextField(address,{address=it},label={Text("Alamat")})
        OutlinedTextField(date,{date=it},label={Text("Tanggal")}); OutlinedTextField(time,{time=it},label={Text("Jam")})
        OutlinedTextField(waste,{waste=it},label={Text("Jenis/berat")}); OutlinedTextField(status,{status=it},label={Text("Status")})
    } }, confirmButton={TextButton(onClick={if(place.isNotBlank()) onSave(Pickup(place,address,date,time,waste,status,item.ownerId,item.id))}){Text("Simpan")}}, dismissButton={TextButton(onClick=onDismiss){Text("Batal")}})
}

@Composable
private fun ScreenHeader(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 24.dp, vertical = 16.dp)) {
        Text(title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun StatusPill(status: String) {
    val color = when (status) { "Selesai" -> Forest; "Pending" -> Color(0xFF9A6400); else -> Green }
    val background = when (status) { "Selesai" -> Sage; "Pending" -> Color(0xFFFFF2D7); else -> Color(0xFFEAF4EF) }
    Text(status, color = color, fontSize = 11.sp, modifier = Modifier.clip(CircleShape).background(background).padding(horizontal = 10.dp, vertical = 5.dp))
}

@Composable
private fun ReportScreen(entries: List<WasteEntry>, modifier: Modifier = Modifier) {
    val total = entries.sumOf { it.weight.toDoubleOrNull() ?: 0.0 }
    Column(modifier.fillMaxSize()) {
        ScreenHeader("Laporan", "Dampak kerja Anda dalam angka")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FeatureInfoCard("PERIODE · 24–30 NOVEMBER 2026", "Laporan mingguan")
            Surface(color = Forest, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text("TOTAL SAMPAH TERCATAT", color = Color.White.copy(alpha = .8f), fontSize = 11.sp)
                    Text("${"%.1f".format(total)} kg", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text("${entries.size} catatan di perangkat ini", color = Color.White, fontSize = 12.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) { FeatureInfoCard("Penjemputan", "${entries.size + 24}\n3 masih pending") }
                Column(Modifier.weight(1f)) { FeatureInfoCard("Target minggu ini", "75%\nTarget 1.000 kg") }
            }
            WeeklyChart()
            FeatureInfoCard("Komposisi sampah", "Organik 40% · Plastik 30% · Kertas 15% · Logam 10% · Kaca 5%")
            Text("Ringkasan contoh Figma dan catatan lokal perangkat.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ProfileScreen(preferences: android.content.SharedPreferences, userEmail: String, onCustomize: () -> Unit, onSignOut: () -> Unit, onExportBackup: (String) -> Unit, modifier: Modifier = Modifier) {
    var showContact by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize()) {
        ScreenHeader("Profil", "Akun & wilayah kerja")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(72.dp).clip(CircleShape).background(Sage), contentAlignment = Alignment.Center) { Text("AP", color = Forest, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.height(10.dp))
                    Text(preferences.getString("profile_name", "Andi Pratama") ?: "Andi Pratama", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    StatusPill("Petugas aktif")
                    Spacer(Modifier.height(5.dp))
                    Text("ID Petugas · BS-001", color = Muted, fontSize = 12.sp)
                    Text("⌖  Pondok Aren", color = Muted, fontSize = 12.sp)
                }
            }
            FeatureInfoCard("Informasi kontak", "${preferences.getString("profile_email", userEmail) ?: userEmail}\n${preferences.getString("profile_phone", "000-0000-0000")}\n${preferences.getString("profile_area", "Wilayah contoh")}")
            Button(onClick = onCustomize, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text("Edit profil & tampilan") }
            FeatureInfoCard("Pindahkan akun ke perangkat lain", "Buat backup terenkripsi, lalu pulihkan dengan email dan kata sandi yang sama di perangkat tujuan.")
            TextButton(onClick = { showBackupDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Buat backup terenkripsi", color = Forest) }
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                Column(Modifier.fillMaxWidth()) {
                    listOf("Pengaturan akun", "Notifikasi", "Bantuan & dukungan").forEach { label ->
                        TextButton(onClick = { showContact = true }, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) { Text("⚙   $label                         ›", color = Ink) }
                    }
                }
            }
            TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) { Text("Keluar dari akun", color = Color(0xFFB3261E)) }
            Text("Eco-Cycle · Versi 1.0.0", color = Muted, fontSize = 11.sp)
        }
    }
    if (showBackupDialog) BackupExportDialog(onDismiss = { showBackupDialog = false }, onExport = { password -> showBackupDialog = false; onExportBackup(password) })
    if (showContact) AlertDialog(onDismissRequest = { showContact = false }, title = { Text("Bantuan petugas") }, text = { Text("Untuk bantuan akun dan notifikasi, silakan hubungi koordinator wilayah.") }, confirmButton = { TextButton(onClick = { showContact = false }) { Text("Tutup") } })
}


@Composable
private fun BackupExportDialog(onDismiss: () -> Unit, onExport: (String) -> Unit) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat backup akun") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Masukkan kata sandi akun. File backup dienkripsi dan diperlukan untuk memulihkan akun di perangkat lain.", color = Muted, fontSize = 13.sp)
                OutlinedTextField(password, { password = it; error = false }, label = { Text("Kata sandi akun") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
                if (error) Text("Kata sandi minimal 8 karakter.", color = Color(0xFFB3261E), fontSize = 12.sp)
            }
        },
        confirmButton = { TextButton(onClick = { if (password.length >= 8) onExport(password) else error = true }) { Text("Simpan file", color = Forest) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
    )
}

@Composable
private fun CustomizationDialog(preferences: android.content.SharedPreferences, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(preferences.getString("profile_name", "Andi Pratama") ?: "") }
    var email by remember { mutableStateOf(preferences.getString("profile_email", "petugas@example.org") ?: "") }
    var phone by remember { mutableStateOf(preferences.getString("profile_phone", "000-0000-0000") ?: "") }
    var area by remember { mutableStateOf(preferences.getString("profile_area", "Pondok Aren, Tangerang Selatan") ?: "") }
    var weeklyTarget by remember { mutableStateOf(preferences.getString("target", "1000") ?: "1000") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Profil & kustomisasi") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Nama") }, singleLine = true)
            OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true)
            OutlinedTextField(phone, { phone = it }, label = { Text("Telepon") }, singleLine = true)
            OutlinedTextField(area, { area = it }, label = { Text("Wilayah") }, singleLine = true)
            OutlinedTextField(weeklyTarget, { weeklyTarget = it }, label = { Text("Target mingguan (kg)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
    }, confirmButton = { TextButton(onClick = { preferences.edit().putString("profile_name", name).putString("profile_email", email).putString("profile_phone", phone).putString("profile_area", area).putString("target", weeklyTarget).apply(); onDismiss() }) { Text("Simpan", color = Forest) } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } })
}

@Composable
private fun AddWasteDialog(ownerId: String, initial: WasteEntry? = null, title: String = "Tambah data sampah", onDismiss: () -> Unit, onSave: (WasteEntry) -> Unit) {
    var category by remember { mutableStateOf(initial?.category ?: "Organik") }
    var weight by remember { mutableStateOf(initial?.weight ?: "") }
    var location by remember { mutableStateOf(initial?.location ?: "") }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                androidx.compose.material3.OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text("Kategori: $category") }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Organik", "Plastik", "Kertas", "Logam", "Kaca", "Residu").forEach { type -> DropdownMenuItem(text = { Text(type) }, onClick = { category = type; expanded = false }) }
                }
            }
            OutlinedTextField(weight, { weight = it }, label = { Text("Berat (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            OutlinedTextField(location, { location = it }, label = { Text("Lokasi") }, singleLine = true)
            if (error) Text("Isi berat angka dan lokasi dulu ya.", color = Color(0xFFB3261E), fontSize = 12.sp)
        }
    }, confirmButton = { TextButton(onClick = { if ((weight.toDoubleOrNull() ?: 0.0) > 0 && location.isNotBlank()) onSave(WasteEntry(category, weight, location, ownerId, initial?.id ?: 0)) else error = true }) { Text("Simpan", color = Forest) } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } })
}

@Composable
private fun FeatureInfoCard(title: String, detail: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(7.dp))
            Text(detail, color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun Dashboard(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Selamat pagi, Andi", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("⌖  Pondok Aren · Sen, 30 Nov 2026", color = Muted, fontSize = 12.sp)
            }
            Box(Modifier.size(40.dp).clip(CircleShape).background(Sage), contentAlignment = Alignment.Center) {
                Text("♧", color = Forest, fontSize = 20.sp)
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(16.dp))
            TargetCard()
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Total sampah", "750 kg", "▤", Modifier.weight(1f))
                MetricCard("Selesai", "24", "✓", Modifier.weight(1f))
                MetricCard("Pending", "3", "◷", Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle("Akses cepat")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction("＋", "Tambah data")
                QuickAction("↻", "Riwayat")
                QuickAction("▦", "Lihat jadwal")
            }
            Spacer(Modifier.height(16.dp))
            WeeklyChart()
            Spacer(Modifier.height(16.dp))
            CompositionCard()
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun TargetCard() {
    Surface(color = Forest, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(94.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawArc(Color.White.copy(alpha = .22f), -90f, 360f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(8.dp.toPx()))
                    drawArc(Color.White, -90f, 270f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(8.dp.toPx(), cap = StrokeCap.Round))
                }
                Text("75%", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(18.dp))
            Column {
                Text("TARGET MINGGU INI", color = Color.White.copy(alpha = .75f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("750 / 1.000 kg", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("250 kg lagi menuju target", color = Color.White, fontSize = 12.sp)
                Spacer(Modifier.height(5.dp))
                Text("24–30 November 2026", color = Color.White.copy(alpha = .75f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, icon: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Color.White, shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(icon, color = Green, fontSize = 13.sp)
                Spacer(Modifier.width(4.dp))
                Text(title, color = Muted, fontSize = 10.sp, maxLines = 1)
            }
            Spacer(Modifier.height(8.dp))
            Text(value, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 10.dp))
}

@Composable
private fun QuickAction(icon: String, label: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, color = Forest, fontSize = 16.sp)
            Spacer(Modifier.width(7.dp))
            Text(label, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun WeeklyChart() {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Pengumpulan mingguan", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text("kg", color = Muted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(20.dp))
            val values = listOf(85, 110, 95, 130, 120, 140, 70)
            val days = listOf("Sel", "Rab", "Kam", "Jum", "Sab", "Min", "Sen")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                values.forEachIndexed { index, value ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$value", fontSize = 10.sp, color = Muted)
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.width(22.dp).height((value / 3).dp).clip(RoundedCornerShape(8.dp)).background(if (index == 5) Forest else Color(0xFF9AC9A8)))
                        Spacer(Modifier.height(5.dp))
                        Text(days[index], fontSize = 10.sp, color = Muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompositionCard() {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Komposisi sampah", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text("750 kg", color = Muted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape)) {
                Box(Modifier.weight(40f).fillMaxSize().background(Forest))
                Box(Modifier.weight(30f).fillMaxSize().background(Green))
                Box(Modifier.weight(15f).fillMaxSize().background(Color(0xFF8FBF79)))
                Box(Modifier.weight(10f).fillMaxSize().background(Color(0xFFE5B85C)))
                Box(Modifier.weight(5f).fillMaxSize().background(Color(0xFF9BBBC2)))
            }
            Spacer(Modifier.height(12.dp))
            Text("● Organik 40%     ● Plastik 30%     ● Kertas 15%", color = Muted, fontSize = 10.sp)
            Text("● Logam 10%       ● Kaca 5%", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
        }
    }
}
