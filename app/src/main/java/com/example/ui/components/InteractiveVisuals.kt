package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccountMode
import com.example.model.ComplexityLevel
import com.example.model.RiskLevel
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.util.formatShortToman
import com.example.ui.util.toPersianNumber
import kotlin.math.cos
import kotlin.math.sin

/** Real data item for Employer interactive pipeline visualization. */
data class PipelineStageNode(
  val key: String,
  val label: String,
  val count: Int,
  val accentColor: Color,
)

/**
 * Interactive 4-stage horizontal order pipeline for the Employer Command Center.
 * Uses real delegated order counts and lets the user tap any stage to inspect its orders below.
 */
@Composable
fun OrderPipelineInteractive(
  stages: List<PipelineStageNode>,
  selectedKey: String,
  onSelectStage: (String) -> Unit,
  reducedMotion: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val total = stages.sumOf { it.count }.coerceAtLeast(1)

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Segmented proportional animated bar
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .height(10.dp)
          .clip(RoundedCornerShape(TaskyarRadius.pill))
          .background(colors.hairline),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      stages.forEach { stage ->
        val rawWeight = if (stage.count == 0) 0f else stage.count.toFloat() / total.toFloat()
        val animatedWeight by animateFloatAsState(
          targetValue = rawWeight,
          animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.8f, stiffness = 260f),
          label = "pipeline_w_${stage.key}",
        )
        if (animatedWeight > 0.005f) {
          val isSelected = selectedKey == stage.key || selectedKey == "all"
          Box(
            modifier =
              Modifier.weight(animatedWeight)
                .fillMaxHeight()
                .background(if (isSelected) stage.accentColor else stage.accentColor.copy(alpha = 0.25f))
                .clickable { onSelectStage(if (selectedKey == stage.key) "all" else stage.key) }
          )
        }
      }
    }

    // Tappable stage nodes (each >= 48.dp touch height)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      stages.forEach { stage ->
        val selected = selectedKey == stage.key
        val bg by animateColorAsState(
          targetValue = if (selected) colors.surfaceAlt else Color.Transparent,
          animationSpec = if (reducedMotion) tween(0) else spring(),
          label = "stage_bg_${stage.key}",
        )
        val border by animateColorAsState(
          targetValue = if (selected) stage.accentColor else colors.hairline,
          animationSpec = if (reducedMotion) tween(0) else spring(),
          label = "stage_bd_${stage.key}",
        )
        Surface(
          onClick = { onSelectStage(if (selected) "all" else stage.key) },
          shape = RoundedCornerShape(TaskyarRadius.sm),
          color = bg,
          border = BorderStroke(if (selected) 1.4.dp else 1.dp, border),
          modifier = Modifier.weight(1f).testTag("pipeline_stage_${stage.key}"),
        ) {
          Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(stage.accentColor))
              Text(
                text = stage.count.toPersianNumber(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              text = stage.label,
              style = MaterialTheme.typography.labelSmall,
              color = if (selected) MaterialTheme.colorScheme.onSurface else colors.mutedInk,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

/** Real open job point plotted onto the Employee's interactive time-window arc. */
data class DialTaskMarker(
  val id: String,
  val deadlineHour: Int,
  val netToman: Long,
  val meetsFloor: Boolean,
)

/**
 * Interactive semicircular Availability Dial for Employee Home.
 * Plots real open market tasks by deadline hour along a 17:00 → 23:00 arc and lets
 * the user adjust their free-until hour with accessible 48.dp controls and animated sweep.
 */
@Composable
fun DailyAvailabilityDial(
  freeUntilHour: Int,
  onSelectHour: (Int) -> Unit,
  allOpenTasks: List<DialTaskMarker>,
  reducedMotion: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val minHour = 18
  val maxHour = 23
  val fraction = ((freeUntilHour.coerceIn(minHour, maxHour) - minHour).toFloat() / (maxHour - minHour).toFloat())
  val sweepProgress by animateFloatAsState(
    targetValue = fraction,
    animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.78f, stiffness = 220f),
    label = "dial_sweep",
  )

  val matchingTasks = allOpenTasks.filter { it.deadlineHour <= freeUntilHour }
  val potentialNet = matchingTasks.sumOf { it.netToman }
  val arcTrackColor = colors.hairline
  val activeColor = colors.tealAccent
  val amberColor = colors.amberAccent
  val surfaceColor = MaterialTheme.colorScheme.surface
  val inkColor = MaterialTheme.colorScheme.onSurface

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Box(
      modifier = Modifier.fillMaxWidth().height(178.dp),
      contentAlignment = Alignment.BottomCenter,
    ) {
      Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp)) {
        val strokeWidth = 10.dp.toPx()
        val radius = (size.width / 2f).coerceAtMost(size.height - 20.dp.toPx())
        val center = Offset(size.width / 2f, size.height - 14.dp.toPx())
        val topLeft = Offset(center.x - radius, center.y - radius)
        val arcSize = Size(radius * 2f, radius * 2f)

        // Base semicircular track (180 deg)
        drawArc(
          color = arcTrackColor,
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )

        // Animated active time window sweep
        if (sweepProgress > 0f) {
          drawArc(
            color = activeColor,
            startAngle = 180f,
            sweepAngle = 180f * sweepProgress.coerceIn(0.02f, 1f),
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )
        }

        // Hour tick dots along track
        for (h in minHour..maxHour) {
          val t = (h - minHour).toFloat() / (maxHour - minHour).toFloat()
          val angleRad = Math.toRadians((180.0 + 180.0 * t))
          val dotX = center.x + (radius * cos(angleRad)).toFloat()
          val dotY = center.y + (radius * sin(angleRad)).toFloat()
          val inside = h <= freeUntilHour
          drawCircle(
            color = if (inside) surfaceColor else arcTrackColor,
            radius = 3.dp.toPx(),
            center = Offset(dotX, dotY),
          )
        }

        // Real task dots plotted just outside the arc by deadline hour
        val grouped = allOpenTasks.groupBy { it.deadlineHour.coerceIn(minHour, maxHour) }
        grouped.forEach { (hour, tasks) ->
          val t = (hour - minHour).toFloat() / (maxHour - minHour).toFloat()
          val angleRad = Math.toRadians((180.0 + 180.0 * t))
          tasks.take(4).forEachIndexed { stackIdx, task ->
            val r = radius + 16.dp.toPx() + (stackIdx * 9.dp.toPx())
            val mx = center.x + (r * cos(angleRad)).toFloat()
            val my = center.y + (r * sin(angleRad)).toFloat()
            val active = task.deadlineHour <= freeUntilHour
            drawCircle(
              color =
                when {
                  !active -> arcTrackColor
                  task.meetsFloor -> activeColor
                  else -> amberColor
                },
              radius = if (active) 4.5.dp.toPx() else 3.5.dp.toPx(),
              center = Offset(mx, my),
            )
          }
        }

        // Current knob indicator at sweep tip
        val knobAngle = Math.toRadians(180.0 + 180.0 * sweepProgress)
        val kx = center.x + (radius * cos(knobAngle)).toFloat()
        val ky = center.y + (radius * sin(knobAngle)).toFloat()
        drawCircle(color = activeColor.copy(alpha = 0.22f), radius = 14.dp.toPx(), center = Offset(kx, ky))
        drawCircle(color = surfaceColor, radius = 8.dp.toPx(), center = Offset(kx, ky))
        drawCircle(color = inkColor, radius = 4.dp.toPx(), center = Offset(kx, ky))
      }

      // Live centered summary inside the dial
      Column(
        modifier = Modifier.padding(bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        AnimatedContent(
          targetState = matchingTasks.size,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "dial_match_count",
        ) { count ->
          Text(
            text = "${count.toPersianNumber()} فرصت",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.tealText,
            fontWeight = FontWeight.Bold,
          )
        }
        Text(
          text = if (freeUntilHour >= 23) "همهٔ زمان‌ها" else "تا ساعت ${freeUntilHour.toPersianNumber()}:۰۰",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text =
            if (matchingTasks.isEmpty()) "بازه را بازتر کنید"
            else "مجموع بالقوه: ${potentialNet.formatShortToman()}",
          style = MaterialTheme.typography.labelSmall,
          color = colors.mutedInk,
        )
      }
    }

    // Accessible steppers + direct hour selector pills (all >= 48.dp touch targets)
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        onClick = { if (freeUntilHour > minHour) onSelectHour(freeUntilHour - 1) },
        enabled = freeUntilHour > minHour,
        shape = CircleShape,
        color = colors.surfaceAlt,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = Modifier.size(48.dp).testTag("dial_minus_hour"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            Icons.Rounded.Remove,
            contentDescription = "یک ساعت کمتر",
            tint = if (freeUntilHour > minHour) MaterialTheme.colorScheme.onSurface else colors.mutedInk.copy(alpha = 0.4f),
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf(18 to "۱۸", 19 to "۱۹", 20 to "۲۰", 21 to "۲۱", 22 to "۲۲", 23 to "همه").forEach { (h, lbl) ->
          val sel = freeUntilHour == h
          Box(
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(TaskyarRadius.xs))
                .background(if (sel) colors.tealContainer else Color.Transparent)
                .clickable { onSelectHour(h) },
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = lbl,
              style = MaterialTheme.typography.labelSmall,
              color = if (sel) colors.tealText else colors.mutedInk,
              fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
            )
          }
        }
      }

      Surface(
        onClick = { if (freeUntilHour < maxHour) onSelectHour(freeUntilHour + 1) },
        enabled = freeUntilHour < maxHour,
        shape = CircleShape,
        color = colors.surfaceAlt,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = Modifier.size(48.dp).testTag("dial_plus_hour"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            Icons.Rounded.Add,
            contentDescription = "یک ساعت بیشتر",
            tint = if (freeUntilHour < maxHour) MaterialTheme.colorScheme.onSurface else colors.mutedInk.copy(alpha = 0.4f),
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

/**
 * Calm, purposeful waiting-state workspace when waiting on the other party
 * (e.g. Employee waiting for proposal review, or Employer waiting for incoming bids).
 * Shows real state, what happens next, and direct action without fake progress bars.
 */
@Composable
fun WaitingStateWorkspace(
  title: String,
  statusSubtitle: String,
  nextStepNote: String,
  actionNeededByUser: Boolean,
  primaryActionLabel: String? = null,
  onPrimaryAction: (() -> Unit)? = null,
  secondaryActionLabel: String? = null,
  onSecondaryAction: (() -> Unit)? = null,
  reducedMotion: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val pulseScale =
    if (reducedMotion) {
      1f
    } else {
      val transition = rememberInfiniteTransition(label = "waiting_pulse")
      val p by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(animation = tween(1800, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "pulse_scale",
      )
      p
    }
  val pulseAlpha = if (reducedMotion) 0.16f else (1.28f - pulseScale).coerceIn(0.08f, 0.28f)
  val accent = if (actionNeededByUser) colors.amberAccent else colors.tealAccent
  val accentText = if (actionNeededByUser) colors.amberInk else colors.tealText

  Surface(
    shape = RoundedCornerShape(TaskyarRadius.md),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, colors.hairline),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = accent.copy(alpha = pulseAlpha), radius = (size.minDimension / 2f) * pulseScale.coerceAtMost(1.0f))
            drawCircle(color = accent.copy(alpha = 0.16f), radius = size.minDimension * 0.34f)
            drawCircle(color = accent, radius = size.minDimension * 0.12f)
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
          Text(statusSubtitle, style = MaterialTheme.typography.labelSmall, color = accentText, fontWeight = FontWeight.Medium)
        }
      }

      HorizontalDivider(color = colors.hairline)

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.padding(top = 1.dp).size(15.dp))
        Text(nextStepNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
      }

      if (primaryActionLabel != null || secondaryActionLabel != null) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (secondaryActionLabel != null && onSecondaryAction != null) {
            TaskyarSecondaryButton(
              text = secondaryActionLabel,
              onClick = onSecondaryAction,
              tint = colors.coralAccent,
              borderColor = colors.coralBorder,
              modifier = Modifier.weight(1f),
            )
          }
          if (primaryActionLabel != null && onPrimaryAction != null) {
            TaskyarPrimaryButton(
              text = primaryActionLabel,
              onClick = onPrimaryAction,
              useDarkSpruce = false,
              height = 48.dp,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

/**
 * Interactive 2D Risk × Complexity coordinate matrix for CreateTaskScreen Step 3.
 * Animates the real position of the current task draft across both independent axes.
 */
@Composable
fun InteractiveRiskComplexityMatrix(
  risk: RiskLevel,
  complexity: ComplexityLevel,
  reducedMotion: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val targetX = (complexity.code.toFloat() / 4f).coerceIn(0f, 1f)
  val targetY =
    when (risk) {
      RiskLevel.GREEN -> 0.14f
      RiskLevel.YELLOW -> 0.42f
      RiskLevel.ORANGE -> 0.7f
      RiskLevel.RED -> 0.9f
    }
  val animX by animateFloatAsState(
    targetValue = targetX,
    animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.75f, stiffness = 260f),
    label = "matrix_x",
  )
  val animY by animateFloatAsState(
    targetValue = targetY,
    animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.75f, stiffness = 260f),
    label = "matrix_y",
  )
  val dotColor =
    when (risk) {
      RiskLevel.GREEN -> colors.successAccent
      RiskLevel.YELLOW -> colors.amberAccent
      RiskLevel.ORANGE -> Color(0xFFE06D2B)
      RiskLevel.RED -> colors.coralAccent
    }
  val gridLine = colors.hairline
  val dash = remember { PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f) }

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(168.dp)
          .clip(RoundedCornerShape(TaskyarRadius.sm))
          .background(colors.surfaceAlt),
    ) {
      Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
        val w = size.width
        val h = size.height

        // Subtle risk-band shading (bottom=safe green, top=blocked red)
        drawRect(color = colors.successAccent.copy(alpha = 0.08f), topLeft = Offset(0f, h * 0.70f), size = Size(w, h * 0.30f))
        drawRect(color = colors.amberAccent.copy(alpha = 0.08f), topLeft = Offset(0f, h * 0.42f), size = Size(w, h * 0.28f))
        drawRect(color = Color(0xFFE06D2B).copy(alpha = 0.08f), topLeft = Offset(0f, h * 0.18f), size = Size(w, h * 0.24f))
        drawRect(color = colors.coralAccent.copy(alpha = 0.11f), topLeft = Offset(0f, 0f), size = Size(w, h * 0.18f))

        // Vertical complexity lines (L0..L4)
        for (i in 0..4) {
          val x = w * (i / 4f)
          drawLine(color = gridLine, start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 1.dp.toPx())
        }
        // Horizontal risk bands
        listOf(0.18f, 0.42f, 0.70f).forEach { yFrac ->
          val y = h * yFrac
          drawLine(color = gridLine, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1.dp.toPx(), pathEffect = dash)
        }

        // Crosshair + animated task beacon
        val px = w * animX
        val py = h * (1f - animY)
        drawLine(color = dotColor.copy(alpha = 0.45f), start = Offset(px, 0f), end = Offset(px, h), strokeWidth = 1.2.dp.toPx(), pathEffect = dash)
        drawLine(color = dotColor.copy(alpha = 0.45f), start = Offset(0f, py), end = Offset(w, py), strokeWidth = 1.2.dp.toPx(), pathEffect = dash)
        drawCircle(color = dotColor.copy(alpha = 0.22f), radius = 16.dp.toPx(), center = Offset(px, py))
        drawCircle(color = dotColor, radius = 7.dp.toPx(), center = Offset(px, py))
        drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = Offset(px, py))
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text("پیچیدگی: L0 (ریزکار)", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
      Text("سطح فعلی: L${complexity.code.toPersianNumber()} • ریسک ${risk.label}", style = MaterialTheme.typography.labelSmall, color = dotColor, fontWeight = FontWeight.SemiBold)
      Text("L4 (تکراری)", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
    }
  }
}

