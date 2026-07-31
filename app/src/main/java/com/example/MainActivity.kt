package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.database.AppDatabase
import com.example.core.database.repository.BusinessRepository
import com.example.core.engine.FakeModelEngine
import com.example.core.engine.LiteRTLMEngine
import com.example.core.files.LocalKnowledgeRepositoryImpl
import com.example.core.preferences.SwaPilotPreferences
import com.example.core.voice.VoiceManager
import com.example.feature.knowledge.KnowledgeScreen
import com.example.feature.knowledge.KnowledgeViewModel
import com.example.feature.onboarding.OnboardingScreen
import com.example.feature.operate.OperateScreen
import com.example.feature.operate.OperateViewModel
import com.example.feature.records.RecordsScreen
import com.example.feature.records.RecordsViewModel
import com.example.feature.settings.SettingsScreen
import com.example.feature.settings.SettingsViewModel
import com.example.feature.workflows.WorkflowsScreen
import com.example.feature.workflows.WorkflowsViewModel
import com.example.ui.theme.SwaAcidLime
import com.example.ui.theme.SwaBackground
import com.example.ui.theme.SwaCardBorder
import com.example.ui.theme.SwaMutedText
import com.example.ui.theme.SwaPilotTheme
import com.example.ui.theme.SwaSurface
import com.example.ui.theme.SwaWarmOffWhite

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Onboarding : Screen("onboarding", "Onboarding", Icons.Default.Start)
    object Operate : Screen("operate", "Operate", Icons.Default.Terminal)
    object Workflows : Screen("workflows", "Workflows", Icons.Default.AccountTree)
    object Records : Screen("records", "Records", Icons.Default.Storage)
    object Knowledge : Screen("knowledge", "Knowledge", Icons.Default.MenuBook)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SwaPilotTheme {
                SwaPilotApp()
            }
        }
    }
}

@Composable
fun SwaPilotApp() {
    val context = LocalContext.current
    val navController = rememberNavController()

    // Instantiate Repositories and Helpers
    val db = remember { AppDatabase.getInstance(context) }
    val businessRepo = remember { BusinessRepository(db) }
    val preferences = remember { SwaPilotPreferences(context) }
    val knowledgeRepo = remember { LocalKnowledgeRepositoryImpl(context, businessRepo) }
    val voiceManager = remember { VoiceManager(context) }

    val fakeEngine = remember { FakeModelEngine(context.filesDir) }
    val modelEngine = remember { LiteRTLMEngine(context, fakeEngine) }

    val isOnboardingCompleted by preferences.isOnboardingCompleted.collectAsStateWithLifecycle(initialValue = false)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavScreens = listOf(
        Screen.Operate,
        Screen.Workflows,
        Screen.Records,
        Screen.Knowledge,
        Screen.Settings
    )

    val showBottomBar = currentRoute in bottomNavScreens.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SwaSurface,
                    contentColor = SwaWarmOffWhite,
                    modifier = Modifier.border(1.dp, SwaCardBorder)
                ) {
                    bottomNavScreens.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.label,
                                    tint = if (selected) SwaAcidLime else SwaMutedText
                                )
                            },
                            label = {
                                Text(
                                    text = screen.label.uppercase(),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) SwaAcidLime else SwaMutedText
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = SwaBackground
                            ),
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        },
        containerColor = SwaBackground
    ) { innerPadding ->
        val startDestination = if (isOnboardingCompleted) Screen.Operate.route else Screen.Onboarding.route

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onCompleteOnboarding = {
                        navController.navigate(Screen.Operate.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Operate.route) {
                val vm: OperateViewModel = viewModel(
                    factory = OperateViewModel.Factory(businessRepo, modelEngine, knowledgeRepo, voiceManager)
                )
                OperateScreen(
                    viewModel = vm,
                    onNavigateToRoute = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Workflows.route) {
                val vm: WorkflowsViewModel = viewModel(
                    factory = WorkflowsViewModel.Factory(businessRepo)
                )
                WorkflowsScreen(viewModel = vm)
            }

            composable(Screen.Records.route) {
                val vm: RecordsViewModel = viewModel(
                    factory = RecordsViewModel.Factory(businessRepo)
                )
                RecordsScreen(viewModel = vm)
            }

            composable(Screen.Knowledge.route) {
                val vm: KnowledgeViewModel = viewModel(
                    factory = KnowledgeViewModel.Factory(knowledgeRepo)
                )
                KnowledgeScreen(viewModel = vm)
            }

            composable(Screen.Settings.route) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.Factory(businessRepo, modelEngine, preferences)
                )
                SettingsScreen(viewModel = vm)
            }
        }
    }
}
