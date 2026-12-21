package com.example.wardrobe_client.presentation.screens.outfits

import com.example.wardrobe_client.domain.model.Outfit
import com.example.wardrobe_client.domain.usecase.outfit.GetCachedOutfitsUseCase
import com.example.wardrobe_client.domain.usecase.clothing.GetCachedClothingItemsUseCase
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.async
import com.example.wardrobe_client.presentation.components.toTrimmedImageUrl
import com.example.wardrobe_client.R
import com.example.wardrobe_client.presentation.message.AppMessageBus
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wardrobe_client.data.remote.CloudinaryUploader
import com.example.wardrobe_client.domain.model.ClothingItem
import com.example.wardrobe_client.domain.model.OutfitItem
import com.example.wardrobe_client.domain.model.References
import com.example.wardrobe_client.domain.usecase.GetReferencesUseCase
import com.example.wardrobe_client.domain.usecase.clothing.GetClothingItemsUseCase
import com.example.wardrobe_client.domain.usecase.outfit.CreateOutfitUseCase
import com.example.wardrobe_client.domain.usecase.outfit.GetOutfitUseCase
import com.example.wardrobe_client.domain.usecase.outfit.UpdateOutfitUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject


data class CanvasItem(
    val clothingItem: ClothingItem,
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val scale: Float = 1f
)

data class OutfitEditorUiState(
    val canvasItems: List<CanvasItem> = emptyList(),
    val availableItems: List<ClothingItem> = emptyList(),
    val references: References? = null,
    val selectedStyleId: String = "",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val styleError: Boolean = false
)