/**
 * Animated confirmation overlay with hand-drawn Canvas checkmark for key moments
 * (publishing a task, submitting a proposal, accepting delivery, confirming settlement).
 */
@Composable
fun ActionConfirmationBanner(
  visible: Boolean,
  title: String,
  subtitle: String,
  reducedMotion: Boolean = false,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val checkProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

  LaunchedEffect(visible, title) {
    if (visible) {
      if (reducedMotion) {
        checkProgress.snapTo(1f)
      } else {
        checkProgress.snapTo(0f)
        checkProgress.animateTo(1f, animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing))
      }
    }
  }

  AnimatedVisibility(
    visible = visible,
    enter = if (reducedMotion) fadeIn(tween(80)) else fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = 0.72f)),
    exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.95f),
    modifier = modifier,
  ) {
    Surface(
      onClick = onDismiss,
      shape = RoundedCornerShape(TaskyarRadius.lg),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.2.dp, colors.successAccent),
      shadowElevation = 6.dp,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier.size(38.dp).clip(CircleShape).background(colors.successContainer),
          contentAlignment = Alignment.Center,
        ) {
          val strokeColor = colors.successAccent
          Canvas(modifier = Modifier.size(20.dp)) {
            val path =
              Path().apply {
                moveTo(size.width * 0.16f, size.height * 0.52f)
                lineTo(size.width * 0.40f, size.height * 0.76f)
                lineTo(size.width * 0.84f, size.height * 0.28f)
              }
            val measure = PathMeasure()
            measure.setPath(path, false)
            val drawn = Path()
            measure.getSegment(0f, measure.length * checkProgress.value, drawn, true)
            drawPath(
              path = drawn,
              color = strokeColor,
              style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
          Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
      }
    }
  }
}

/**
 * Brief role-switch transition indicator communicating the workspace change clearly.
 */
@Composable
fun RoleSwitchToastOverlay(
  visible: Boolean,
  mode: AccountMode,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val isEmployer = mode == AccountMode.EMPLOYER
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.9f, animationSpec = spring(dampingRatio = 0.72f)),
    exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.95f),
    modifier = modifier,
  ) {
    Surface(
      shape = RoundedCornerShape(TaskyarRadius.pill),
      color = if (colors.isDark) colors.surfaceElevated else colors.navyHero,
      border = BorderStroke(1.dp, if (colors.isDark) colors.tealBorder else Color.Transparent),
      shadowElevation = 6.dp,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = if (isEmployer) Icons.Rounded.BusinessCenter else Icons.Rounded.WorkOutline,
          contentDescription = null,
          tint = if (colors.isDark) colors.tealAccent else colors.tealGlow,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = if (isEmployer) "میز کار کارفرما فعال شد" else "فضای انجام‌دهنده فعال شد",
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}
