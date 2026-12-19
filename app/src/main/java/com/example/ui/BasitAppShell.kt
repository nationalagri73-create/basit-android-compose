package com.example.ui

import android.app.Application
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.BasitBrandInfo
import com.example.ui.components.BasitBottomNavBar
import com.example.ui.components.BasitHomeTopBar
import com.example.ui.components.BasitScreenTopBar
import com.example.ui.navigation.BasitDestination
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.CardScreen
import com.example.ui.screens.DestinationsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.theme.BasitColors
import com.example.ui.theme.BasitRadii
import kotlinx.coroutines.launch

/**
 * Root App Shell for BASIT (باسط) wired to Room-backed BasitMainViewModel.
 */
@Composable
fun BasitAppShell() {
    val application = LocalContext.current.applicationContext as Application
    val viewModel: BasitMainViewModel = viewModel(
        factory = BasitMainViewModel.Factory(application),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BasitDestination.HOME.route
    val currentDestination = remember(currentRoute) {
        BasitDestination.entries.firstOrNull { it.route == currentRoute } ?: BasitDestination.HOME
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navigateTo: (BasitDestination) -> Unit = { destination ->
        if (destination.route != currentRoute) {
            navController.navigate(destination.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(BasitColors.BackgroundWhite),
        containerColor = BasitColors.BackgroundWhite,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (currentDestination == BasitDestination.HOME) {
                BasitHomeTopBar(
                    cartCount = uiState.orders.size,
                    onNotificationsClick = { showMessage("خدمة العملاء: ${BasitBrandInfo.HOTLINE} • ${BasitBrandInfo.EMAIL}") },
                    onCartClick = { navigateTo(BasitDestination.ORDERS) },
                )
            } else {
                BasitScreenTopBar(
                    title = stringResource(currentDestination.headerTitleRes),
                    onBackClick = { navigateTo(BasitDestination.HOME) },
                    onNotificationsClick = { showMessage("خدمة العملاء: ${BasitBrandInfo.HOTLINE}") },
                )
            }
        },
        bottomBar = {
            BasitBottomNavBar(
                destinations = BasitDestination.entries,
                currentDestination = currentDestination,
                onDestinationSelected = navigateTo,
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = BasitColors.BurgundyDeep,
                    contentColor = BasitColors.OnBurgundy,
                    actionColor = BasitColors.RoyalGoldLight,
                    shape = BasitRadii.Button,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BasitColors.BackgroundWhite),
            contentAlignment = Alignment.TopCenter,
        ) {
            NavHost(
                navController = navController,
                startDestination = BasitDestination.HOME.route,
                enterTransition = { fadeIn(animationSpec = tween(200)) },
                exitTransition = { fadeOut(animationSpec = tween(160)) },
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
            ) {
                composable(BasitDestination.HOME.route) {
                    HomeScreen(
                        mealCatalog = uiState.mealCatalog,
                        onNavigate = navigateTo,
                        onAddMealOrder = { meal ->
                            viewModel.addMealOrder(meal, onDone = showMessage)
                        },
                        onActionMessage = showMessage,
                    )
                }
                composable(BasitDestination.DESTINATIONS.route) {
                    DestinationsScreen(
                        onRequestSectorContract = { sector, zoneLabel ->
                            viewModel.requestSectorContract(sector, zoneLabel, onDone = showMessage)
                        },
                        onActionMessage = showMessage,
                    )
                }
                composable(BasitDestination.ORDERS.route) {
                    OrdersScreen(
                        orders = uiState.orders,
                        onCreateOrder = { title, category, zone, price, qty, notes ->
                            viewModel.createCustomSupplyOrder(
                                titleAr = title,
                                category = category,
                                zone = zone,
                                unitPriceEgp = price,
                                quantity = qty,
                                notes = notes,
                                onDone = showMessage,
                            )
                        },
                        onAdvanceStatus = { order ->
                            viewModel.advanceOrderStatus(order, onDone = showMessage)
                        },
                        onQuantityChange = { orderId, qty ->
                            viewModel.updateOrderQuantity(orderId, qty)
                        },
                        onDeleteOrder = { order ->
                            viewModel.deleteOrder(order, onDone = showMessage)
                        },
                        onActionMessage = showMessage,
                    )
                }
                composable(BasitDestination.CARD.route) {
                    CardScreen(
                        memberNameAr = uiState.memberProfile.memberNameAr,
                        isActivated = uiState.memberProfile.cardActivated,
                        savedActivationCode = uiState.memberProfile.activationCode,
                        onToggleActivated = { activated, code ->
                            viewModel.updateCardActivation(activated, code, onDone = showMessage)
                        },
                        onActionMessage = showMessage,
                    )
                }
                composable(BasitDestination.OFFERS.route) {
                    OffersScreen(
                        onAddPromoOrder = { product ->
                            viewModel.addPromoOrder(product, onDone = showMessage)
                        },
                        onActionMessage = showMessage,
                    )
                }
                composable(BasitDestination.ACCOUNT.route) {
                    AccountScreen(
                        memberNameAr = uiState.memberProfile.memberNameAr,
                        storedOrdersCount = uiState.orders.size,
                        storedContractsCount = uiState.contracts.size,
                        cachedMealsCount = uiState.mealCatalog.size,
                        onMemberNameChange = { name ->
                            viewModel.updateMemberName(name, onDone = showMessage)
                        },
                        onActionMessage = showMessage,
                    )
                }
            }
        }
    }
}
