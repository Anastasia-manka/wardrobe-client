package com.example.wardrobe_client.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wardrobe_client.presentation.theme.InterFont
import com.example.wardrobe_client.presentation.theme.ShugaiBluePrimary
import com.example.wardrobe_client.presentation.theme.ShugaiPlaceholder
import com.example.wardrobe_client.presentation.theme.YauzaFont

@Composable
fun EmptyState(
    title: String,
    hint: String,
    modifier: Modifier = Modifier,
    fillSize: Boolean = true
) {
    Column(
        modifier = modifier
            .then(if (fillSize) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
            .padding(horizontal = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = title,
            fontFamily = YauzaFont,
            fontSize = 22.sp,
            fontWeight = FontWeight.W400,
            color = ShugaiBluePrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = hint,
            fontFamily = InterFont,
            fontSize = 14.sp,
            fontWeight = FontWeight.W500,
            color = ShugaiPlaceholder,
            textAlign = TextAlign.Center
        )
    }
}
