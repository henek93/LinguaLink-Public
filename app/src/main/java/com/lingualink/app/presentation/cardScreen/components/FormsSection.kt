package com.lingualink.app.presentation.cardScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lingualink.app.R
import com.lingualink.app.domain.entity.VerbForm

@Composable
fun FormsSection(forms: List<VerbForm>, initialTab: String) {

    val pastTab = stringResource(R.string.past_tab)
    val presentTab = stringResource(R.string.present_tab)
    val futureTab = stringResource(R.string.future_tab)

    var selectedTab by remember { mutableStateOf(initialTab) }
    SectionCard(title = stringResource(R.string.verb_forms_section_title)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TabButton(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp),
                text = pastTab,
                isSelected = selectedTab == pastTab,
                onClick = { selectedTab = pastTab })
            TabButton(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp),
                text = presentTab,
                isSelected = selectedTab == presentTab,
                onClick = { selectedTab = presentTab })
            TabButton(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp),
                text = futureTab,
                isSelected = selectedTab == futureTab,
                onClick = { selectedTab = futureTab })
        }

        val filteredForms = forms.filter { verbForm ->
            when (selectedTab) {
                pastTab -> verbForm.tense.lowercase().contains("past")
                presentTab -> verbForm.tense.lowercase().contains("present")
                futureTab -> verbForm.tense.lowercase().contains("future")
                else -> true
            }
        }

        filteredForms.forEach { verbForm ->
            VerbFormItem(verbForm = verbForm)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}