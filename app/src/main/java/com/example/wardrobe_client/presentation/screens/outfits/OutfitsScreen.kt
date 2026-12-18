package com.example.wardrobe_client.presentation.screens.outfits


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
    var searchQuery by remember { mutableStateOf("") }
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
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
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

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ShugaiBluePrimary)
                    }
                }
                uiState.error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.error!!,
                            fontFamily = InterFont,
                            color = ShugaiPlaceholder
                        )
                    }
                }
                uiState.filteredOutfits.isEmpty() -> {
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
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.filteredOutfits) { outfit ->
                            AsyncImage(
                                model = outfit.coverUrl,
                                contentDescription = outfit.styleName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        navController.navigate(Screen.OutfitDetail.createRoute(outfit.id))
                                    }
                            )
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
