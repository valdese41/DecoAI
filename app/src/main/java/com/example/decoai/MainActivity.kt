package com.example.decoai

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.decoai.navigation.Screen
import com.example.decoai.navigation.bottomNavItems
import com.example.decoai.screens.CreateScreen
import com.example.decoai.screens.DashboardScreen
import com.example.decoai.screens.FavoritesScreen
import com.example.decoai.screens.HistoryScreen
import com.example.decoai.screens.LoginScreen
import com.example.decoai.screens.ProcessingScreen
import com.example.decoai.screens.ProfileScreen
import com.example.decoai.screens.RegisterScreen
import com.example.decoai.screens.ResultScreen
import com.example.decoai.screens.StyleSelectionScreen
import com.example.decoai.ui.theme.DecoAITheme
import com.example.decoai.ui.theme.DecoBlue
import com.example.decoai.ui.theme.NavyLight
import com.example.decoai.ui.theme.TextDarkGray
import com.example.decoai.viewmodel.AuthViewModel
import com.example.decoai.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            val viewModel: MainViewModel = viewModel()

            val authViewModel: AuthViewModel = viewModel()

            val navController = rememberNavController()

            val context = LocalContext.current

            // =========================
            // CÁMARA
            // =========================

            val cameraLauncher =
                rememberLauncherForActivityResult(
                    contract =
                        ActivityResultContracts.TakePicture()
                ) { success ->

                    if (success) {

                        viewModel.onImageCaptured(true)

                        Toast.makeText(
                            context,
                            "Imagen capturada",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            // =========================
            // PERMISO CÁMARA
            // =========================

            val permissionLauncher =
                rememberLauncherForActivityResult(
                    contract =
                        ActivityResultContracts.RequestPermission()
                ) { isGranted ->

                    if (isGranted) {

                        val uri =
                            viewModel.createPhotoUri(context)

                        uri?.let {

                            cameraLauncher.launch(it)
                        }

                    } else {

                        Toast.makeText(
                            context,
                            "Permiso de cámara denegado",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

            // =========================
            // GALERÍA
            // =========================

            val galleryLauncher =
                rememberLauncherForActivityResult(
                    contract =
                        ActivityResultContracts.GetContent()
                ) { uri ->

                    viewModel.onImageSelected(uri)

                    if (uri != null) {

                        Toast.makeText(
                            context,
                            "Imagen cargada",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            DecoAITheme {

                val navBackStackEntry by
                navController.currentBackStackEntryAsState()

                val currentDestination =
                    navBackStackEntry?.destination

                val showBottomBar =
                    authViewModel.isLoggedIn &&
                            bottomNavItems.any {

                                it.route ==
                                        currentDestination?.route
                            }

                Scaffold(

                    bottomBar = {

                        if (showBottomBar) {

                            NavigationBar(

                                containerColor = NavyLight,

                                contentColor = Color.White
                            ) {

                                bottomNavItems.forEach { screen ->

                                    val selected =
                                        currentDestination
                                            ?.hierarchy
                                            ?.any {

                                                it.route ==
                                                        screen.route
                                            } == true

                                    NavigationBarItem(

                                        icon = {

                                            screen.icon?.let {

                                                Icon(
                                                    imageVector = it,
                                                    contentDescription = null
                                                )
                                            }
                                        },

                                        label = {

                                            Text(screen.title)
                                        },

                                        selected = selected,

                                        onClick = {

                                            navController.navigate(
                                                screen.route
                                            ) {

                                                popUpTo(
                                                    navController.graph
                                                        .findStartDestination().id
                                                ) {

                                                    saveState = true
                                                }

                                                launchSingleTop = true

                                                restoreState = true
                                            }
                                        },

                                        colors =
                                            NavigationBarItemDefaults.colors(

                                                selectedIconColor =
                                                    DecoBlue,

                                                selectedTextColor =
                                                    DecoBlue,

                                                unselectedIconColor =
                                                    TextDarkGray,

                                                unselectedTextColor =
                                                    TextDarkGray,

                                                indicatorColor =
                                                    Color.Transparent
                                            )
                                    )
                                }
                            }
                        }
                    }

                ) { innerPadding ->

                    Box(
                        modifier =
                            Modifier.padding(innerPadding)
                    ) {

                        NavHost(

                            navController = navController,

                            startDestination =
                                if (authViewModel.isLoggedIn) {

                                    Screen.Home.route

                                } else {

                                    Screen.Login.route
                                },

                            modifier =
                                Modifier.fillMaxSize()

                        ) {

                            // =========================
                            // LOGIN
                            // =========================

                            composable(Screen.Login.route) {

                                LoginScreen(

                                    onLoginSuccess = { user, pass ->

                                        authViewModel.login(
                                            user,
                                            pass
                                        )
                                    },

                                    onNavigateToRegister = {

                                        navController.navigate(
                                            Screen.Register.route
                                        )
                                    },

                                    onNavigateToHome = {

                                        navController.navigate(
                                            Screen.Home.route
                                        ) {

                                            popUpTo(
                                                Screen.Login.route
                                            ) {

                                                inclusive = true
                                            }
                                        }
                                    }
                                )
                            }

                            // =========================
                            // REGISTER
                            // =========================

                            composable(Screen.Register.route) {

                                RegisterScreen(

                                    onRegister = {
                                            user,
                                            pass,
                                            conf ->

                                        authViewModel.register(
                                            user,
                                            pass,
                                            conf
                                        )
                                    },

                                    onNavigateBack = {

                                        navController.popBackStack()
                                    },

                                    onNavigateToHome = {

                                        navController.navigate(
                                            Screen.Home.route
                                        ) {

                                            popUpTo(
                                                Screen.Login.route
                                            ) {

                                                inclusive = true
                                            }
                                        }
                                    }
                                )
                            }

                            // =========================
                            // HOME
                            // =========================

                            composable(Screen.Home.route) {

                                DashboardScreen(

                                    userName =
                                        authViewModel.currentUserName,

                                    onStartDecorating = {

                                        navController.navigate(
                                            Screen.Create.route
                                        )
                                    }
                                )
                            }

                            // =========================
                            // CREATE
                            // =========================

                            composable(Screen.Create.route) {

                                CreateScreen(

                                    capturedImage =
                                        viewModel.capturedImage,

                                    selectedImageUri =
                                        viewModel.selectedImageUri,

                                    onTakePhoto = {

                                        val permissionCheck =
                                            ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.CAMERA
                                            )

                                        if (
                                            permissionCheck ==
                                            PackageManager.PERMISSION_GRANTED
                                        ) {

                                            val uri =
                                                viewModel.createPhotoUri(
                                                    context
                                                )

                                            uri?.let {

                                                cameraLauncher.launch(it)
                                            }

                                        } else {

                                            permissionLauncher.launch(
                                                Manifest.permission.CAMERA
                                            )
                                        }
                                    },

                                    onUploadPhoto = {

                                        galleryLauncher.launch(
                                            "image/*"
                                        )
                                    },

                                    onContinue = {

                                        navController.navigate(
                                            Screen.StyleSelection.route
                                        )
                                    }
                                )
                            }

                            // =========================
                            // STYLE SELECTION
                            // =========================

                            composable(
                                Screen.StyleSelection.route
                            ) {

                                StyleSelectionScreen(

                                    selectedStyle =
                                        viewModel.selectedStyle,

                                    selectedRoomType =
                                        viewModel.selectedRoomType,

                                    customPrompt =
                                        viewModel.customPrompt,

                                    onStyleSelected = {

                                        viewModel.selectStyle(it)
                                    },

                                    onRoomTypeSelected = {

                                        viewModel.selectRoomType(it)
                                    },

                                    onCustomPromptChanged = {

                                        viewModel.updateCustomPrompt(it)
                                    },

                                    onContinue = {

                                        navController.navigate(
                                            Screen.Processing.route
                                        )
                                    },

                                    onBack = {

                                        navController.popBackStack()
                                    }
                                )
                            }

                            // =========================
                            // PROCESSING
                            // =========================

                            composable(Screen.Processing.route) {

                                LaunchedEffect(Unit) {

                                    viewModel.startProcessing(
                                        context = context
                                    ) {

                                        navController.navigate(
                                            Screen.Result.route
                                        ) {

                                            popUpTo(
                                                Screen.Create.route
                                            )
                                        }
                                    }
                                }

                                ProcessingScreen(
                                    message =
                                        viewModel.processingMessage
                                )
                            }

                            // =========================
                            // RESULT
                            // =========================

                            composable(Screen.Result.route) {

                                val currentResult =
                                    viewModel.getCurrentResult()

                                ResultScreen(

                                    capturedImage =
                                        viewModel.capturedImage,

                                    selectedImageUri =
                                        viewModel.selectedImageUri,

                                    generatedBitmap =
                                        viewModel.generatedBitmap,

                                    aiResponse =
                                        viewModel.aiResponse,

                                    styleName =
                                        viewModel.selectedStyle?.name
                                            ?: "",

                                    isFavorite =
                                        currentResult?.isFavorite
                                            ?: false,

                                    onToggleFavorite = {

                                        currentResult?.let {

                                            viewModel.toggleFavorite(
                                                it.id
                                            )
                                        }
                                    },

                                    onBack = {

                                        viewModel.resetFlow()

                                        navController.popBackStack(
                                            Screen.Create.route,
                                            false
                                        )
                                    }
                                )
                            }

                            // =========================
                            // HISTORY
                            // =========================

                            composable(Screen.History.route) {

                                HistoryScreen(

                                    results =
                                        viewModel.historyResults,

                                    onDeleteItem = {

                                        viewModel.deleteHistoryItem(
                                            it
                                        )
                                    },

                                    onNavigateToCreate = {

                                        navController.navigate(
                                            Screen.Create.route
                                        )
                                    }
                                )
                            }

                            // =========================
                            // FAVORITES
                            // =========================

                            composable(Screen.Favorites.route) {

                                FavoritesScreen(

                                    results =
                                        viewModel.favoriteResults,

                                    onToggleFavorite = {

                                        viewModel.toggleFavorite(
                                            it
                                        )
                                    },

                                    onNavigateToCreate = {

                                        navController.navigate(
                                            Screen.Create.route
                                        )
                                    }
                                )
                            }

                            // =========================
                            // PROFILE
                            // =========================

                            composable(Screen.Profile.route) {

                                ProfileScreen(

                                    userName =
                                        authViewModel.currentUserName,

                                    redesignsCount =
                                        viewModel.historyResults.size,

                                    favoritesCount =
                                        viewModel.favoriteResults.size,

                                    stylesCount =
                                        viewModel.totalStylesTried,

                                    onLogout = {

                                        authViewModel.logout()

                                        navController.navigate(
                                            Screen.Login.route
                                        ) {

                                            popUpTo(0) {

                                                inclusive = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}