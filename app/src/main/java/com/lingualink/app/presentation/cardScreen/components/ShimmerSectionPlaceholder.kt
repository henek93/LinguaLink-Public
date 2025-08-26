package com.lingualink.app.presentation.cardScreen.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lingualink.app.utils.ShimmerEffect

@Composable
fun ShimmerSectionPlaceholder() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Placeholder for the section title
            ShimmerEffect(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(20.dp),
                isLoading = true
            ) {}

            Spacer(modifier = Modifier.height(8.dp))

            // Placeholder for 2-3 lines of content
            repeat(2) {
                ShimmerEffect(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(16.dp),
                    isLoading = true
                ) {}
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}