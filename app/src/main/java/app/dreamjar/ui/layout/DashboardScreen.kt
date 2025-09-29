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
import kotlinx.coroutines.launch
import app.dreamjar.helper.DashboardHelper
import app.dreamjar.model.Dream
import app.dreamjar.QuickSaveActivity
import kotlin.math.roundToInt

// Flag so total saved animation plays only once per cold start
private var summaryAnimationPlayed = false

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    val dreams = DashboardHelper.getDreams()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Sidebar (drawer) items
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
                        onClick = { /* TODO: navigate */ },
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
            if (dreams.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color(0xFFF5F5F5)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Everybody has dreams,\nlog yours here and let's make it real together ✨",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color(0xFFF5F5F5))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    SummarySectionFlat(dreams = dreams, savedToday = 250) { /* clicking summary -> TODO */ }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quick actions (Quick Save now opens QuickSaveActivity)
                    QuickActionsSection(
                        onQuickSave = {
                            val intent = Intent(context, QuickSaveActivity::class.java)
                            context.startActivity(intent)
                        },
                        onTransfer = { /* TODO */ },
                        onAnalysis = { /* TODO */ },
                        onAchievements = { /* TODO */ }
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Dreams", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(dreams) { dream ->
                            DreamCard(
                                dream = dream,
                                modifier = Modifier.width(220.dp),
                                onMoreClick = { dreamId ->
                                    // TODO: open dream details
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionsSection(
    onQuickSave: () -> Unit,
    onTransfer: () -> Unit,
    onAnalysis: () -> Unit,
    onAchievements: () -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            QuickActionButton(Icons.Default.Savings, "Quick Save", Modifier.weight(1f), onClick = onQuickSave)
            QuickActionButton(Icons.Default.SwapHoriz, "Transfer", Modifier.weight(1f), onClick = onTransfer)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            QuickActionButton(Icons.Default.BarChart, "Analysis", Modifier.weight(1f), onClick = onAnalysis)
            QuickActionButton(Icons.Default.EmojiEvents, "Achievements", Modifier.weight(1f), onClick = onAchievements)
        }
    }
}

@Composable
fun QuickActionButton(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        modifier = modifier
            .padding(4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = Color(0xFF1565C0), modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, fontSize = 14.sp, color = Color.Black)
        }
    }
}

// ----------------- SummarySectionFlat, SmallStat, EngravedDivider, DreamCard, BottomNavigationBar -----------------

@Composable
fun SummarySectionFlat(dreams: List<Dream>, savedToday: Int, onClick: () -> Unit) {
    val totalSaved = dreams.sumOf { it.saved }
    val totalDreams = dreams.size
    val totalTarget = dreams.sumOf { it.target }

    val initialTarget = if (!summaryAnimationPlayed) 0 else totalSaved
    val animTarget = rememberSaveable { mutableStateOf(initialTarget) }
    val animatedValue by animateIntAsState(
        targetValue = animTarget.value,
        animationSpec = tween(durationMillis = 600, easing = LinearOutSlowInEasing)
    )

    LaunchedEffect(Unit) {
        if (!summaryAnimationPlayed) {
            animTarget.value = totalSaved
            summaryAnimationPlayed = true
        } else {
            animTarget.value = totalSaved
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onClick() } // whole block clickable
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
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmallStat("Dreams", "$totalDreams")
            EngravedDivider()
            SmallStat("Needed", "₹$totalTarget")
            EngravedDivider()
            SmallStat("Saved Today", "₹$savedToday")
        }
    }
}

@Composable
fun SmallStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 6.dp)) {
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
    }
}

@Composable
fun EngravedDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .height(20.dp)
            .width(1.5.dp)
            .background(Color.Gray.copy(alpha = 0.28f))
    )
}

@Composable
fun DreamCard(dream: Dream, modifier: Modifier = Modifier, onMoreClick: (Int) -> Unit = {}) {
    val progress = if (dream.target > 0) dream.saved.toFloat() / dream.target else 0f
    var mode by remember { mutableStateOf(0) }

    Card(
        modifier = modifier.height(220.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(dream.name, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                Text("Cost: ₹${dream.target}", fontSize = 12.sp, color = Color.Gray)
                dream.targetDate?.let {
                    Text("Target Date: $it", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Box(
                modifier = Modifier
                    .size(90.dp)
                    .align(Alignment.CenterHorizontally)
                    .clickable { mode = (mode + 1) % 3 },
                contentAlignment = Alignment.Center
            ) {
                when (mode) {
                    0 -> {
                        CircularProgressIndicator(progress = progress, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFF1565C0), trackColor = Color(0xFFE3F2FD))
                        Text("${(progress * 100).roundToInt()}%", fontSize = 12.sp, color = Color.Black)
                    }
                    1 -> {
                        CircularProgressIndicator(progress = progress, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFF2E7D32), trackColor = Color(0xFFE8F5E9))
                        Text("₹${dream.saved}", fontSize = 12.sp, color = Color.Black)
                    }
                    2 -> {
                        CircularProgressIndicator(progress = progress, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFF1565C0), trackColor = Color(0xFF7F2B0A))
                        Text("₹${dream.target - dream.saved}", fontSize = 12.sp, color = Color.Black)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = { onMoreClick(dream.id) }) {
                    Text("More", fontSize = 12.sp, color = Color(0xFF1565C0))
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar() {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = true,
            onClick = { /* TODO: navigate */ },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = false,
            onClick = { /* TODO */ },
            icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Badges") },
            label = { Text("Badges") }
        )
        NavigationBarItem(
            selected = false,
            onClick = { /* TODO */ },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") }
        )
    }
}
