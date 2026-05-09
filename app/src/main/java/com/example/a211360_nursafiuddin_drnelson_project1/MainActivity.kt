package com.example.a211360_nursafiuddin_drnelson_Project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a211360_nursafiuddin_drnelson_Project1.ui.theme.CITIZENCARETheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CITIZENCARETheme {
                val navController = rememberNavController()
                val viewModel: CitizenViewModel = viewModel()

                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    NavHost(navController = navController, startDestination = "splash") {
                        composable("splash") { SplashScreen(navController) }
                        composable("dashboard") { DashboardScreen(navController, viewModel) }
                        composable("form") { ComplaintFormScreen(navController, viewModel) }
                        composable("upload") { UploadImageScreen(navController) }
                        composable("details") { DetailsScreen(navController, viewModel) }
                        composable("stats") { StatsScreen(navController, viewModel) }
                    }
                }
            }
        }
    }
}

// --- SCREEN 1: SPLASH ---
@Composable
fun SplashScreen(navController: NavHostController) {
    LaunchedEffect(Unit) {
        delay(2000)
        navController.navigate("dashboard") { popUpTo("splash") { inclusive = true } }
    }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF1E40AF), Color(0xFF3B82F6)))), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Info, null, tint = Color.White, modifier = Modifier.size(100.dp))
            Text("CITIZENCARE", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

// --- SCREEN 2: DASHBOARD ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavHostController, viewModel: CitizenViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val history by viewModel.complaintHistory.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showLoginDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchVisible by remember { mutableStateOf(false) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Box(Modifier.fillMaxWidth().height(160.dp).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AccountCircle, null, tint = Color.White, modifier = Modifier.size(60.dp))
                        Text(if (uiState.isLoggedIn) uiState.userName else "Guest", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                NavigationDrawerItem(label = { Text("Utama") }, selected = false, onClick = { scope.launch { drawerState.close() } }, icon = { Icon(Icons.Default.Home, null) })
                NavigationDrawerItem(label = { Text("Statistik Saya") }, selected = false, onClick = { scope.launch { drawerState.close() }; navController.navigate("stats") }, icon = { Icon(Icons.Default.BarChart, null) })
                if (uiState.isLoggedIn) {
                    NavigationDrawerItem(label = { Text("Log Keluar", color = Color.Red) }, selected = false, onClick = { viewModel.logout(); scope.launch { drawerState.close() } }, icon = { Icon(Icons.Default.ExitToApp, null, tint = Color.Red) })
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("CITIZENCARE", fontWeight = FontWeight.Black) },
                    navigationIcon = { IconButton(onClick = { scope.launch { drawerState.open() } }) { Icon(Icons.Default.Menu, null) } },
                    actions = { IconButton(onClick = { isSearchVisible = !isSearchVisible }) { Icon(Icons.Default.Search, null) } }
                )
            }
        ) { padding ->
            LazyColumn(Modifier.padding(padding).fillMaxSize()) {
                item {
                    Card(Modifier.padding(16.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Face, null)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Hi, ${if (uiState.isLoggedIn) uiState.userName else "Pengguna"}!", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("Jom lapor untuk persekitaran yang lebih selamat.")
                            }
                        }
                    }
                }
                if (isSearchVisible) {
                    item {
                        OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), placeholder = { Text("Cari aduan...") }, shape = RoundedCornerShape(12.dp))
                    }
                }
                item { SlidingBanner() }
                item {
                    Button(onClick = { if(uiState.isLoggedIn) navController.navigate("form") else showLoginDialog = true }, modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp), shape = RoundedCornerShape(16.dp)) { Text("HANTAR ADUAN BARU", fontWeight = FontWeight.Bold) }
                }
                item { Text("Aduan Terkini", Modifier.padding(16.dp), fontWeight = FontWeight.Black, fontSize = 18.sp) }
                items(history.filter { it.problem.contains(searchQuery, true) }.reversed()) { aduan -> AduanCard(aduan) }
            }
        }
    }
    if (showLoginDialog) {
        var nameInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showLoginDialog = false },
            title = { Text("Log Masuk") },
            text = { OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Nama Penuh") }) },
            confirmButton = { Button(onClick = { viewModel.login(nameInput); showLoginDialog = false }) { Text("Masuk") } }
        )
    }
}

// --- SCREEN 3: FORM ---
@Composable
fun ComplaintFormScreen(navController: NavHostController, viewModel: CitizenViewModel) {
    var loc by remember { mutableStateOf("") }
    var prob by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) }
        Text("Borang Aduan", fontSize = 28.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("Lokasi Kejadian") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = prob, onValueChange = { prob = it }, label = { Text("Masalah") }, modifier = Modifier.fillMaxWidth().height(150.dp))
        Spacer(Modifier.height(16.dp))
        Button(onClick = { navController.navigate("upload") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Camera, null); Text(" Lampirkan Gambar") }
        Spacer(Modifier.weight(1f))
        Button(onClick = { if(loc.isNotEmpty() && prob.isNotEmpty()) { viewModel.updateData(uiState.userName, loc, prob); navController.navigate("details") } }, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("HANTAR SEKARANG", fontWeight = FontWeight.Bold) }
    }
}

