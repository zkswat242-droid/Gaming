package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppDestination
import com.example.ui.DataLoadState
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.screens.DeviceSettingsScreen
import com.example.ui.screens.GyroscopeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecoilTrainingScreen
import com.example.ui.screens.SensitivityScreen
import com.example.ui.theme.PubgAssistantTheme

private data class NavTabItem(
    val destination: AppDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryNavTabs = listOf(
    NavTabItem(AppDestination.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
    NavTabItem(AppDestination.SENSITIVITY, Icons.Rounded.Tune, Icons.Outlined.Tune),
    NavTabItem(AppDestination.GYROSCOPE, Icons.Rounded.ScreenRotation, Icons.Outlined.ScreenRotation),
    NavTabItem(AppDestination.RECOIL, Icons.Rounded.RadioButtonChecked, Icons.Outlined.RadioButtonChecked),
    NavTabItem(AppDestination.DEVICE, Icons.Rounded.PhoneAndroid, Icons.Outlined.PhoneAndroid)
)

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            PubgAssistantTheme {
                PubgAssistantApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun PubgAssistantApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Proper back-stack handling for secondary screens
    BackHandler(enabled = uiState.currentDestination != AppDestination.HOME) {
        viewModel.navigateTo(AppDestination.HOME)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        val isExpandedWidth = maxWidth >= 600.dp

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            topBar = {
                TacticalTopBar(
                    uiState = uiState,
                    onBackHome = { viewModel.navigateTo(AppDestination.HOME) },
                    onOpenProfile = { viewModel.navigateTo(AppDestination.PROFILE) }
                )
            },
            bottomBar = {
                if (!isExpandedWidth) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                        modifier = Modifier.border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    ) {
                        primaryNavTabs.forEach { tab ->
                            val selected = uiState.currentDestination == tab.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.destination.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.destination.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${tab.destination.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpandedWidth) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(vertical = 8.dp)
                    ) {
                        primaryNavTabs.forEach { tab ->
                            val selected = uiState.currentDestination == tab.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.destination.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.destination.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val constrainedModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)

                    when (val load = uiState.loadState) {
                        is DataLoadState.Loading -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Initializing Tactical Suite...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        is DataLoadState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Local Storage Error",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = load.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(16.dp))
                                NeonPrimaryButton(
                                    text = "Retry",
                                    icon = Icons.Rounded.Refresh,
                                    onClick = { viewModel.retryLoad() }
                                )
                            }
                        }

                        is DataLoadState.Ready -> {
                            AnimatedContent(
                                targetState = uiState.currentDestination,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "main_destination_switch",
                                modifier = constrainedModifier
                            ) { destination ->
                                when (destination) {
                                    AppDestination.HOME -> HomeScreen(
                                        uiState = uiState,
                                        onNavigate = viewModel::navigateTo,
                                        onCopyConfig = { viewModel.copyCurrentConfigToClipboard(context) }
                                    )

                                    AppDestination.SENSITIVITY -> SensitivityScreen(
                                        uiState = uiState,
                                        onUpdateProfile = viewModel::updateProfile,
                                        onApplyRecommended = viewModel::applyRecommendedAll,
                                        onSavePreset = viewModel::saveCustomPreset,
                                        onCopyConfig = { viewModel.copyCurrentConfigToClipboard(context) },
                                        onNavigateDevice = { viewModel.navigateTo(AppDestination.DEVICE) }
                                    )

                                    AppDestination.GYROSCOPE -> GyroscopeScreen(
                                        uiState = uiState,
                                        onUpdateProfile = viewModel::updateProfile,
                                        onApplyRecommendedGyro = viewModel::applyRecommendedGyro
                                    )

                                    AppDestination.RECOIL -> RecoilTrainingScreen(
                                        uiState = uiState,
                                        onToggleTimer = viewModel::toggleDrillTimer,
                                        onResetTimer = viewModel::resetDrillTimer,
                                        onCompleteRoutine = viewModel::markRoutineCompleted
                                    )

                                    AppDestination.DEVICE -> DeviceSettingsScreen(
                                        uiState = uiState,
                                        onSelectDevice = viewModel::selectDevice,
                                        onRefreshHardware = viewModel::refreshHardwareInfo,
                                        onToggleChecklistItem = viewModel::toggleChecklistItem
                                    )

                                    AppDestination.PROFILE -> ProfileScreen(
                                        uiState = uiState,
                                        onUpdateProfile = viewModel::updateProfile,
                                        onSavePreset = viewModel::saveCustomPreset,
                                        onApplyPreset = viewModel::applyPreset,
                                        onDeletePreset = viewModel::deletePreset,
                                        onCopyConfig = { viewModel.copyCurrentConfigToClipboard(context) },
                                        onResetSettings = viewModel::resetSettings
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TacticalTopBar(
    uiState: MainUiState,
    onBackHome: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val isProfile = uiState.currentDestination == AppDestination.PROFILE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (isProfile) {
                IconButton(
                    onClick = onBackHome,
                    modifier = Modifier.testTag("topbar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_app_icon_fg),
                    contentDescription = stringResource(R.string.cd_app_logo),
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            RoundedCornerShape(8.dp)
                        )
                )
                Spacer(Modifier.width(10.dp))
            }

            Column {
                Text(
                    text = if (isProfile) "USER PROFILE" else "PUBG ASSISTANT",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${uiState.selectedDevice.modelName} • ${uiState.hardware.activeRefreshRateHz}Hz",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Clickable Operator Avatar (48.dp touch target!)
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenProfile)
                .testTag("topbar_profile_button"),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_avatar_operator),
                contentDescription = stringResource(R.string.cd_open_profile),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (isProfile) 2.dp else 1.5.dp,
                        color = if (isProfile) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                        },
                        shape = CircleShape
                    )
            )
        }
    }
}