@HiltViewModel
class OutfitEditorViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val createOutfitUseCase: CreateOutfitUseCase,
    private val updateOutfitUseCase: UpdateOutfitUseCase,
    private val getOutfitUseCase: GetOutfitUseCase,
    private val getClothingItemsUseCase: GetClothingItemsUseCase,
    private val getCachedClothingItemsUseCase: GetCachedClothingItemsUseCase,
    private val getCachedOutfitsUseCase: GetCachedOutfitsUseCase,
    private val getReferencesUseCase: GetReferencesUseCase,
    private val cloudinaryUploader: CloudinaryUploader,
    savedStateHandle: SavedStateHandle,
    private val messageBus: AppMessageBus
) : ViewModel() {

    private val outfitId: String? = savedStateHandle["outfitId"]
    val isEditMode = outfitId != null

    private val _uiState = MutableStateFlow(OutfitEditorUiState())
    val uiState: StateFlow<OutfitEditorUiState> = _uiState.asStateFlow()

    private var canvasEdited = false

    init {
        loadReferences()
        loadData()
    }

    private fun loadReferences() {
        viewModelScope.launch {
            getReferencesUseCase()
                .onSuccess { refs ->
                    _uiState.value = _uiState.value.copy(references = refs)
                }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            val cachedItems = getCachedClothingItemsUseCase()
            if (cachedItems.isNotEmpty()) {
                _uiState.update { it.copy(availableItems = cachedItems) }
            }
            if (isEditMode && cachedItems.isNotEmpty()) {
                getCachedOutfitsUseCase()
                    .find { it.id == outfitId }
                    ?.let { applyOutfit(it, cachedItems) }
            }

            val itemsRequest = async { getClothingItemsUseCase() }
            val outfitRequest = if (isEditMode) async { getOutfitUseCase(outfitId!!) } else null

            val freshItems = itemsRequest.await().getOrNull()
            if (freshItems != null) {
                _uiState.update { it.copy(availableItems = freshItems) }
            }
            val outfit = outfitRequest?.await()?.getOrNull()
            if (outfit != null && !canvasEdited) {
                applyOutfit(outfit, freshItems ?: cachedItems)
            }
        }
    }

    private fun applyOutfit(outfit: Outfit, items: List<ClothingItem>) {
        val canvasItems = outfit.items.mapNotNull { outfitItem ->
            items.find { it.id == outfitItem.itemId }?.let {
                CanvasItem(
                    clothingItem = it,
                    x = outfitItem.x,
                    y = outfitItem.y,
                    scale = outfitItem.scale
                )
            }
        }
        _uiState.update { it.copy(selectedStyleId = outfit.styleId, canvasItems = canvasItems) }
    }

    fun addItemToCanvas(item: ClothingItem) {
        canvasEdited = true
        val current = _uiState.value.canvasItems.toMutableList()
        current.add(CanvasItem(clothingItem = item, x = 0.1f, y = 0.1f, scale = 1f))
        _uiState.value = _uiState.value.copy(canvasItems = current)
    }

    fun updateItemTransform(index: Int, x: Float, y: Float, scale: Float) {
        canvasEdited = true
        val current = _uiState.value.canvasItems.toMutableList()
        if (index < current.size) {
            current[index] = current[index].copy(x = x, y = y, scale = scale)
            _uiState.value = _uiState.value.copy(canvasItems = current)
        }
    }

    fun updateItemPosition(index: Int, x: Float, y: Float) {
        val current = _uiState.value.canvasItems.toMutableList()
        if (index < current.size) {
            current[index] = current[index].copy(x = x, y = y)
            _uiState.value = _uiState.value.copy(canvasItems = current)
        }
    }

    fun updateItemScale(index: Int, scale: Float) {
        val current = _uiState.value.canvasItems.toMutableList()
        if (index < current.size) {
            current[index] = current[index].copy(scale = scale)
            _uiState.value = _uiState.value.copy(canvasItems = current)
        }
    }

    fun removeItemFromCanvas(index: Int) {
        canvasEdited = true
        val current = _uiState.value.canvasItems.toMutableList()
        if (index < current.size) {
            current.removeAt(index)
            _uiState.value = _uiState.value.copy(canvasItems = current)
        }
    }

    fun onStyleChange(styleId: String) {
        canvasEdited = true
        _uiState.value = _uiState.value.copy(selectedStyleId = styleId, styleError = false)
    }

    fun saveWithCapture(canvasSize: Offset) {
        android.util.Log.d("OutfitEditor", "canvasSize x=${canvasSize.x} y=${canvasSize.y}")
        val state = _uiState.value

        if (state.canvasItems.isEmpty()) {
            messageBus.showError(R.string.error_add_outfit_items)
            return
        }
        if (state.selectedStyleId.isBlank()) {
            _uiState.value = state.copy(styleError = true)
            messageBus.showError(R.string.error_select_style)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val bitmap = withContext(Dispatchers.IO) {
                renderCanvasToBitmap(state.canvasItems, canvasSize)
            }

            val coverUrl = uploadBitmap(bitmap) ?: run {
                _uiState.value = _uiState.value.copy(isLoading = false)
                messageBus.showError(R.string.error_photo_upload)
                return@launch
            }

            val items = state.canvasItems.map {
                OutfitItem(
                    itemId = it.clothingItem.id,
                    x = it.x,
                    y = it.y,
                    scale = it.scale
                )
            }

            val result = if (isEditMode) {
                updateOutfitUseCase(outfitId!!, coverUrl, state.selectedStyleId, items)
            } else {
                createOutfitUseCase(coverUrl, state.selectedStyleId, items)
            }

            result
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isLoading = false, isSaved = true)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    messageBus.showError(e)
                }
        }
    }

    private suspend fun renderCanvasToBitmap(
        items: List<CanvasItem>,
        canvasSize: Offset
    ): Bitmap = withContext(Dispatchers.IO) {
        val outputSize = 1080
        val bitmap = Bitmap.createBitmap(outputSize, outputSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val contentBounds = android.graphics.Rect()

        val imageLoader = coil.ImageLoader(context)
        val scaleX = outputSize / canvasSize.x
        val scaleY = outputSize / canvasSize.y

        items.forEach { canvasItem ->
            try {
                val request = coil.request.ImageRequest.Builder(context)
                    .data(canvasItem.clothingItem.imageUrl.toTrimmedImageUrl())
                    .allowHardware(false)
                    .build()
                val result = imageLoader.execute(request)
                if (result is coil.request.SuccessResult) {
                    val drawable = result.drawable
                    val sourceBitmap = (drawable as android.graphics.drawable.BitmapDrawable).bitmap

                    val itemSizePx = (canvasItem.scale * outputSize * OUTFIT_ITEM_SIZE_RATIO).toInt().coerceAtLeast(1)
                    val x = (canvasItem.x * outputSize)
                    val y = (canvasItem.y * outputSize)

                    val sourceWidth = sourceBitmap.width
                    val sourceHeight = sourceBitmap.height
                    val aspectRatio = sourceWidth.toFloat() / sourceHeight.toFloat()

                    val scaledWidth: Int
                    val scaledHeight: Int
                    if (aspectRatio >= 1f) {
                        scaledWidth = itemSizePx
                        scaledHeight = (itemSizePx / aspectRatio).toInt().coerceAtLeast(1)
                    } else {
                        scaledHeight = itemSizePx
                        scaledWidth = (itemSizePx * aspectRatio).toInt().coerceAtLeast(1)
                    }

                    val left = x + (itemSizePx - scaledWidth) / 2f
                    val top = y + (itemSizePx - scaledHeight) / 2f
                    val scaled = Bitmap.createScaledBitmap(sourceBitmap, scaledWidth, scaledHeight, true)
                    canvas.drawBitmap(scaled, left, top, null)
                    contentBounds.union(
                        left.toInt(),
                        top.toInt(),
                        left.toInt() + scaledWidth,
                        top.toInt() + scaledHeight
                    )
                    scaled.recycle()
                }
            } catch (e: Exception) {
                android.util.Log.e("OutfitEditor", "Failed to draw item: ${canvasItem.clothingItem.id}", e)
            }
        }
        cropToContent(bitmap, contentBounds)
    }

    private fun cropToContent(bitmap: Bitmap, bounds: android.graphics.Rect): Bitmap {
        if (bounds.isEmpty) return bitmap
        val padding = (maxOf(bounds.width(), bounds.height()) * COVER_PADDING_RATIO).toInt()
        val left = (bounds.left - padding).coerceAtLeast(0)
        val top = (bounds.top - padding).coerceAtLeast(0)
        val right = (bounds.right + padding).coerceAtMost(bitmap.width)
        val bottom = (bounds.bottom + padding).coerceAtMost(bitmap.height)
        if (right <= left || bottom <= top) return bitmap
        val cropped = Bitmap.createBitmap(bitmap, left, top, right - left, bottom - top)
        if (cropped != bitmap) bitmap.recycle()
        return cropped
    }

    private suspend fun uploadBitmap(bitmap: Bitmap): String? {
        return withContext(Dispatchers.IO) {
            runCatching {
                val file = File(context.cacheDir, "outfit_cover_${System.currentTimeMillis()}.png")
                val stream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                file.writeBytes(stream.toByteArray())
                val uri = android.net.Uri.fromFile(file)
                cloudinaryUploader.uploadImage(uri, fileName = "outfit.png").getOrNull()
            }.getOrNull()
        }
    }
}

private const val COVER_PADDING_RATIO = 0.06f
const val OUTFIT_ITEM_SIZE_RATIO = 0.26f
const val OUTFIT_ITEM_OVERFLOW_RATIO = 0.25f
