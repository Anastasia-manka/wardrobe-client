package com.example.wardrobe_client.presentation.screens.outfits


import com.example.wardrobe_client.presentation.components.ListContentState
import androidx.compose.animation.core.tween
import androidx.compose.animation.Crossfade
import com.example.wardrobe_client.presentation.navigation.bottomNavItems
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import com.example.wardrobe_client.presentation.theme.ShugaiItemBackground
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import com.example.wardrobe_client.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.wardrobe_client.presentation.components.EmptyState
import com.example.wardrobe_client.presentation.components.FilterBottomSheet
import com.example.wardrobe_client.presentation.components.FilterButton
import com.example.wardrobe_client.presentation.components.FilterChipRow
import com.example.wardrobe_client.presentation.components.FilterSectionTitle
import com.example.wardrobe_client.presentation.components.SearchField
import com.example.wardrobe_client.presentation.components.clearFocusOnTap
import com.example.wardrobe_client.presentation.navigation.Screen
import com.example.wardrobe_client.presentation.theme.*

@Composable
fun OutfitsScreen(
    navController: NavController,
    viewModel: OutfitsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    DisposableEffect(Unit) {
        onDispose {
            val tabRoutes = bottomNavItems.map { it.route }
            if (navController.currentDestination?.route in tabRoutes) {
                viewModel.resetSearchAndFilters()
            }
        }
    }

    var showFilterSheet by remember { mutableStateOf(false) }
    var tempStyleId by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ShugaiScreenBackground)
            .clearFocusOnTap()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = stringResource(R.string.outfits_title),
                fontFamily = YauzaFont,
                fontSize = 24.sp,
                fontWeight = FontWeight.W400,
                color = ShugaiBluePrimary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SearchField(
                    value = uiState.searchQuery,
                    onValueChange = {
                        viewModel.onSearchQuery(it)
                    },
                    modifier = Modifier.weight(1f)
                )
                FilterButton(onClick = {
                    tempStyleId = uiState.selectedStyleId
                    showFilterSheet = true
                })
            }

            Spacer(modifier = Modifier.height(16.dp))

            val listContent = ListContentState(
                isFirstLoad = uiState.isFirstLoad,
                isLoading = uiState.isLoading,
                items = uiState.filteredOutfits,
                filterKey = listOf(uiState.searchQuery, uiState.selectedStyleId)
            )
            Crossfade(
                targetState = listContent,
                animationSpec = tween(durationMillis = 250),
                modifier = Modifier.fillMaxSize(),
                label = "outfits_list"
            ) { state ->
                val shownItems = if (state == listContent) listContent.items else state.items
                when {
                    state.isFirstLoad -> Unit
                    state.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ShugaiBluePrimary)
                        }
                    }
                    shownItems.isEmpty() -> {
                        if (uiState.outfits.isEmpty()) {
                            EmptyState(
                                title = stringResource(R.string.outfits_empty),
                                hint = stringResource(R.string.outfits_empty_hint)
                            )
                        } else {
                            EmptyState(
                                title = stringResource(R.string.empty_search_title),
                                hint = stringResource(R.string.empty_search_hint)
                            )
                        }
                    }
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(
                                start = 24.dp,
                                end = 24.dp,
                                bottom = 100.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(shownItems, key = { it.id }) { outfit ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(174f / 201f)
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(ShugaiItemBackground)
                                        .clickable {
                                            navController.navigate(Screen.OutfitDetail.createRoute(outfit.id))
                                        }
                                ) {
                                    AsyncImage(
                                        model = outfit.coverUrl,
                                        contentDescription = outfit.styleName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showFilterSheet) {
            FilterBottomSheet(
                onDismiss = { showFilterSheet = false },
                onReset = {
                    tempStyleId = null
                    viewModel.clearFilters()
                    showFilterSheet = false
                },
                showActions = tempStyleId != null || uiState.selectedStyleId != null,
                onApply = {
                    viewModel.onStyleFilter(tempStyleId)
                    showFilterSheet = false
                }
            ) {
                uiState.references?.let { refs ->
                    FilterSectionTitle(stringResource(R.string.outfit_style_label))
                    FilterChipRow(
                        items = refs.styles,
                        selectedId = tempStyleId,
                        onSelect = { tempStyleId = it }
                    )
                }
            }
        }
    }
}
