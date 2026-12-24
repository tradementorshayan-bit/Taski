package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.util.toPersianNumber

/**
 * Non-intrusive 48.dp info icon button that opens a focused contextual explanation dialog.
 * Used inline beside section headers, controls, and status bars without cluttering the layout.
 */
@Composable
fun ContextualInfoButton(
  title: String,
  description: String,
  tips: List<String> = emptyList(),
  modifier: Modifier = Modifier,
  iconTint: Color = TaskyarColors.current.mutedInk,
  onOpenFullGuide: (() -> Unit)? = null,
  testTag: String? = null,
) {
  val colors = TaskyarColors.current
  var showDialog by remember { mutableStateOf(false) }

  Box(
    modifier =
      modifier
        .size(48.dp)
        .clip(CircleShape)
        .clickable { showDialog = true }
        .let { if (testTag != null) it.testTag(testTag) else it },
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.Outlined.Info,
      contentDescription = "راهنما: $title",
      tint = iconTint.copy(alpha = 0.78f),
      modifier = Modifier.size(17.dp),
    )
  }

  if (showDialog) {
    TaskyarModalDialog(
      title = title,
      onDismiss = { showDialog = false },
      icon = Icons.Outlined.Info,
      iconTint = colors.tealText,
      iconBg = colors.tealContainer,
      content = {
        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (tips.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(TaskyarRadius.md),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              tips.forEachIndexed { idx, tip ->
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.Top,
                ) {
                  Text(
                    text = "${(idx + 1).toPersianNumber()}.",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.tealText,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = tip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
        }
      },
      actions = {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (onOpenFullGuide != null) {
            TaskyarSecondaryButton(
              text = "راهنمای کامل",
              onClick = {
                showDialog = false
                onOpenFullGuide()
              },
              modifier = Modifier.weight(1f),
            )
          }
          TaskyarPrimaryButton(
            text = "متوجه شدم",
            onClick = { showDialog = false },
            useDarkSpruce = true,
            height = 48.dp,
            modifier = Modifier.weight(1f),
          )
        }
      },
    )
  }
}

/**
 * Collapsible contextual help accordion used inside dense workflows (Market, Create, Help FAQ).
 * Keeps guidance one tap away without interrupting the main task flow.
 */
@Composable
fun ExpandableHelpBanner(
  title: String,
  summary: String,
  steps: List<String>,
  modifier: Modifier = Modifier,
  initiallyExpanded: Boolean = false,
  testTag: String? = null,
) {
  val colors = TaskyarColors.current
  var expanded by remember { mutableStateOf(initiallyExpanded) }
  val rotation by animateFloatAsState(
    targetValue = if (expanded) 180f else 0f,
    animationSpec = spring(stiffness = 380f),
    label = "help_chevron_rot",
  )

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clickable { expanded = !expanded }
          .padding(horizontal = 4.dp, vertical = 14.dp)
          .let { if (testTag != null) it.testTag(testTag) else it },
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        Text(summary, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
      }
      Icon(
        imageVector = Icons.Rounded.ExpandMore,
        contentDescription = if (expanded) "بستن راهنما" else "باز کردن راهنما",
        tint = if (expanded) colors.tealText else colors.mutedInk,
        modifier = Modifier.size(20.dp).rotate(rotation),
      )
    }

    AnimatedVisibility(
      visible = expanded,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        steps.forEachIndexed { idx, step ->
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Text(
              text = "${(idx + 1).toPersianNumber()}.",
              style = MaterialTheme.typography.labelMedium,
              color = colors.tealText,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = step,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
    HorizontalDivider(color = colors.hairline)
  }
}

/** Whisper-quiet single-line instructional hint strip for forms, inputs, and empty states. */
@Composable
fun InlineHintStrip(
  text: String,
  modifier: Modifier = Modifier,
  accentColor: Color = TaskyarColors.current.mutedInk,
) {
  val colors = TaskyarColors.current
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 2.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(Icons.Outlined.Info, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
    Text(text, style = MaterialTheme.typography.bodySmall, color = colors.mutedInk, modifier = Modifier.weight(1f))
  }
}
