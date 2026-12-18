package com.example.wardrobe_client.presentation.screens.clothing

import com.example.wardrobe_client.presentation.theme.ShugaiDanger
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import com.example.wardrobe_client.R
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.wardrobe_client.presentation.theme.*

@Composable
fun PhotoPickerBlock(
    uri: Uri?,
    onGallery: () -> Unit,
    onCamera: () -> Unit,
    isError: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, if (isError) ShugaiDanger else Color(0xFFD9D9D9), RoundedCornerShape(16.dp))
            .background(ShugaiSurface),
        contentAlignment = Alignment.Center
    ) {
        if (uri != null) {
            AsyncImage(
                model = uri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ItemFormPhotoButton(label = stringResource(R.string.clothing_photo_camera), onClick = onCamera)
                ItemFormPhotoButton(label = stringResource(R.string.clothing_photo_gallery), onClick = onGallery)
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AddAPhoto,
                    contentDescription = null,
                    tint = ShugaiPlaceholder,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = stringResource(R.string.clothing_photo_upload),
                    fontSize = 13.sp,
                    color = ShugaiPlaceholder,
                    fontFamily = InterFont
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ItemFormPhotoButton(label = stringResource(R.string.clothing_photo_camera), onClick = onCamera)
                    ItemFormPhotoButton(label = stringResource(R.string.clothing_photo_gallery), onClick = onGallery)
                }
            }
        }
    }
}

@Composable
fun EditPhotoBlock(
    newUri: Uri?,
    existingUrl: String,
    onGallery: () -> Unit,
    onCamera: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, Color(0xFFD9D9D9), RoundedCornerShape(16.dp))
            .background(ShugaiSurface),
        contentAlignment = Alignment.Center
    ) {
        val imageModel: Any? = newUri ?: existingUrl.ifBlank { null }

        if (imageModel != null) {
            AsyncImage(
                model = imageModel,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.AddAPhoto,
                contentDescription = null,
                tint = ShugaiPlaceholder,
                modifier = Modifier.size(36.dp)
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ItemFormPhotoButton(label = stringResource(R.string.clothing_photo_camera), onClick = onCamera)
            ItemFormPhotoButton(label = stringResource(R.string.clothing_photo_gallery), onClick = onGallery)
        }
    }
}

@Composable
fun ItemFormPhotoButton(label: String, onClick: () -> Unit) {
    val icon = if (label == "Камера") Icons.Default.CameraAlt else Icons.Default.Photo
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .border(0.5.dp, Color(0xFFD9D9D9), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = ShugaiTextSecondary
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontFamily = InterFont,
            color = ShugaiTextSecondary
        )
    }
}

@Composable
fun AddItemSelectorField(
    label: String,
    value: String?,
    placeholder: String,
    onClick: () -> Unit,
    isError: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.W500,
            color = ShugaiBluePrimary,
            fontFamily = InterFont
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(51.dp)
                .clip(RoundedCornerShape(30.dp))
                .border(1.5.dp, if (isError) ShugaiDanger else Color(0xFFD9D9D9), RoundedCornerShape(30.dp))
                .background(Color.White)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value ?: placeholder,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = InterFont,
                color = if (value != null) ShugaiTextPrimary else Color(0xFF8B8B8B),
                maxLines = 1,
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
}

@Composable
fun AddItemTextField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    minLines: Int = 1
) {
    val multiline = minLines > 1
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(if (multiline) 20.dp else 30.dp)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.W500,
            color = ShugaiBluePrimary,
            fontFamily = InterFont
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            minLines = minLines,
            singleLine = !multiline,
            textStyle = TextStyle(
                fontFamily = InterFont,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = ShugaiTextPrimary
            ),
            cursorBrush = SolidColor(ShugaiBluePrimary),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (multiline) Modifier else Modifier.height(51.dp))
                .onFocusChanged { focused = it.isFocused }
                .clip(shape)
                .border(1.5.dp, if (focused) ShugaiBluePrimary else Color(0xFFD9D9D9), shape)
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = if (multiline) 14.dp else 0.dp),
            decorationBox = { innerTextField ->
                Box(
                    modifier = if (multiline) Modifier.fillMaxWidth() else Modifier.fillMaxSize(),
                    contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontFamily = InterFont,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF8B8B8B)
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}
