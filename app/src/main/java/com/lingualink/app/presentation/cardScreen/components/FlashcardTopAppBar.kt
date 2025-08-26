package com.lingualink.app.presentation.cardScreen.components

import androidx.compose.material.icons.Icons.AutoMirrored
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lingualink.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardTopAppBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = {
        Text(
            text = stringResource(R.string.flashcard_title),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }, navigationIcon = {
        IconButton(onClick = onBackClick) {
            Icon(
                AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back_content_description),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }, colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface
    )
    )
}