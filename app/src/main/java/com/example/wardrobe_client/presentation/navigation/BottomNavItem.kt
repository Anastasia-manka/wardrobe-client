package com.example.wardrobe_client.presentation.navigation

import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.DoorSliding
import androidx.compose.material.icons.outlined.ScatterPlot
import androidx.compose.material.icons.outlined.PhotoFilter
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector


sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val labelRu: String
) {
    object Clothing : BottomNavItem(
        route = Screen.Clothing.route,
        icon = Icons.Outlined.DoorSliding,
        labelRu = "Одежда"
    )
    object Outfits : BottomNavItem(
        route = Screen.Outfits.route,
        icon = Icons.Outlined.ScatterPlot,
        labelRu = "Наряды"
    )
    object VisualSearch : BottomNavItem(
        route = Screen.VisualSearch.route,
        icon = Icons.Outlined.PhotoFilter,
        labelRu = "Поиск"
    )
    object Trips : BottomNavItem(
        route = Screen.Trips.route,
        icon = Icons.Outlined.WorkOutline,
        labelRu = "Поездки"
    )
    object Profile : BottomNavItem(
        route = Screen.Profile.route,
        icon = Icons.Outlined.Person,
        labelRu = "Профиль"
    )
}