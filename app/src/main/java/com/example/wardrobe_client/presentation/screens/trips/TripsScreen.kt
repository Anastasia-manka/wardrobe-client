package com.example.wardrobe_client.presentation.screens.trips

import androidx.compose.material.icons.outlined.Airlines
import com.example.wardrobe_client.presentation.navigation.bottomNavItems
import com.example.wardrobe_client.presentation.components.clearFocusOnTap
import com.example.wardrobe_client.presentation.components.SearchField
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.wardrobe_client.R
import com.example.wardrobe_client.domain.model.Trip
import com.example.wardrobe_client.presentation.components.EmptyState
import com.example.wardrobe_client.presentation.theme.InterFont
import com.example.wardrobe_client.presentation.theme.YauzaFont
import com.example.wardrobe_client.presentation.theme.ShugaiBluePrimary
import com.example.wardrobe_client.presentation.theme.ShugaiTextPrimary
import com.example.wardrobe_client.presentation.theme.ShugaiTextSecondary
import androidx.compose.material.icons.Icons
import androidx.navigation.NavHostController
import com.example.wardrobe_client.presentation.navigation.Screen
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextAlign

@Composable
fun TripsScreen(
    navController: NavHostController,
    viewModel: TripsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    DisposableEffect(Unit) {
        onDispose {
            val tabRoutes = bottomNavItems.map { it.route }
            if (navController.currentDestination?.route in tabRoutes) {
                viewModel.resetSearch()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap()
    ) {
        Image(
            painter = painterResource(R.drawable.ic_flowers_3),
            contentDescription = null,
            modifier = Modifier
                .requiredSize(500.dp)
                .offset(x = (-80).dp, y = 250.dp),
            alpha = 0.1f
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = stringResource(R.string.trips_screen_title),
                fontFamily = YauzaFont,
                fontSize = 24.sp,
                fontWeight = FontWeight.W400,
                color = ShugaiBluePrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))

            SearchField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQuery,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isFirstLoad -> Unit
                    uiState.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = ShugaiBluePrimary
                        )
                    }
                    uiState.trips.isEmpty() -> {
                        EmptyState(
                            title = stringResource(R.string.trips_empty),
                            hint = stringResource(R.string.trips_empty_hint)
                        )
                    }
                    uiState.filteredTrips.isEmpty() -> {
                        EmptyState(
                            title = stringResource(R.string.empty_search_title),
                            hint = stringResource(R.string.empty_search_query_hint)
                        )
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 24.dp, end = 24.dp, bottom = 100.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.filteredTrips, key = { it.id }) { trip ->
                                TripCard(
                                    trip = trip,
                                    onClick = {
                                        navController.navigate(Screen.TripDetail.createRoute(trip.id))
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

@Composable
private fun TripCard(
    trip: Trip,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.5.dp, Color(0xFFD9D9D9))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Airlines,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = ShugaiBluePrimary
                )
                Text(
                    text = trip.name,
                    fontFamily = InterFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = ShugaiTextPrimary
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MetaText(
                    label = stringResource(R.string.trip_type_label),
                    value = trip.tripTypeName
                )
                MetaText(
                    label = stringResource(R.string.trip_climate_label),
                    value = trip.climateName
                )
                if (trip.tripDate.isNotBlank()) {
                    MetaText(
                        label = stringResource(R.string.trip_date_label),
                        value = trip.tripDate
                    )
                }
            }

        }
    }
}

@Composable
private fun MetaText(label: String, value: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(label) }
            append(" ")
            withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(value) }
        },
        fontFamily = InterFont,
        fontSize = 14.sp,
        color = Color(0xFF8B8B8B)
    )
}