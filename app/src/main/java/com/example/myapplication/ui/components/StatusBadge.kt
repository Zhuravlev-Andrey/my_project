package com.example.myapplication.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.ui.theme.StatusAboveContainer
import com.example.myapplication.ui.theme.StatusAboveContent
import com.example.myapplication.ui.theme.StatusBelowContainer
import com.example.myapplication.ui.theme.StatusBelowContent
import com.example.myapplication.ui.theme.StatusCompletedContainer
import com.example.myapplication.ui.theme.StatusCompletedContent
import com.example.myapplication.ui.theme.StatusNormalContainer
import com.example.myapplication.ui.theme.StatusNormalContent
import com.example.myapplication.ui.theme.StatusSkippedContainer
import com.example.myapplication.ui.theme.StatusSkippedContent

enum class StatusBadgeKind {
    BELOW,
    NORMAL,
    ABOVE,
    SKIPPED,
    COMPLETED,
}

fun ExerciseStatus.toBadgeKind(): StatusBadgeKind = when (this) {
    ExerciseStatus.BELOW -> StatusBadgeKind.BELOW
    ExerciseStatus.NORMAL -> StatusBadgeKind.NORMAL
    ExerciseStatus.ABOVE -> StatusBadgeKind.ABOVE
}

@Composable
fun StatusBadge(kind: StatusBadgeKind, modifier: Modifier = Modifier) {
    val label = stringResource(
        when (kind) {
            StatusBadgeKind.BELOW -> R.string.status_below
            StatusBadgeKind.NORMAL -> R.string.status_normal
            StatusBadgeKind.ABOVE -> R.string.status_above
            StatusBadgeKind.SKIPPED -> R.string.status_skipped
            StatusBadgeKind.COMPLETED -> R.string.status_completed
        },
    )
    val container: Color
    val content: Color
    val iconRes: Int
    when (kind) {
        StatusBadgeKind.BELOW -> {
            container = StatusBelowContainer
            content = StatusBelowContent
            iconRes = R.drawable.ic_arrow_downward
        }
        StatusBadgeKind.NORMAL -> {
            container = StatusNormalContainer
            content = StatusNormalContent
            iconRes = R.drawable.ic_check
        }
        StatusBadgeKind.ABOVE -> {
            container = StatusAboveContainer
            content = StatusAboveContent
            iconRes = R.drawable.ic_arrow_upward
        }
        StatusBadgeKind.SKIPPED -> {
            container = StatusSkippedContainer
            content = StatusSkippedContent
            iconRes = R.drawable.ic_block
        }
        StatusBadgeKind.COMPLETED -> {
            container = StatusCompletedContainer
            content = StatusCompletedContent
            iconRes = R.drawable.ic_task_alt
        }
    }
    val description = stringResource(R.string.cd_status, label)
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = description },
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, content.copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 32.dp)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
