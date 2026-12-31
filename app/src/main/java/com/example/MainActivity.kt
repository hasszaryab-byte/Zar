package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.SupportedCurrency
import com.example.core.configureAppCheck
import com.example.core.stringsFor
import com.example.data.NexoraAiRepository
import com.example.data.NexoraRepository
import com.example.data.PreferencesStore
import com.example.data.signOutFromNexora
import com.example.model.NexoraScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BuyerDashboardScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PaymentHistoryScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SellerDashboardScreen
import com.example.ui.screens.ServiceDetailScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WholesaleScreen
import com.example.ui.theme.NexoraAppTheme
import com.example.viewmodel.NexoraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // MUST run before setContent, ViewModels, or any Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            NexoraRoot()
        }
    }
}

private data class NavTab(
    val screen: NexoraScreen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
private fun NexoraRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        NexoraAppTheme(darkTheme = true) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        key(user.uid) {
            AuthenticatedNexoraApp(uid = user.uid)
        }
    }
}

@Composable
private fun AuthenticatedNexoraApp(uid: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: NexoraViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                NexoraViewModel(
                    currentUserId = uid,
                    repository = NexoraRepository(context.applicationContext),
                    aiRepository = NexoraAiRepository(),
                    prefsStore = PreferencesStore(context.applicationContext)
                )
            }
        }
    )

    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val toast by vm.toastMessage.collectAsStateWithLifecycle()
    val currency = SupportedCurrency.fromCode(prefs.currency)
    val strings = stringsFor(prefs.language)
    val layoutDir = if (prefs.language == "ur") LayoutDirection.Rtl else LayoutDirection.Ltr

    val backStack = remember { mutableStateListOf(NexoraScreen.HOME) }
    val currentScreen = backStack.lastOrNull() ?: NexoraScreen.HOME
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toast) {
        val msg = toast
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    fun navigateTo(screen: NexoraScreen) {
        if (screen in setOf(NexoraScreen.HOME, NexoraScreen.MARKETPLACE, NexoraScreen.AI_ASSISTANT, NexoraScreen.DASHBOARD, NexoraScreen.PROFILE)) {
            backStack.clear()
            backStack.add(screen)
        } else {
            if (backStack.lastOrNull() != screen) {
                backStack.add(screen)
            }
        }
    }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else {
            backStack[0] = NexoraScreen.HOME
        }
    }

    BackHandler(enabled = backStack.size > 1 || currentScreen != NexoraScreen.HOME) {
        goBack()
    }

    val topLevelTabs = listOf(
        NavTab(NexoraScreen.HOME, strings.home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        NavTab(NexoraScreen.MARKETPLACE, strings.market, Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_market"),
        NavTab(NexoraScreen.AI_ASSISTANT, strings.aiAssistant, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
        NavTab(NexoraScreen.DASHBOARD, strings.dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
        NavTab(NexoraScreen.PROFILE, strings.profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
    )
    val showBottomChrome = currentScreen in topLevelTabs.map { it.screen }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        NexoraAppTheme(darkTheme = prefs.darkMode) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showBottomChrome && !useRail) {
                            NavigationBar(
                                windowInsets = WindowInsets.navigationBars,
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                topLevelTabs.forEach { tab ->
                                    val selected = currentScreen == tab.screen
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(tab.screen) },
                                        icon = {
                                            Icon(
                                                if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, maxLines = 1) },
                                        modifier = Modifier.testTag(tab.tag)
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
                        if (showBottomChrome && useRail) {
                            NavigationRail(
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                topLevelTabs.forEach { tab ->
                                    val selected = currentScreen == tab.screen
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTo(tab.screen) },
                                        icon = {
                                            Icon(
                                                if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, maxLines = 1) },
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            AnimatedContent(
                                targetState = currentScreen,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "nexora_screen"
                            ) { screen ->
                                when (screen) {
                                    NexoraScreen.HOME -> HomeScreen(
                                        vm = vm,
                                        strings = strings,
                                        currency = currency,
                                        onNavigate = ::navigateTo,
                                        onOpenProduct = { prod ->
                                            vm.selectProduct(prod)
                                            navigateTo(NexoraScreen.PRODUCT_DETAIL)
                                        },
                                        onOpenService = { svc ->
                                            vm.selectService(svc)
                                            navigateTo(NexoraScreen.SERVICE_DETAIL)
                                        }
                                    )
                                    NexoraScreen.MARKETPLACE -> MarketplaceScreen(
                                        vm = vm,
                                        strings = strings,
                                        currency = currency,
                                        onOpenCart = { navigateTo(NexoraScreen.CART) },
                                        onOpenProduct = { prod ->
                                            vm.selectProduct(prod)
                                            navigateTo(NexoraScreen.PRODUCT_DETAIL)
                                        }
                                    )
                                    NexoraScreen.PRODUCT_DETAIL -> ProductDetailScreen(
                                        vm = vm,
                                        currency = currency,
                                        onBack = ::goBack,
                                        onOpenCart = { navigateTo(NexoraScreen.CART) },
                                        onOpenMessages = { navigateTo(NexoraScreen.MESSAGES) }
                                    )
                                    NexoraScreen.CART -> CartScreen(
                                        vm = vm,
                                        strings = strings,
                                        currency = currency,
                                        onBack = ::goBack,
                                        onBrowseMarket = { navigateTo(NexoraScreen.MARKETPLACE) },
                                        onProceedCheckout = { navigateTo(NexoraScreen.CHECKOUT) }
                                    )
                                    NexoraScreen.CHECKOUT -> CheckoutScreen(
                                        vm = vm,
                                        strings = strings,
                                        currency = currency,
                                        onBack = ::goBack,
                                        onOrderPlaced = { navigateTo(NexoraScreen.ORDERS) }
                                    )
                                    NexoraScreen.WHOLESALE -> WholesaleScreen(
                                        vm = vm,
                                        currency = currency,
                                        onBack = ::goBack,
                                        onOpenCart = { navigateTo(NexoraScreen.CART) }
                                    )
                                    NexoraScreen.SERVICES -> ServicesScreen(
                                        vm = vm,
                                        currency = currency,
                                        onBack = ::goBack,
                                        onOpenService = { svc ->
                                            vm.selectService(svc)
                                            navigateTo(NexoraScreen.SERVICE_DETAIL)
                                        }
                                    )
                                    NexoraScreen.SERVICE_DETAIL -> ServiceDetailScreen(
                                        vm = vm,
                                        strings = strings,
                                        currency = currency,
                                        onBack = ::goBack,
                                        onBooked = { navigateTo(NexoraScreen.ORDERS) },
                                        onOpenMessages = { navigateTo(NexoraScreen.MESSAGES) }
                                    )
                                    NexoraScreen.DASHBOARD -> DashboardScreen(
                                        vm = vm,
                                        strings = strings,
                                        currency = currency,
                                        onNavigate = ::navigateTo
                                    )
                                    NexoraScreen.SELLER_DASHBOARD -> SellerDashboardScreen(
                                        vm = vm,
                                        currency = currency,
                                        onBack = ::goBack
                                    )
                                    NexoraScreen.BUYER_DASHBOARD -> BuyerDashboardScreen(
                                        vm = vm,
                                        currency = currency,
                                        onBack = ::goBack,
                                        onNavigate = ::navigateTo
                                    )
                                    NexoraScreen.AI_ASSISTANT -> AiAssistantScreen(
                                        vm = vm,
                                        strings = strings,
                                        onBack = { navigateTo(NexoraScreen.HOME) }
                                    )
                                    NexoraScreen.MESSAGES -> MessagesScreen(
                                        vm = vm,
                                        strings = strings,
                                        onBack = ::goBack
                                    )
                                    NexoraScreen.ORDERS -> OrdersScreen(
                                        vm = vm,
                                        strings = strings,
                                        currency = currency,
                                        onBack = ::goBack,
                                        onOpenPayments = { navigateTo(NexoraScreen.PAYMENT_HISTORY) }
                                    )
                                    NexoraScreen.PAYMENT_HISTORY -> PaymentHistoryScreen(
                                        vm = vm,
                                        currency = currency,
                                        onBack = ::goBack
                                    )
                                    NexoraScreen.PROFILE, NexoraScreen.REGISTRATION -> ProfileScreen(
                                        vm = vm,
                                        strings = strings,
                                        onNavigate = ::navigateTo,
                                        onSignOut = {
                                            signOutFromNexora(credentialManager, scope)
                                        }
                                    )
                                    NexoraScreen.ADMIN_DASHBOARD -> AdminDashboardScreen(
                                        vm = vm,
                                        currency = currency,
                                        onBack = ::goBack
                                    )
                                    NexoraScreen.SETTINGS -> SettingsScreen(
                                        vm = vm,
                                        strings = strings,
                                        onBack = ::goBack,
                                        onOpenSupport = { navigateTo(NexoraScreen.HELP_SUPPORT) }
                                    )
                                    NexoraScreen.HELP_SUPPORT -> HelpSupportScreen(
                                        vm = vm,
                                        strings = strings,
                                        onBack = ::goBack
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
