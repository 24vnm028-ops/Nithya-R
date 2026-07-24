package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BloodViewModel
import com.example.ui.components.DonorDetailModal
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.FindDonorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RegisterDonorScreen
import com.example.ui.screens.RequestsAndContactScreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LifeLinkTheme

enum class NavigationScreen(val title: String, val icon: ImageVector, val tag: String) {
    HOME("Home", Icons.Default.Home, "nav_home"),
    FIND("Find Donor", Icons.Default.Search, "nav_find"),
    REGISTER("Register", Icons.Default.AddCircle, "nav_register"),
    REQUESTS("Requests & FAQ", Icons.Default.MedicalServices, "nav_requests"),
    ADMIN("Admin", Icons.Default.AdminPanelSettings, "nav_admin")
}

class MainActivity : ComponentActivity() {

    private val viewModel: BloodViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            val selectedDonorForDetail by viewModel.selectedDonor.collectAsState()

            var selectedScreenIndex by remember { mutableIntStateOf(0) }
            val currentScreen = NavigationScreen.entries[selectedScreenIndex]

            LifeLinkTheme(darkTheme = isDarkMode) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "LifeLink",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp
                                )
                            },
                            actions = {
                                // Dark / Light Mode Toggle Button
                                IconButton(
                                    onClick = { viewModel.isDarkMode.value = !isDarkMode },
                                    modifier = Modifier.testTag("dark_mode_toggle_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Toggle Theme"
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = CrimsonPrimary,
                                actionIconContentColor = CrimsonPrimary
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp
                        ) {
                            NavigationScreen.entries.forEachIndexed { index, screen ->
                                val isSelected = selectedScreenIndex == index
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { selectedScreenIndex = index },
                                    icon = {
                                        Icon(
                                            imageVector = screen.icon,
                                            contentDescription = screen.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = screen.title,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = CrimsonPrimary,
                                        indicatorColor = CrimsonPrimary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(screen.tag)
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                            when (screen) {
                                NavigationScreen.HOME -> HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToFind = { selectedScreenIndex = 1 },
                                    onNavigateToRegister = { selectedScreenIndex = 2 },
                                    onNavigateToRequests = { selectedScreenIndex = 3 }
                                )
                                NavigationScreen.FIND -> FindDonorScreen(
                                    viewModel = viewModel,
                                    onViewProfile = { donor -> viewModel.selectDonorForDetail(donor) }
                                )
                                NavigationScreen.REGISTER -> RegisterDonorScreen(
                                    viewModel = viewModel,
                                    onSuccess = { selectedScreenIndex = 1 }
                                )
                                NavigationScreen.REQUESTS -> RequestsAndContactScreen(
                                    viewModel = viewModel
                                )
                                NavigationScreen.ADMIN -> AdminPanelScreen(
                                    viewModel = viewModel
                                )
                            }
                        }

                        // Donor Profile Modal Dialog Popup
                        if (selectedDonorForDetail != null) {
                            DonorDetailModal(
                                donor = selectedDonorForDetail!!,
                                onDismiss = { viewModel.selectDonorForDetail(null) }
                            )
                        }
                    }
                }
            }
        }
    }
}
