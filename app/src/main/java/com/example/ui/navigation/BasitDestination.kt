package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

/**
 * The 6 primary destinations in the BASIT (باسط) application shell.
 * Ordered from start (right in RTL) to end (left in RTL) matching the visual guide.
 */
enum class BasitDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    @param:StringRes val headerTitleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME(
        route = "home",
        labelRes = R.string.nav_home,
        headerTitleRes = R.string.brand_ar,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home",
    ),
    DESTINATIONS(
        route = "destinations",
        labelRes = R.string.nav_destinations,
        headerTitleRes = R.string.destinations_title,
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_destinations",
    ),
    ORDERS(
        route = "orders",
        labelRes = R.string.nav_orders,
        headerTitleRes = R.string.orders_title,
        selectedIcon = Icons.AutoMirrored.Rounded.ReceiptLong,
        unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
        testTag = "nav_orders",
    ),
    CARD(
        route = "card",
        labelRes = R.string.nav_card,
        headerTitleRes = R.string.card_title,
        selectedIcon = Icons.Rounded.CreditCard,
        unselectedIcon = Icons.Outlined.CreditCard,
        testTag = "nav_card",
    ),
    OFFERS(
        route = "offers",
        labelRes = R.string.nav_offers,
        headerTitleRes = R.string.offers_title,
        selectedIcon = Icons.Rounded.LocalOffer,
        unselectedIcon = Icons.Outlined.LocalOffer,
        testTag = "nav_offers",
    ),
    ACCOUNT(
        route = "account",
        labelRes = R.string.nav_account,
        headerTitleRes = R.string.account_title,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.PersonOutline,
        testTag = "nav_account",
    ),
}
