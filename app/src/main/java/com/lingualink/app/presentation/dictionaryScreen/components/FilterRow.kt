package com.lingualink.app.presentation.dictionaryScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.domain.entity.Collection
import com.lingualink.app.utils.ShimmerEffect

@Composable
fun FilterRow(
    selectedFilter: String,
    collections: List<Collection>,
    isLoadingCollections: Boolean,
    onFilterSelected: (String, Long?) -> Unit,
    onManageCollections: () -> Unit
) {

    val allLanguages = stringResource(R.string.all_words)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyRow(
            modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isLoadingCollections) {
                items(3) { ShimmerFilterPlaceholder() }
            } else {
                item {
                    FilterButton(
                        text = allLanguages,
                        isSelected = selectedFilter == allLanguages,
                        onClick = {
                            onFilterSelected(allLanguages, null)
                        })
                }
                items(collections) { collection ->
                    FilterButton(
                        text = collection.name,
                        isSelected = selectedFilter == collection.name,
                        onClick = {
                            onFilterSelected(collection.name, collection.id)
                        })
                }
            }
        }

        IconButton(
            onClick = onManageCollections, modifier = Modifier.size(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.manage_collections),
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun ShimmerFilterPlaceholder() {
    ShimmerEffect(
        modifier = Modifier
            .height(24.dp)
            .width(80.dp)
            .clip(RoundedCornerShape(16.dp)),
        isLoading = true
    ) {}
}

@Composable
fun FilterButton(
    text: String, isSelected: Boolean, onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(end = 4.dp)
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.85f) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}