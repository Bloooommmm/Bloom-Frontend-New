
package id.ac.binus.bloommts.ui.components.dailylog

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.data.model.DailyLog
import id.ac.binus.bloommts.data.model.Flow
import id.ac.binus.bloommts.data.model.Mood
import id.ac.binus.bloommts.data.model.Symptom
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary

@Composable
fun DailyLogSummary(
    log: DailyLog,
    modifier: Modifier = Modifier
) {
    val hasContent = log.flow != null ||
            log.moods.isNotEmpty() ||
            log.symptoms.isNotEmpty() ||
            log.note.isNotBlank()

    if (!hasContent) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = Border,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Daily Log",
            fontSize = 15.sp,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Kolom kiri: Flow dan Symptoms
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                log.flow?.let { flow ->
                    val (flowName, flowIcon) = when (flow) {
                        Flow.LIGHT -> "Light" to R.drawable.ic_flow_light
                        Flow.MEDIUM -> "Medium" to R.drawable.ic_flow_medium
                        Flow.HEAVY -> "Heavy" to R.drawable.ic_flow_heavy
                    }

                    SummaryItem(label = "Flow") {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(flowIcon),
                                contentDescription = flowName,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = flowName,
                                fontSize = 14.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (log.symptoms.isNotEmpty()) {
                    SummaryItem(label = "Symptoms") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            log.symptoms.forEach { symptom ->
                                Text(
                                    text = when (symptom) {
                                        Symptom.CRAMPS -> "⚡  Cramps"
                                        Symptom.HEADACHE -> "🤕  Headache"
                                        Symptom.FATIGUE -> "🥱  Fatigue"
                                        Symptom.BLOATING -> "🎈  Bloating"
                                        Symptom.ACNE -> "🔴  Acne"
                                    },
                                    fontSize = 14.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Kolom kanan: Mood
            Column(
                modifier = Modifier.weight(1f)
            ) {
                if (log.moods.isNotEmpty()) {
                    SummaryItem(label = "Mood") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            log.moods.forEach { mood ->
                                Text(
                                    text = when (mood) {
                                        Mood.HAPPY -> "😊  Happy"
                                        Mood.CALM -> "😌  Calm"
                                        Mood.SAD -> "\uD83D\uDE2D  Sad"
                                        Mood.ANGRY -> "\uD83D\uDE2D  Angry"
                                        Mood.WORRIED -> "\uD83D\uDE2D  Worried"
                                    },
                                    fontSize = 14.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Notes selalu berada di bagian paling bawah
        if (log.note.isNotBlank()) {
            SummaryItem(label = "Notes") {
                Text(
                    text = log.note,
                    fontSize = 14.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 21.sp
                )
            }
        }

    }
}

@Composable
private fun SummaryItem(
    label: String,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
        )

        content()
    }
}
