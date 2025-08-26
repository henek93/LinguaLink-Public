package com.lingualink.app.presentation.signIn.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lingualink.app.R

@Composable
fun TabSelection(
    isEmailTab: Boolean,
    onTabChange: (Boolean) -> Unit
) {
    TabRow(
        selectedTabIndex = if (isEmailTab) 0 else 1,
        modifier = Modifier.padding(bottom = 16.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        indicator = { tabPositions ->
            SecondaryIndicator(
                Modifier.tabIndicatorOffset(tabPositions[if (isEmailTab) 0 else 1]),
                height = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    ) {
        Tab(
            selected = isEmailTab,
            onClick = { onTabChange(true) },
            text = {
                Text(
                    stringResource(R.string.email_tab),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        )
//        Tab(
//            selected = !isEmailTab,
//            onClick = { onTabChange(false) },
//            text = {
//                Text(
//                    stringResource(R.string.phone_tab),
//                    color = MaterialTheme.colorScheme.onSurface
//                )
//            }
//        )
    }
}