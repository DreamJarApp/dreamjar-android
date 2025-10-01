package app.dreamjar.ui.layout

import android.content.Intent
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.dreamjar.QuickSaveActivity
import app.dreamjar.model.DreamEntity
import app.dreamjar.model.MissionEntity
import app.dreamjar.viewmodel.DashboardViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Play the animation once per cold start
private var summaryAnimationPlayed = false

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = viewModel()) {
    val dreams by viewModel.dreams.collectAsState()
    val missions by viewModel.missions.collectAsState()
    val rainyDay by viewModel.rainyDay.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val drawerItems = listOf(
        "Insights" to Icons.Default.ShowChart,
        "Archive" to Icons.Default.Archive,
        "Backup" to Icons.Default.Cloud,
        "Help" to Icons.Default.Info
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(24.dp))
                Text(
                    "DreamJar Menu",
                    modifier = Modifier.padding(start = 16.dp, bottom = 12.dp),
                    fontWeight = FontWeight.Bold
                )
                drawerItems.forEach { (label, icon) ->
                    NavigationDrawerItem(
                        label = { Text(label) },
                        icon = { Icon(icon, contentDescription = label) },
                        selected = false,
                        onClick = { /* TODO */ },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Dashboard") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF1565C0),
                        titleContentColor = Color.White
                    )
                )
            },
            bottomBar = { BottomNavigationBar() }
        ) { innerPadding ->
            val standaloneDreams = dreams.filter { it.missionId == null && !it.isRainyFund }

            if (missions.isEmpty() && standaloneDreams.isEmpty() && rainyDay == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color(0xFFF5F5F5)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Everybody has dreams,\nlog yours here and let's make it real together ✨")
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color(0xFFF5F5F5))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    SummarySectionFlat(dreams = dreams, savedToday = 250) { /* TODO */ }

                    Spacer(modifier = Modifier.height(16.dp))

                    QuickActionsSection(
                        onQuickSave = {
                            val intent = Intent(context, QuickSaveActivity::class.java)
                            context.startActivity(intent)
                        },
                        onTransfer = { /* TODO */ },
                        onAddDream = { /* TODO: navigate to AddDreamActivity */ },
                        onHistory = { /* TODO: open History */ }
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Dreams & Missions", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(missions) { mission ->
                            MissionCard(mission = mission, elements = dreams.filter { it.missionId == mission.id })
                        }
                        items(standaloneDreams) { dream ->
                            DreamCard(dream = dream, modifier = Modifier.width(220.dp))
                        }
                        rainyDay?.let { rainy ->
                            item { RainyDayCard(rainy, modifier = Modifier.width(220.dp)) }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    AnalysisSection(onClick = { /* TODO: navigate to full analysis screen */ })
                }
            }
        }
    }
}

/* ----------------- Summary Section ----------------- */

@Composable
fun SummarySectionFlat(dreams: List<DreamEntity>, savedToday: Int, onClick: () -> Unit) {
    val totalSaved = dreams.sumOf { it.savedAmount }
    val totalDreams = dreams.size
    val totalTarget = dreams.sumOf { it.targetAmount }

    val initialTarget = if (!summaryAnimationPlayed) 0 else totalSaved.toInt()
    val animTarget = rememberSaveable { mutableStateOf(initialTarget) }
    val animatedValue by animateIntAsState(
        targetValue = animTarget.value,
        animationSpec = tween(600, easing = LinearOutSlowInEasing)
    )

    LaunchedEffect(Unit) {
        if (!summaryAnimationPlayed) {
            animTarget.value = totalSaved.toInt()
            summaryAnimationPlayed = true
        } else {
            animTarget.value = totalSaved.toInt()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onClick() }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "₹$animatedValue",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1565C0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            SmallStat("Dreams", "$totalDreams")
            EngravedDivider()
            SmallStat("Needed", "₹$totalTarget")
            EngravedDivider()
            SmallStat("Saved Today", "₹$savedToday")
        }
    }
}

@Composable fun SmallStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 6.dp)) {
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
    }
}

@Composable fun EngravedDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .height(20.dp)
            .width(1.5.dp)
            .background(Color.Gray.copy(alpha = 0.28f))
    )
}

/* ----------------- Dream / Mission / Rainy Cards ----------------- */

