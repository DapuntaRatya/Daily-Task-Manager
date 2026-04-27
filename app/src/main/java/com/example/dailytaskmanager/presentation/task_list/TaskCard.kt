// app/src/main/java/com/example/dailytaskmanager/presentation/task_list/TaskCard.kt
package com.example.dailytaskmanager.presentation.task_list

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dailytaskmanager.domain.model.Task
import com.example.dailytaskmanager.domain.model.TaskPriority
import com.example.dailytaskmanager.domain.model.TaskStatus
import com.example.dailytaskmanager.domain.util.TaskStatusResolver
import com.example.dailytaskmanager.ui.theme.DangerContainer
import com.example.dailytaskmanager.ui.theme.HighPriorityBg
import com.example.dailytaskmanager.ui.theme.HighPriorityText
import com.example.dailytaskmanager.ui.theme.LowPriorityBg
import com.example.dailytaskmanager.ui.theme.LowPriorityText
import com.example.dailytaskmanager.ui.theme.StatusCompletedBg
import com.example.dailytaskmanager.ui.theme.StatusCompletedBorder
import com.example.dailytaskmanager.ui.theme.StatusInProgressBg
import com.example.dailytaskmanager.ui.theme.StatusInProgressBorder
import com.example.dailytaskmanager.ui.theme.StatusNotStartedBg
import com.example.dailytaskmanager.ui.theme.StatusNotStartedBorder
import com.example.dailytaskmanager.ui.theme.StatusOverdueBg
import com.example.dailytaskmanager.ui.theme.StatusOverdueBorder
import com.example.dailytaskmanager.ui.theme.SuccessContainer
import com.example.dailytaskmanager.ui.theme.WarningContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class StatusVisualStyle(
    val container: Color,
    val border: Color,
    val chipBg: Color,
    val chipText: Color
)

private data class PriorityVisualStyle(
    val container: Color,
    val text: Color
)

@Composable
fun TaskCard(
    task: Task,
    nowMillis: Long,
    onClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit
) {
    val displayStatus = TaskStatusResolver.resolve(
        storedStatus = task.status,
        dueAt = task.dueAt,
        nowMillis = nowMillis
    )

    val statusStyle = getStatusStyle(displayStatus)
    val priorityStyle = getPriorityStyle(task.priority)

    val interactionSource = remember {
        MutableInteractionSource()
    }

    val isPressed by interactionSource.collectIsPressedAsState()

    val animatedContainer by animateColorAsState(
        targetValue = if (isPressed) {
            statusStyle.container.copy(alpha = 0.82f)
        } else {
            statusStyle.container
        },
        label = "task-card-container"
    )

    val animatedElevation by animateDpAsState(
        targetValue = if (isPressed) 3.dp else 8.dp,
        label = "task-card-elevation"
    )

    val isDone = displayStatus == TaskStatus.DONE

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                onClick()
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = animatedContainer
        ),
        border = BorderStroke(
            width = 1.dp,
            color = statusStyle.border.copy(alpha = 0.35f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = animatedElevation
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = isDone,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = statusStyle.border,
                    uncheckedColor = statusStyle.border,
                    checkmarkColor = Color.White
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (isDone) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                )

                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                InfoLine(
                    label = "Created",
                    value = formatDateTime(task.createdAt)
                )

                InfoLine(
                    label = "Due",
                    value = task.dueAt?.let { formatDateTime(it) } ?: "No deadline"
                )

                if (task.finishedAt != null) {
                    InfoLine(
                        label = "Finished",
                        value = formatDateTime(task.finishedAt)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmallChip(
                        text = task.priority.label,
                        background = priorityStyle.container,
                        content = priorityStyle.text
                    )

                    SmallChip(
                        text = displayStatus.label,
                        background = statusStyle.chipBg,
                        content = statusStyle.chipText
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoLine(
    label: String,
    value: String
) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SmallChip(
    text: String,
    background: Color,
    content: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = background
    ) {
        Text(
            text = text,
            color = content,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 7.dp
            )
        )
    }
}

private fun getStatusStyle(status: TaskStatus): StatusVisualStyle {
    return when (status) {
        TaskStatus.NOT_STARTED -> StatusVisualStyle(
            container = StatusNotStartedBg,
            border = StatusNotStartedBorder,
            chipBg = StatusNotStartedBorder.copy(alpha = 0.14f),
            chipText = StatusNotStartedBorder
        )

        TaskStatus.IN_PROGRESS -> StatusVisualStyle(
            container = StatusInProgressBg,
            border = StatusInProgressBorder,
            chipBg = WarningContainer,
            chipText = StatusInProgressBorder
        )

        TaskStatus.DONE -> StatusVisualStyle(
            container = StatusCompletedBg,
            border = StatusCompletedBorder,
            chipBg = SuccessContainer,
            chipText = StatusCompletedBorder
        )

        TaskStatus.OVERDUE -> StatusVisualStyle(
            container = StatusOverdueBg,
            border = StatusOverdueBorder,
            chipBg = DangerContainer,
            chipText = StatusOverdueBorder
        )
    }
}

private fun getPriorityStyle(priority: TaskPriority): PriorityVisualStyle {
    return when (priority) {
        TaskPriority.HIGH -> PriorityVisualStyle(
            container = HighPriorityBg,
            text = HighPriorityText
        )

        TaskPriority.LOW -> PriorityVisualStyle(
            container = LowPriorityBg,
            text = LowPriorityText
        )
    }
}

private fun formatDateTime(timeMillis: Long): String {
    val formatter = SimpleDateFormat(
        "dd MMM yyyy, HH:mm",
        Locale.getDefault()
    )

    return formatter.format(Date(timeMillis))
}