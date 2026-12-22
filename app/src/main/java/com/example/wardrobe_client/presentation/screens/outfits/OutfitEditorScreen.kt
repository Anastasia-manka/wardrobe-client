package com.example.wardrobe_client.presentation.screens.outfits

import androidx.compose.ui.draw.alpha
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.layout.padding
import com.example.wardrobe_client.presentation.components.toTrimmedImageUrl
import com.example.wardrobe_client.presentation.theme.ShugaiItemBackground
import com.example.wardrobe_client.presentation.theme.ShugaiDanger
import com.example.wardrobe_client.presentation.components.RoundIconButton
import androidx.compose.foundation.shape.CircleShape
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.wardrobe_client.domain.model.ClothingItem
import com.example.wardrobe_client.presentation.screens.clothing.ItemFieldPickerScreen
import com.example.wardrobe_client.presentation.screens.clothing.PickerItem
import com.example.wardrobe_client.presentation.theme.*
import kotlin.math.roundToInt
import androidx.compose.ui.draw.clipToBounds
import com.example.wardrobe_client.R
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource

@Composable
fun OutfitEditorScreen(
    navController: NavController,
    viewModel: OutfitEditorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var canvasSize by remember { mutableStateOf(Offset(1f, 1f)) }
    val aspectRatios = remember { mutableStateMapOf<String, Float>() }
    var showStylePicker by remember { mutableStateOf(false) }
    var captureCanvas by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) navController.popBackStack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ShugaiScreenBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundIconButton(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    onClick = { navController.popBackStack() },
                    tint = ShugaiBluePrimary
                )
                Text(
                    text = if (viewModel.isEditMode) stringResource(R.string.outfit_editor_title_edit) else stringResource(R.string.outfit_editor_title_new),
                    fontFamily = YauzaFont,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.W400,
                    color = ShugaiBluePrimary
                )
                Spacer(modifier = Modifier.size(40.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(ShugaiItemBackground)
                    .clipToBounds()
                    .onSizeChanged { size ->
                        canvasSize = Offset(size.width.toFloat(), size.height.toFloat())
                    }
            ) {
                val density = LocalDensity.current
                uiState.canvasItems.forEachIndexed { index, canvasItem ->
                    val currentItem by rememberUpdatedState(canvasItem)
                    val itemId = canvasItem.clothingItem.id
                    val longSide = canvasSize.x * OUTFIT_ITEM_SIZE_RATIO * canvasItem.scale
                    val itemSize = fittedItemSize(longSide, aspectRatios[itemId] ?: 1f)
                    val isMeasured = aspectRatios[itemId] != null

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (canvasItem.x * canvasSize.x).roundToInt(),
                                    (canvasItem.y * canvasSize.y).roundToInt()
                                )
                            }
                            .alpha(if (isMeasured) 1f else 0f)
                            .size(
                                width = with(density) { itemSize.width.toDp() },
                                height = with(density) { itemSize.height.toDp() }
                            )
                            .pointerInput(index) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val item = currentItem
                                    val newScale = (item.scale * zoom).coerceIn(0.3f, 3f)
                                    val size = fittedItemSize(
                                        canvasSize.x * OUTFIT_ITEM_SIZE_RATIO * newScale,
                                        aspectRatios[item.clothingItem.id] ?: 1f
                                    )
                                    val newX = (item.x * canvasSize.x + pan.x)
                                        .coerceIn(0f, (canvasSize.x - size.width).coerceAtLeast(0f))
                                    val newY = (item.y * canvasSize.y + pan.y)
                                        .coerceIn(0f, (canvasSize.y - size.height).coerceAtLeast(0f))
                                    viewModel.updateItemTransform(
                                        index,
                                        newX / canvasSize.x,
                                        newY / canvasSize.y,
                                        newScale
                                    )
                                }
                            }
                    ) {
                        AsyncImage(
                            model = canvasItem.clothingItem.imageUrl.toTrimmedImageUrl(),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            onSuccess = { state ->
                                val intrinsic = state.painter.intrinsicSize
                                if (intrinsic.width > 0f && intrinsic.height > 0f) {
                                    aspectRatios[itemId] = intrinsic.width / intrinsic.height
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .offset {
                                val itemLeft = canvasItem.x * canvasSize.x
                                val itemTop = canvasItem.y * canvasSize.y
                                val frameRight = itemLeft + itemSize.width / 2f + longSide / 2f
                                val frameTop = itemTop + itemSize.height / 2f - longSide / 2f
                                IntOffset(
                                    (frameRight - REMOVE_BUTTON_SIZE.toPx()).roundToInt(),
                                    frameTop.roundToInt()
                                )
                            }
                            .alpha(if (isMeasured) 1f else 0f)
                            .size(REMOVE_BUTTON_SIZE)
                            .clip(CircleShape)
                            .background(ShugaiBluePrimary, RoundedCornerShape(10.dp))
                            .clickable { viewModel.removeItemFromCanvas(index) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = stringResource(R.string.outfit_add_item_button),
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.W500,
                    color = ShugaiBluePrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(uiState.availableItems) { item ->
                        AsyncImage(
                            model = item.imageUrl.toTrimmedImageUrl(),
                            contentDescription = item.categoryName,
                            contentScale = ContentScale.Fit,
                            onSuccess = { state ->
                                val intrinsic = state.painter.intrinsicSize
                                if (intrinsic.width > 0f && intrinsic.height > 0f) {
                                    aspectRatios[item.id] = intrinsic.width / intrinsic.height
                                }
                            },
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ShugaiItemBackground)
                                .clickable { viewModel.addItemToCanvas(item) }
                                .padding(6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val selectedStyle = uiState.references?.styles
                    ?.find { it.id == uiState.selectedStyleId }

                Text(
                    text = stringResource(R.string.outfit_style_label),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.W500,
                    color = ShugaiBluePrimary,
                    fontFamily = InterFont
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(51.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .border(
                            1.5.dp,
                            if (uiState.styleError) ShugaiDanger else Color(0xFFD9D9D9),
                            RoundedCornerShape(30.dp)
                        )
                        .background(Color.White)
                        .clickable { showStylePicker = true }
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedStyle?.name ?: stringResource(R.string.outfit_style_placeholder),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = InterFont,
                        color = if (selectedStyle != null) ShugaiTextPrimary else Color(0xFF8B8B8B),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForwardIos,
                        contentDescription = null,
                        tint = Color(0xFF8B8B8B),
                        modifier = Modifier.size(16.dp)
                    )
                }

            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.saveWithCapture(canvasSize) },
                enabled = !uiState.isLoading && uiState.canvasItems.isNotEmpty(),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShugaiBluePrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .height(51.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = stringResource(R.string.outfit_save_button),
                        fontFamily = InterFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W500
                    )
                }
            }
        }
    }

    if (showStylePicker && uiState.references != null) {
        val items = uiState.references!!.styles.map {
            PickerItem(id = it.id, name = it.name)
        }
        ItemFieldPickerScreen(
            title = stringResource(R.string.outfit_style_label),
            items = items,
            selectedIds = setOfNotNull(uiState.selectedStyleId.ifBlank { null }),
            multiSelect = false,
            isLoading = false,
            onBack = { showStylePicker = false },
            onApply = { ids ->
                ids.firstOrNull()?.let { viewModel.onStyleChange(it) }
                showStylePicker = false
            }
        )
    }
}

private fun fittedItemSize(longSide: Float, aspectRatio: Float): Size =
    if (aspectRatio >= 1f) {
        Size(longSide, longSide / aspectRatio)
    } else {
        Size(longSide * aspectRatio, longSide)
    }

private val REMOVE_BUTTON_SIZE = 20.dp
