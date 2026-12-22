package com.example.wardrobe_client.presentation.screens.clothing

import com.example.wardrobe_client.presentation.components.ListContentState
import androidx.compose.animation.core.tween
import androidx.compose.animation.Crossfade
import com.example.wardrobe_client.presentation.navigation.bottomNavItems
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.example.wardrobe_client.presentation.components.toTrimmedImageUrl
import com.example.wardrobe_client.presentation.theme.ShugaiItemBackground
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.wardrobe_client.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.wardrobe_client.presentation.components.EmptyState
import com.example.wardrobe_client.presentation.components.FilterBottomSheet
import com.example.wardrobe_client.presentation.components.FilterButton
import com.example.wardrobe_client.presentation.components.FilterChipRow
import com.example.wardrobe_client.presentation.components.FilterGroupTitle
import com.example.wardrobe_client.presentation.components.FilterSectionTitle
import com.example.wardrobe_client.presentation.components.SearchField
import com.example.wardrobe_client.presentation.components.clearFocusOnTap
import com.example.wardrobe_client.presentation.navigation.Screen
import com.example.wardrobe_client.presentation.theme.InterFont
import com.example.wardrobe_client.presentation.theme.ShugaiBluePrimary
import com.example.wardrobe_client.presentation.theme.ShugaiPlaceholder
import com.example.wardrobe_client.presentation.theme.ShugaiScreenBackground
import com.example.wardrobe_client.presentation.theme.YauzaFont

@Composable
fun ClothingScreen(
    navController: NavController,
    viewModel: ClothingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showFilterSheet by remember { mutableStateOf(false) }

    var tempCategoryId by remember { mutableStateOf<String?>(null) }
    var tempSeasonId by remember { mutableStateOf<String?>(null) }
    var tempMaterialId by remember { mutableStateOf<String?>(null) }
    var tempLabelId by remember { mutableStateOf<String?>(null) }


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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ShugaiScreenBackground)
            .clearFocusOnTap()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = stringResource(R.string.clothing_title),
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
                FilterButton(onClick = { showFilterSheet = true })
            }

            Spacer(modifier = Modifier.height(16.dp))

            val listContent = ListContentState(
                isFirstLoad = uiState.isFirstLoad,
                isLoading = uiState.isLoading,
                items = uiState.filteredItems,
                filterKey = listOf(
                    uiState.searchQuery,
                    uiState.selectedCategoryId,
                    uiState.selectedSeasonId,
                    uiState.selectedColorId,
                    uiState.selectedMaterialId,
                    uiState.selectedLabelId
                )
            )
            Crossfade(
                targetState = listContent,
                animationSpec = tween(durationMillis = 250),
                modifier = Modifier.fillMaxSize(),
                label = "clothing_list"
            ) { state ->
                val shownItems = if (state == listContent) listContent.items else state.items
                when {
                    state.isFirstLoad -> Unit
                    state.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                color = ShugaiBluePrimary
                            )
                        }
                    }

                    shownItems.isEmpty() -> {
                        val isFiltering = uiState.searchQuery.isNotBlank() ||
                            uiState.selectedCategoryId != null ||
                            uiState.selectedSeasonId != null ||
                            uiState.selectedColorId != null ||
                            uiState.selectedMaterialId != null ||
                            uiState.selectedLabelId != null
                        if (!isFiltering) {
                            EmptyState(
                                title = stringResource(R.string.clothing_empty),
                                hint = stringResource(R.string.clothing_empty_hint)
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
                            items(shownItems, key = { it.id }) { item ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(174f / 201f)
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(ShugaiItemBackground)
                                        .clickable {
                                            navController.navigate(
                                                Screen.ClothingItemDetail.createRoute(item.id)
                                            )
                                        }
                                ) {
                                    AsyncImage(
                                        model = item.imageUrl.toTrimmedImageUrl(),
                                        contentDescription = item.categoryName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp)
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
                    tempCategoryId = null
                    tempSeasonId = null
                    tempMaterialId = null
                    tempLabelId = null
                    viewModel.clearFilters()
                    showFilterSheet = false
                },
                showActions = tempCategoryId != null ||
                        tempSeasonId != null ||
                        tempMaterialId != null ||
                        tempLabelId != null ||
                        uiState.selectedCategoryId != null ||
                        uiState.selectedSeasonId != null ||
                        uiState.selectedMaterialId != null ||
                        uiState.selectedLabelId != null,
                onApply = {
                    viewModel.onCategoryFilter(tempCategoryId)
                    viewModel.onSeasonFilter(tempSeasonId)
                    viewModel.onMaterialFilter(tempMaterialId)
                    viewModel.onLabelFilter(tempLabelId)
                    showFilterSheet = false
                }
            ) {
                uiState.references?.let { refs ->
                    FilterSectionTitle(stringResource(R.string.filter_categories))
                    refs.categoryGroups.forEachIndexed { index, group ->
                        if (index > 0) Spacer(modifier = Modifier.height(8.dp))
                        FilterGroupTitle(group.name)
                        FilterChipRow(
                            items = group.categories,
                            selectedId = tempCategoryId,
                            onSelect = { tempCategoryId = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    FilterSectionTitle(stringResource(R.string.clothing_season_label))
                    FilterChipRow(
                        items = refs.seasons,
                        selectedId = tempSeasonId,
                        onSelect = { tempSeasonId = it }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    FilterSectionTitle(stringResource(R.string.clothing_material_label))
                    FilterChipRow(
                        items = refs.materials,
                        selectedId = tempMaterialId,
                        onSelect = { tempMaterialId = it }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    FilterSectionTitle(stringResource(R.string.clothing_labels_label))
                    FilterChipRow(
                        items = refs.labels,
                        selectedId = tempLabelId,
                        onSelect = { tempLabelId = it }
                    )
                }
            }
        }
    }
}