// --- SCREEN 4: UPLOAD PREVIEW ---
@Composable
fun UploadImageScreen(navController: NavHostController) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) }
            Text("Preview Gambar", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(30.dp))
        Box(Modifier.size(280.dp).clip(RoundedCornerShape(20.dp)).background(Color.LightGray), contentAlignment = Alignment.Center) {
            Image(painter = painterResource(id = R.drawable.logo), contentDescription = null, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = { navController.popBackStack() }, Modifier.fillMaxWidth()) { Text("Simpan Gambar") }
    }
}

// --- SCREEN 5: SUCCESS ---
@Composable
fun DetailsScreen(navController: NavHostController, viewModel: CitizenViewModel) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF10B981), modifier = Modifier.size(100.dp))
        Text("BERJAYA!", fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text("Aduan anda telah direkodkan dalam sistem.", textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Button(onClick = { navController.navigate("dashboard") { popUpTo("dashboard") { inclusive = true } } }) { Text("Kembali ke Dashboard") }
    }
}

// --- SCREEN 6: STATS ---
@Composable
fun StatsScreen(navController: NavHostController, viewModel: CitizenViewModel) {
    val total by viewModel.totalComplaints.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) }
            Text("Profil & Statistik", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(30.dp))
        Icon(Icons.Default.AccountCircle, null, Modifier.size(100.dp), tint = MaterialTheme.colorScheme.primary)
        Text(if(uiState.isLoggedIn) uiState.userName else "Guest User", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(40.dp))
        Card(Modifier.fillMaxWidth().height(120.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("JUMLAH REKOD ADUAN", fontWeight = FontWeight.Bold)
                Text("$total", fontSize = 48.sp, fontWeight = FontWeight.Black)
            }
        }
        Spacer(Modifier.weight(1f))
        Text("Dikuasakan oleh CitizenCare ViewModel", fontSize = 12.sp, color = Color.Gray)
    }
}

// --- KOMPONEN: BANNER INTERAKTIF ---
@Composable
fun SlidingBanner() {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val tipsTitle = listOf("Lapor Segera!", "Keselamatan Jalan", "Kebersihan Bandar")
    val tipsDescription = listOf(
        "Lapor kerosakan paip atau elektrik segera untuk elakkan pembaziran.",
        "Pastikan anda selamat semasa mengambil gambar kerosakan di jalan raya.",
        "Parit tersumbat punca banjir. Pastikan sampah dibuang dengan betul."
    )
    val imgs = listOf(R.drawable.logo, R.drawable.logo, R.drawable.logo)
    var showDialog by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while(true) { delay(5000); pagerState.animateScrollToPage((pagerState.currentPage + 1) % 3) }
    }

    Column {
        HorizontalPager(state = pagerState, modifier = Modifier.padding(16.dp).height(180.dp).clip(RoundedCornerShape(20.dp)).clickable { selectedIndex = pagerState.currentPage; showDialog = true }) { page ->
            Box {
                Image(painter = painterResource(id = imgs[page]), contentDescription = null, modifier = Modifier.fillMaxSize().background(Color.Gray), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.8f)))))
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text("Tips #${page + 1}", color = Color.White, fontSize = 12.sp)
                    Text(tipsTitle[page], color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Klik untuk info lanjut >", color = Color.LightGray, fontSize = 10.sp)
                }
            }
        }
        if (showDialog) {
            AlertDialog(onDismissRequest = { showDialog = false }, title = { Text(tipsTitle[selectedIndex]) }, text = { Text(tipsDescription[selectedIndex]) }, confirmButton = { TextButton(onClick = { showDialog = false }) { Text("Faham") } })
        }
    }
}

@Composable
fun AduanCard(aduan: ComplaintData) {
    var expanded by remember { mutableStateOf(false) }
    val statusColor = when(aduan.status) { "Selesai" -> Color(0xFF10B981); "Dalam Siasatan" -> Color(0xFF3B82F6); else -> Color(0xFFF59E0B) }
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).animateContentSize().clickable { expanded = !expanded }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) { Text(aduan.problem, fontWeight = FontWeight.Black, fontSize = 16.sp); Text(aduan.location, fontSize = 12.sp) }
                Surface(color = statusColor, shape = RoundedCornerShape(8.dp)) { Text(aduan.status, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
            if (expanded) {
                Spacer(Modifier.height(8.dp)); HorizontalDivider()
                Text("Pengadu: ${aduan.userName}", Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold)
                Text("Laporan ini sedang diproses oleh pihak berkuasa tempatan.", fontSize = 12.sp)
            }
        }
    }
}