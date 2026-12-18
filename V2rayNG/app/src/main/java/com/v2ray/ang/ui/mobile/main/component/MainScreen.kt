package com.v2ray.ang.ui.mobile.main.component

import android.content.ClipData
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.v2ray.ang.R
import com.v2ray.ang.core.LauncherManager
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.handler.SettingsChangeManager
import com.v2ray.ang.helper.QRCodeScanContract
import com.v2ray.ang.ui.mobile.LogcatScreen
import com.v2ray.ang.ui.mobile.RoutingEditActivity
import com.v2ray.ang.ui.mobile.RoutingSettingScreen
import com.v2ray.ang.ui.mobile.SettingsScreen
import com.v2ray.ang.ui.mobile.SubEditActivity
import com.v2ray.ang.ui.mobile.SubSettingScreen
import com.v2ray.ang.ui.mobile.compose.LocalDarkTheme
import com.v2ray.ang.ui.mobile.compose.LocalPrismSurface
import com.v2ray.ang.ui.mobile.compose.PrismMotion
import com.v2ray.ang.ui.mobile.compose.QRCodeDialog
import com.v2ray.ang.ui.mobile.compose.SubscriptionUpdateDialog
import com.v2ray.ang.ui.mobile.main.MainAction
import com.v2ray.ang.vm.LogcatViewModel
import com.v2ray.ang.vm.MainViewModel
import com.v2ray.ang.vm.RoutingSettingsViewModel
import com.v2ray.ang.vm.SettingsViewModel
import com.v2ray.ang.vm.SubscriptionsViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    mainViewModel: MainViewModel,
    onAction: (MainAction) -> Unit,
    onNavigate: (MainDestination) -> Unit,
) {
    val context = LocalContext.current
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val groups = uiState.groups
    val isLoading by mainViewModel.isLoading.collectAsStateWithLifecycle()
    val isRunning = uiState.isRunning
    val displayText = mainViewModel.formatStatus(uiState.status)
    val selectedGuid = uiState.selectedGuid
    val doubleColumnDisplay = uiState.doubleColumnDisplay
    val confirmRemove = uiState.confirmRemove
    val shareQRCodeBitmap = uiState.shareQRCodeBitmap

    val isDarkTheme = LocalDarkTheme.current
    val scope = rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    val searchQuery = uiState.searchQuery
    var showDelAllConfirm by remember { mutableStateOf(false) }
    var showDelDuplicateConfirm by remember { mutableStateOf(false) }
    var showDelInvalidConfirm by remember { mutableStateOf(false) }
    var showSubscriptionUpdateDialog by remember { mutableStateOf(false) }
    var showRemoveConfirm by rememberSaveable(stateSaver = ServerDeleteTarget.Saver) {
        mutableStateOf<ServerDeleteTarget?>(null)
    }

    var shareTarget by remember { mutableStateOf<Triple<String, ProfileItem, Boolean>?>(null) }
    val removeServer: (String, String) -> Unit = { guid, profileName ->
        if (confirmRemove) {
            showRemoveConfirm = ServerDeleteTarget(guid, profileName)
        } else {
            onAction(MainAction.RemoveServer(guid))
        }
    }

    // Embedded ViewModels for horizontal dock tabs (1: Subscriptions, 2: Routing, 3: Logcat, 4: Settings)
    val subscriptionsVm: SubscriptionsViewModel = viewModel()
    val routingVm: RoutingSettingsViewModel = viewModel()
    val logcatVm: LogcatViewModel = viewModel()
    val settingsVm: SettingsViewModel = viewModel()

    val routingQrScanner = rememberLauncherForActivityResult(QRCodeScanContract()) { text ->
        if (text != null) routingVm.importRulesets(text)
    }

    LifecycleResumeEffect(currentTab) {
        when (currentTab) {
            1 -> subscriptionsVm.reload()
            2 -> routingVm.reload()
            3 -> logcatVm.loadLogcat()
            4 -> settingsVm.refreshSystemVpnSettingsAvailability()
        }
        onPauseOrDispose { }
    }

    LaunchedEffect(currentTab) {
        when (currentTab) {
            0 -> {
                val restartService = SettingsChangeManager.consumeRestartService()
                val refreshGroups = SettingsChangeManager.consumeSetupGroupTab()
                mainViewModel.refreshUiSettings()
                if (refreshGroups) onAction(MainAction.RefreshGroups)
                if (restartService) LauncherManager.restartService(context)
            }
            1 -> subscriptionsVm.reload()
            2 -> routingVm.reload()
            3 -> logcatVm.loadLogcat()
            4 -> settingsVm.refreshSystemVpnSettingsAvailability()
        }
    }

    // Pressing system back on non-home tabs slides back to Servers tab
    BackHandler(enabled = currentTab != 0) {
        currentTab = 0
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { groups.size.coerceAtLeast(1) }
    )

    LaunchedEffect(groups, uiState.selectedGroupId) {
        if (groups.isEmpty()) return@LaunchedEffect
        val selectedIndex = groups.indexOfFirst { it.id == uiState.selectedGroupId }
            .takeIf { it >= 0 } ?: 0
        if (!pagerState.isScrollInProgress && pagerState.settledPage != selectedIndex) {
            pagerState.scrollToPage(selectedIndex)
        }
    }

    val latestGroups by rememberUpdatedState(groups)
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val bottomBarHeight = with(LocalDensity.current) { bottomBarHeightPx.toDp() }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                val currentGroups = latestGroups
                if (page in currentGroups.indices) {
                    onAction(MainAction.SelectGroup(currentGroups[page].id))
                }
            }
    }

    MainDialogs(
        showDelAllConfirm = showDelAllConfirm,
        onDismissDelAll = { showDelAllConfirm = false },
        onConfirmDelAll = { showDelAllConfirm = false; onAction(MainAction.RemoveAllServers) },
        showDelDuplicateConfirm = showDelDuplicateConfirm,
        onDismissDelDuplicate = { showDelDuplicateConfirm = false },
        onConfirmDelDuplicate = { showDelDuplicateConfirm = false; onAction(MainAction.RemoveDuplicateServers) },
        showDelInvalidConfirm = showDelInvalidConfirm,
        onDismissDelInvalid = { showDelInvalidConfirm = false },
        onConfirmDelInvalid = { showDelInvalidConfirm = false; onAction(MainAction.RemoveInvalidServers) },
        showRemoveConfirm = showRemoveConfirm,
        onDismissRemove = { showRemoveConfirm = null },
        onConfirmRemove = { guid -> showRemoveConfirm = null; onAction(MainAction.RemoveServer(guid)) }
    )

    if (shareTarget != null) {
        val (guid, profile, more) = shareTarget!!
        ShareMethodDialog(
            guid = guid,
            profile = profile,
            more = more,
            onDismiss = { shareTarget = null },
            onAction = onAction,
            onRemove = removeServer,
        )
    }
    if (shareQRCodeBitmap != null) {
        QRCodeDialog(bitmap = shareQRCodeBitmap, onDismiss = { onAction(MainAction.DismissQRCodeDialog) })
    }
    if (showSubscriptionUpdateDialog) {
        SubscriptionUpdateDialog(
            onLoadingStateChanged = { loading -> mainViewModel.setLoading(loading) },
            onUpdated = {
                onAction(MainAction.RefreshGroups)
                mainViewModel.refreshSelectedGuid()
            },
            onDismiss = { showSubscriptionUpdateDialog = false }
        )
    }

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = {
                val forward = targetState > initialState
                val animSpec = tween<androidx.compose.ui.unit.IntOffset>(
                    durationMillis = PrismMotion.CommonMs,
                    easing = PrismMotion.DeckEasing,
                )
                val fadeSpec = tween<Float>(durationMillis = PrismMotion.MidMs)
                (slideInHorizontally(animationSpec = animSpec) { width ->
                    if (forward) width else -width
                } + fadeIn(fadeSpec)) togetherWith (slideOutHorizontally(animationSpec = animSpec) { width ->
                    if (forward) -width / 3 else width / 3
                } + fadeOut(fadeSpec))
            },
            label = "mainDockTabTransition",
            modifier = Modifier.fillMaxSize(),
        ) { tabIndex ->
            when (tabIndex) {
                0 -> {
                    Scaffold(
                        containerColor = LocalPrismSurface.current.page,
                        contentWindowInsets = ScaffoldDefaults.contentWindowInsets,
                        topBar = {
                            MainTopBar(
                                isLoading = isLoading,
                                showSearch = showSearch,
                                searchQuery = searchQuery,
                                onSearchQueryChange = { onAction(MainAction.Search(it)) },
                                onSearchClose = {
                                    onAction(MainAction.Search(""))
                                    showSearch = false
                                },
                                onSearchToggle = { show: Boolean -> showSearch = show },
                                onMenuClick = {},
                                onAction = onAction,
                                onMoreMenuAction = { action ->
                                    when (action) {
                                        MainMoreMenuAction.RestartService -> onAction(MainAction.RestartService)
                                        MainMoreMenuAction.DeleteAll -> showDelAllConfirm = true
                                        MainMoreMenuAction.DeleteDuplicate -> showDelDuplicateConfirm = true
                                        MainMoreMenuAction.DeleteInvalid -> showDelInvalidConfirm = true
                                        MainMoreMenuAction.ExportAll -> onAction(MainAction.ExportAll)
                                        MainMoreMenuAction.LocateSelected -> onAction(MainAction.LocateSelectedServer)
                                        MainMoreMenuAction.SortByTestResults -> onAction(MainAction.SortByTestResults)
                                        MainMoreMenuAction.TestAll -> onAction(MainAction.TestAllServers)
                                        MainMoreMenuAction.TestAllRealPing -> onAction(MainAction.TestRealAllServers)
                                        MainMoreMenuAction.UpdateSubscriptions -> onAction(MainAction.UpdateSubscriptions)
                                        MainMoreMenuAction.UpdateSubscriptionsMore -> showSubscriptionUpdateDialog = true
                                    }
                                }
                            )
                        },
                        floatingActionButton = {},
                    ) { innerPadding ->
                        val layoutDirection = LocalLayoutDirection.current
                        if (groups.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(
                                        start = innerPadding.calculateStartPadding(layoutDirection),
                                        top = innerPadding.calculateTopPadding(),
                                        end = innerPadding.calculateEndPadding(layoutDirection)
                                    )
                            ) {
                                FlClashStatusHeroCard(
                                    displayText = displayText,
                                    isRunning = isRunning,
                                    onAction = onAction,
                                )
                                if (groups.size > 1) {
                                    GroupTabBar(
                                        groups = groups,
                                        selectedTabIndex = pagerState.currentPage.coerceIn(0, groups.lastIndex),
                                        mainViewModel = mainViewModel,
                                        onTabClick = { targetIndex ->
                                            scope.launch {
                                                pagerState.navigateToPageOptimized(
                                                    targetPage = targetIndex,
                                                    animateAdjacentPage = true
                                                )
                                            }
                                        }
                                    )
                                }

                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier.fillMaxSize(),
                                    userScrollEnabled = true,
                                    beyondViewportPageCount = 1,
                                    key = { page -> groups.getOrNull(page)?.id ?: "group-page-$page" }
                                ) { page ->
                                    val group = groups.getOrNull(page) ?: return@HorizontalPager

                                    GroupPagerPage(
                                        groupId = group.id,
                                        mainViewModel = mainViewModel,
                                        selectedGuid = selectedGuid,
                                        locateTarget = uiState.locateTarget,
                                        doubleColumnDisplay = doubleColumnDisplay,
                                        searchQuery = searchQuery,
                                        onSelectServer = { guid -> onAction(MainAction.SelectServer(guid)) },
                                        onEditServer = { guid, profile -> onAction(MainAction.EditServer(guid, profile)) },
                                        onShareServer = { guid, profile ->
                                            shareTarget = Triple(guid, profile, false)
                                        },
                                        onMoreServer = { guid, profile ->
                                            shareTarget = Triple(guid, profile, true)
                                        },
                                        onRemoveServer = removeServer,
                                        contentPadding = PaddingValues(
                                            start = 0.dp,
                                            top = 0.dp,
                                            end = 0.dp,
                                            bottom = bottomBarHeight + 8.dp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val subLoading by subscriptionsVm.isLoading.collectAsStateWithLifecycle()
                    SubSettingScreen(
                        viewModel = subscriptionsVm,
                        isLoading = subLoading,
                        onBackClick = { currentTab = 0 },
                        onAddClick = { context.startActivity(Intent(context, SubEditActivity::class.java)) },
                        onSubUpdate = { subId -> subscriptionsVm.updateSubscriptionsOnly(subId) },
                        onEditSub = { subId ->
                            context.startActivity(Intent(context, SubEditActivity::class.java).putExtra("subId", subId))
                        },
                        onRemoveSub = { subId -> subscriptionsVm.remove(subId) },
                        onShareQRCode = subscriptionsVm::shareQRCode,
                        onShareClipboard = { url -> subscriptionsVm.shareClipboard(url) },
                        showBackButton = false,
                        bottomContentPadding = bottomBarHeight,
                    )
                }

                2 -> {
                    RoutingSettingScreen(
                        viewModel = routingVm,
                        onBackClick = { currentTab = 0 },
                        onAddRule = { context.startActivity(Intent(context, RoutingEditActivity::class.java)) },
                        onEditRule = { position ->
                            context.startActivity(Intent(context, RoutingEditActivity::class.java).putExtra("position", position))
                        },
                        onDomainStrategySelected = { value -> routingVm.setDomainStrategy(value) },
                        onImportPredefined = { type -> routingVm.importPredefined(type) },
                        onImportClipboard = { routingVm.importFromClipboard() },
                        onImportQRcode = { routingQrScanner.launch(Unit) },
                        onExportClipboard = { routingVm.exportToClipboard() },
                        showBackButton = false,
                        bottomContentPadding = bottomBarHeight,
                    )
                }

                3 -> {
                    LaunchedEffect(logcatVm) {
                        logcatVm.viewModelEvent.collect { event ->
                            if (event is LogcatViewModel.LogcatViewModelEvent.ShareLogcat) {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_STREAM, event.uri)
                                    putExtra(Intent.EXTRA_SUBJECT, event.title)
                                    putExtra(Intent.EXTRA_TITLE, event.title)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    clipData = ClipData.newUri(context.contentResolver, event.title, event.uri)
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, context.getString(R.string.logcat_share))
                                )
                            }
                        }
                    }
                    LogcatScreen(
                        viewModel = logcatVm,
                        onBackClick = { currentTab = 0 },
                        onShareLogcat = { logcatVm.shareLogcat(context.cacheDir) },
                        showBackButton = false,
                        bottomContentPadding = bottomBarHeight,
                    )
                }

                4 -> {
                    SettingsScreen(
                        viewModel = settingsVm,
                        onBackClick = { currentTab = 0 },
                        onModeHelpClicked = { settingsVm.openModeHelp(context) },
                        onSystemVpnSettingsClicked = { settingsVm.openSystemVpnSettings(context) },
                        showBackButton = false,
                        bottomContentPadding = bottomBarHeight,
                        onNavigate = onNavigate,
                    )
                }
            }
        }

        MainBottomBar(
            displayText = displayText,
            isRunning = isRunning,
            isDarkTheme = isDarkTheme,
            onAction = onAction,
            selectedTab = currentTab,
            onSelectTab = { index -> currentTab = index },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { bottomBarHeightPx = it.height }
        )
    }
}
