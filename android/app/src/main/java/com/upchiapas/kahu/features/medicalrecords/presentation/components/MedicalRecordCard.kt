package com.upchiapas.kahu.features.medicalrecords.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.ui.components.KahuCard
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta

@Composable
fun MedicalRecordCard(record: MedicalRecord) {
    KahuCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KahuSand),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = record.dateShort,
                    style = MaterialTheme.typography.labelSmall,
                    color = KahuTerracotta
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = KahuDarkCoffee
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KahuMutedText
                )
                if (record.treatment.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tratamiento: ${record.treatment}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KahuDarkCoffee
                    )
                }
            }
        }
    }
}