@Composable
fun DreamCard(dream: DreamEntity, modifier: Modifier = Modifier) {
    val progress = if (dream.targetAmount > 0) dream.savedAmount.toFloat() / dream.targetAmount else 0f
    var mode by remember { mutableStateOf(0) }

    Card(
        modifier = modifier.height(220.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(dream.name, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                Text("Cost: ₹${dream.targetAmount}", fontSize = 12.sp, color = Color.Gray)
                dream.targetDateIso?.let { Text("Target Date: $it", fontSize = 12.sp, color = Color.Gray) }
            }
            Box(
                modifier = Modifier.size(90.dp).align(Alignment.CenterHorizontally).clickable { mode = (mode + 1) % 3 },
                contentAlignment = Alignment.Center
            ) {
                when (mode) {
                    0 -> CircularProgressIndicator(progress = progress, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFF1565C0), trackColor = Color(0xFFE3F2FD))
                    1 -> CircularProgressIndicator(progress = progress, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFF2E7D32), trackColor = Color(0xFFE8F5E9))
                    2 -> CircularProgressIndicator(progress = progress, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFF1565C0), trackColor = Color(0xFF7F2B0A))
                }
                when (mode) {
                    0 -> Text("${(progress * 100).roundToInt()}%", fontSize = 12.sp)
                    1 -> Text("₹${dream.savedAmount}", fontSize = 12.sp)
                    2 -> Text("₹${dream.targetAmount - dream.savedAmount}", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable fun MissionCard(mission: MissionEntity, elements: List<DreamEntity>) {
    val saved = elements.sumOf { it.savedAmount }
    val target = elements.sumOf { it.targetAmount }
    val progress = if (target > 0) saved.toFloat() / target else 0f
    var mode by remember { mutableStateOf(0) }

    Card(
        modifier = Modifier.width(220.dp).height(220.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(mission.name, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                Text("Cost: ₹$target", fontSize = 12.sp, color = Color.Gray)
            }
            Box(
                modifier = Modifier.size(90.dp).align(Alignment.CenterHorizontally).clickable { mode = (mode + 1) % 3 },
                contentAlignment = Alignment.Center
            ) {
                when (mode) {
                    0 -> CircularProgressIndicator(progress = progress, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFF1565C0), trackColor = Color(0xFFE3F2FD))
                    1 -> CircularProgressIndicator(progress = progress, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFF2E7D32), trackColor = Color(0xFFE8F5E9))
                    2 -> CircularProgressIndicator(progress = progress, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFF1565C0), trackColor = Color(0xFF7F2B0A))
                }
                when (mode) {
                    0 -> Text("${(progress * 100).roundToInt()}%", fontSize = 12.sp)
                    1 -> Text("₹$saved", fontSize = 12.sp)
                    2 -> Text("₹${target - saved}", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun RainyDayCard(dream: DreamEntity, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(220.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            Column {
                Text("Rainy Day Fund", style = MaterialTheme.typography.titleMedium, color = Color.Black)
                Text("Saved so far", fontSize = 12.sp, color = Color.Gray)
            }
            Box(modifier = Modifier.size(90.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = 1f, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFF1565C0), trackColor = Color(0xFFE3F2FD))
                Text("₹${dream.savedAmount}", fontSize = 12.sp)
            }
        }
    }
}

/* ----------------- Quick Actions ----------------- */

@Composable
fun QuickActionsSection(
    onQuickSave: () -> Unit,
    onTransfer: () -> Unit,
    onAddDream: () -> Unit,
    onHistory: () -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            QuickActionButton(Icons.Default.Savings, "Quick Save", Modifier.weight(1f), onQuickSave)
            QuickActionButton(Icons.Default.SwapHoriz, "Transfer", Modifier.weight(1f), onTransfer)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            QuickActionButton(Icons.Default.Add, "Add Dream", Modifier.weight(1f), onAddDream)
            QuickActionButton(Icons.Default.History, "History", Modifier.weight(1f), onHistory)
        }
    }
}

@Composable
fun QuickActionButton(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.padding(4.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = Color(0xFF1565C0), modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, fontSize = 14.sp, color = Color.Black)
        }
    }
}

/* ----------------- Bottom Navigation ----------------- */

@Composable
fun BottomNavigationBar() {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = true,
            onClick = { /* TODO: Dashboard */ },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = false,
            onClick = { /* TODO: Badges */ },
            icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Badges") },
            label = { Text("Badges") }
        )
        NavigationBarItem(
            selected = false,
            onClick = { /* TODO: Settings */ },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") }
        )
    }
}

/* ----------------- Analysis Snapshot Section ----------------- */

@Composable
fun AnalysisSection(onClick: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Text("Analysis", style = MaterialTheme.typography.titleMedium, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))
        Text("• Categories: Food, Gadgets, etc.", fontSize = 12.sp, color = Color.Gray)
        Text("• Top category: Food (₹1200)", fontSize = 12.sp, color = Color.Gray)
        Text("• Savings this week: ₹5000", fontSize = 12.sp, color = Color.Gray)
    }
}
