// L1v3 — MainLayout
// Now uses DashboardLayout() (L2v1) for Home tab instead of placeholder.

package app.dreamjar.ui.layout

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import app.dreamjar.ui.layout.DashboardScreen
import kotlinx.coroutines.launch
//import app.dreamjar.ui.layout.Dshbor  // ✅ bring in real Dashboard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout() {
    val bottomItems = listOf(
        BottomNavItem("Home", Icons.Filled.Home),
        BottomNavItem("Insights", Icons.Filled.List),
        BottomNavItem("Badges", Icons.Filled.Star)
    )
    val drawerItems = listOf(
        DrawerNavItem("Settings", Icons.Filled.Settings),
        DrawerNavItem("Tutorial", Icons.Filled.Info),
        DrawerNavItem("Donate", Icons.Filled.Favorite),
        DrawerNavItem("Backup & Restore", Icons.Filled.Archive),
        DrawerNavItem("About", Icons.Filled.Info)
    )

    var selectedBottomIndex by remember { mutableStateOf(0) }
    var selectedDrawer by remember { mutableStateOf<DrawerNavItem?>(null) }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "DreamJar Menu",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
                drawerItems.forEach { item ->
                    NavigationDrawerItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = selectedDrawer == item,
                        onClick = {
                            selectedDrawer = item
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        },
        drawerState = drawerState
    ) {
        Scaffold(
            topBar = {
                SmallTopAppBar(
                    title = { Text("DreamJar") },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch { drawerState.open() }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    bottomItems.forEachIndexed { index, item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selectedBottomIndex == index,
                            onClick = { selectedBottomIndex = index }
                        )
                    }
                }
            }
        ) { innerPadding ->
            when (selectedDrawer?.label ?: bottomItems[selectedBottomIndex].label) {
                "Home" -> DashboardScreen()  // ✅ now real dashboard
                "Insights" -> InsightsScreen(modifier = Modifier.padding(innerPadding))
                "Badges" -> BadgesScreen(modifier = Modifier.padding(innerPadding))
                "Settings" -> SettingsScreen(modifier = Modifier.padding(innerPadding))
                "Tutorial" -> TutorialScreen(modifier = Modifier.padding(innerPadding))
                "Donate" -> DonateScreen(modifier = Modifier.padding(innerPadding))
                "Backup & Restore" -> BackupScreen(modifier = Modifier.padding(innerPadding))
                "About" -> AboutScreen(modifier = Modifier.padding(innerPadding))
                else -> DashboardScreen()
            }
        }
    }
}

// --- Bottom navigation item ---
data class BottomNavItem(val label: String, val icon: ImageVector)

// --- Drawer navigation item ---
data class DrawerNavItem(val label: String, val icon: ImageVector)

// --- Placeholder screens (except Dashboard) ---
@Composable
fun InsightsScreen(modifier: Modifier = Modifier) {
    Text("Insights (Analytics)", modifier = modifier.padding(16.dp))
}

@Composable
fun BadgesScreen(modifier: Modifier = Modifier) {
    Text("Badges (Achievements)", modifier = modifier.padding(16.dp))
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    Text("Settings", modifier = modifier.padding(16.dp))
}

@Composable
fun TutorialScreen(modifier: Modifier = Modifier) {
    Text("Tutorial (How to use DreamJar)", modifier = modifier.padding(16.dp))
}

@Composable
fun DonateScreen(modifier: Modifier = Modifier) {
    Text("Donate / Support DreamJar", modifier = modifier.padding(16.dp))
}

@Composable
fun BackupScreen(modifier: Modifier = Modifier) {
    Text("Backup & Restore", modifier = modifier.padding(16.dp))
}

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    Text("About DreamJar", modifier = modifier.padding(16.dp))
}
