package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AccountMode
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import kotlin.math.abs
import kotlin.math.roundToInt

/** Tactile spring press scale modifier for primary buttons, chips, and interactive tiles. */
fun Modifier.pressScale(
  interactionSource: MutableInteractionSource,
  pressedScale: Float = 0.96f,
): Modifier = composed {
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) pressedScale else 1f,
    animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f),
    label = "press_scale",
  )
  this.scale(scale)
}

/** Primary pill action button with spring press physics. */
@Composable
fun TaskyarPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: ImageVector? = null,
  useDarkSpruce: Boolean = false,
  height: Dp = 50.dp,
) {
  val colors = TaskyarColors.current
  val interaction = remember { MutableInteractionSource() }
  val container = if (useDarkSpruce) colors.navyHero else colors.tealAccent
  val content = if (useDarkSpruce) Color.White else if (colors.isDark) colors.navyHeroDeep else Color.White

  Button(
    onClick = onClick,
    enabled = enabled,
    interactionSource = interaction,
    shape = RoundedCornerShape(TaskyarRadius.md),
    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = container,
        contentColor = content,
        disabledContainerColor = colors.surfaceAlt,
        disabledContentColor = colors.mutedInk,
      ),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    modifier = modifier.height(height).pressScale(interaction, 0.985f),
  ) {
    if (icon != null) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(6.dp))
    }
    Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}

/** Secondary outlined button with crisp hairline border. */
@Composable
fun TaskyarSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  tint: Color? = null,
  borderColor: Color? = null,
  height: Dp = 48.dp,
) {
  val colors = TaskyarColors.current
  val interaction = remember { MutableInteractionSource() }
  val fg = tint ?: MaterialTheme.colorScheme.onSurface
  val border = borderColor ?: colors.cardBorder

  OutlinedButton(
    onClick = onClick,
    interactionSource = interaction,
    shape = RoundedCornerShape(TaskyarRadius.md),
    border = BorderStroke(1.dp, border),
    colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = fg),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    modifier = modifier.height(height).pressScale(interaction, 0.985f),
  ) {
    if (icon != null) {
      Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(6.dp))
    }
    Text(text, style = MaterialTheme.typography.labelLarge, color = fg, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}

/** Bespoke filter/option chip replacing raw Material FilterChip across all screens. */
@Composable
fun TaskyarChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  accentColor: Color = TaskyarColors.current.tealAccent,
  accentContainer: Color = TaskyarColors.current.tealContainer,
  accentInk: Color = TaskyarColors.current.tealText,
) {
  val colors = TaskyarColors.current
  val interaction = remember { MutableInteractionSource() }
  val bg by animateColorAsState(if (selected) accentContainer else MaterialTheme.colorScheme.surface, spring(), label = "chip_bg")
  val border by animateColorAsState(if (selected) accentColor else colors.hairline, spring(), label = "chip_border")
  val fg by animateColorAsState(if (selected) accentInk else MaterialTheme.colorScheme.onSurfaceVariant, spring(), label = "chip_fg")

  Box(
    modifier =
      modifier
        .height(48.dp)
        .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(TaskyarRadius.sm),
      color = bg,
      border = BorderStroke(1.dp, border),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        if (leadingIcon != null) {
          Icon(leadingIcon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
        }
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = fg,
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
          maxLines = 1,
        )
      }
    }
  }
}

/** Tactile recessed squircle text field replacing raw Material OutlinedTextField styling. */
@Composable
fun TaskyarTextField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  label: String? = null,
  placeholder: String? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
  enabled: Boolean = true,
  singleLine: Boolean = true,
  minLines: Int = 1,
  maxLines: Int = if (singleLine) 1 else 5,
  cornerRadius: Dp = TaskyarRadius.md,
) {
  val colors = TaskyarColors.current
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    enabled = enabled,
    singleLine = singleLine,
    minLines = minLines,
    maxLines = maxLines,
    label = label?.let { { Text(it, style = MaterialTheme.typography.labelMedium) } },
    placeholder = placeholder?.let { { Text(it, style = MaterialTheme.typography.bodySmall, color = colors.mutedInk) } },
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    shape = RoundedCornerShape(cornerRadius),
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.tealAccent,
        unfocusedBorderColor = colors.cardBorder,
        disabledBorderColor = colors.hairline,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = colors.surfaceAlt.copy(alpha = 0.72f),
        disabledContainerColor = colors.surfaceAlt.copy(alpha = 0.45f),
        cursorColor = colors.tealAccent,
        focusedLabelColor = colors.tealText,
      ),
    modifier = modifier.fillMaxWidth(),
  )
}

/** Custom animated circular checkbox with spring checkmark bounce. */
@Composable
fun TaskyarCheckCircle(
  checked: Boolean,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
  accentColor: Color = TaskyarColors.current.tealAccent,
) {
  val colors = TaskyarColors.current
  val bg by animateColorAsState(if (checked) accentColor else MaterialTheme.colorScheme.surface, spring(), label = "chk_bg")
  val border by animateColorAsState(if (checked) accentColor else colors.cardBorder, spring(), label = "chk_border")
  val scale by animateFloatAsState(if (checked) 1f else 0.92f, spring(dampingRatio = 0.55f), label = "chk_scale")

  Box(
    modifier = modifier.size(48.dp).clickable(onClick = onToggle),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.size(26.dp)
          .scale(scale)
          .clip(CircleShape)
          .background(bg)
          .border(1.8.dp, border, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      if (checked) {
        Icon(
          Icons.Rounded.Check,
          contentDescription = "انتخاب شده",
          tint = if (colors.isDark) colors.navyHeroDeep else Color.White,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

/** Custom animated pill theme switch with embedded Sun / Moon orb. */
@Composable
fun TaskyarThemeSwitch(
  isDark: Boolean,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val trackBg by animateColorAsState(
    targetValue = if (isDark) colors.navyHeroMid else colors.amberContainer,
    animationSpec = spring(),
    label = "switch_track",
  )
  val border by animateColorAsState(
    targetValue = if (isDark) colors.tealBorder else colors.amberBorder,
    animationSpec = spring(),
    label = "switch_border",
  )
  val orbOffset by animateDpAsState(
    targetValue = if (isDark) 26.dp else 0.dp,
    animationSpec = spring(dampingRatio = 0.65f),
    label = "switch_orb",
  )

  Box(
    modifier =
      modifier
        .height(48.dp)
        .width(62.dp)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onToggle,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.width(58.dp)
          .height(32.dp)
          .clip(RoundedCornerShape(TaskyarRadius.pill))
          .background(trackBg)
          .border(1.2.dp, border, RoundedCornerShape(TaskyarRadius.pill))
          .padding(3.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      Box(
        modifier =
          Modifier.offset(x = orbOffset)
            .size(26.dp)
            .clip(CircleShape)
            .background(if (isDark) colors.tealAccent else colors.amberAccent),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
          contentDescription = if (isDark) "حالت شب" else "حالت روز",
          tint = if (isDark) colors.navyHeroDeep else Color.White,
          modifier = Modifier.size(15.dp),
        )
      }
    }
  }
}

/** Precision RTL-aware pill slider replacing thin raw Material Slider. */
@Composable
fun TaskyarPrecisionSlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  valueRange: ClosedFloatingPointRange<Float>,
  modifier: Modifier = Modifier,
  steps: Int = 0,
  accentColor: Color = TaskyarColors.current.tealAccent,
) {
  val colors = TaskyarColors.current
  val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
  val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f)
  val rawFrac = ((value - valueRange.start) / span).coerceIn(0f, 1f)
  val density = LocalDensity.current

  fun snapValue(frac: Float): Float {
    val clamped = frac.coerceIn(0f, 1f)
    val snapped =
      if (steps > 0) {
        val count = steps + 1
        (clamped * count).roundToInt().toFloat() / count
      } else clamped
    return valueRange.start + snapped * span
  }

  val currentValue by rememberUpdatedState(value)
  val currentOnChange by rememberUpdatedState(onValueChange)

  BoxWithConstraints(
    modifier = modifier.fillMaxWidth().height(48.dp),
    contentAlignment = Alignment.Center,
  ) {
    val trackPx = with(density) { (maxWidth - 26.dp).toPx() }.coerceAtLeast(1f)
    val padPx = with(density) { 13.dp.toPx() }
    val minStepDelta = if (steps > 0) span / ((steps + 1) * 4f) else span * 0.002f

    fun emitFromX(x: Float) {
      val f = ((x - padPx) / trackPx).coerceIn(0f, 1f)
      val logical = if (isRtl) 1f - f else f
      val snapped = snapValue(logical)
      if (abs(snapped - currentValue) >= minStepDelta) {
        currentOnChange(snapped)
      }
    }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .pointerInput(valueRange, steps, isRtl, trackPx) {
            detectTapGestures { offset -> emitFromX(offset.x) }
          }
          .pointerInput(valueRange, steps, isRtl, trackPx) {
            detectHorizontalDragGestures(
              onDragStart = { offset -> emitFromX(offset.x) },
              onHorizontalDrag = { change, _ ->
                change.consume()
                emitFromX(change.position.x)
              },
            )
          },
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxWidth().height(32.dp)) {
        val pad = 13.dp.toPx()
        val cy = size.height / 2f
        val startX = pad
        val endX = size.width - pad
        val usableW = (endX - startX).coerceAtLeast(1f)
        val thumbX = if (isRtl) endX - rawFrac * usableW else startX + rawFrac * usableW

        // Track background
        drawLine(
          color = colors.hairline,
          start = Offset(startX, cy),
          end = Offset(endX, cy),
          strokeWidth = 7.dp.toPx(),
          cap = StrokeCap.Round,
        )

        // Active track segment
        drawLine(
          color = accentColor,
          start = Offset(if (isRtl) endX else startX, cy),
          end = Offset(thumbX, cy),
          strokeWidth = 7.dp.toPx(),
          cap = StrokeCap.Round,
        )

        // Optional tick dots
        if (steps in 1..15) {
          val totalTicks = steps + 1
          for (i in 0..totalTicks) {
            val f = i.toFloat() / totalTicks
            val tx = if (isRtl) endX - f * usableW else startX + f * usableW
            drawCircle(
              color = if (f <= rawFrac) Color.White.copy(alpha = 0.7f) else colors.cardBorder,
              radius = 2.dp.toPx(),
              center = Offset(tx, cy),
            )
          }
        }

        // Thumb halo + crisp ringed orb
        drawCircle(color = accentColor.copy(alpha = 0.18f), radius = 15.dp.toPx(), center = Offset(thumbX, cy))
        drawCircle(color = Color.White, radius = 10.dp.toPx(), center = Offset(thumbX, cy))
        drawCircle(color = accentColor, radius = 10.dp.toPx(), center = Offset(thumbX, cy), style = Stroke(width = 3.dp.toPx()))
      }
    }
  }
}

/** Crisp architectural hairline divider replacing gimmicky ticket punch-out notches. */
@Composable
fun TicketPerforationRow(
  lineColor: Color = TaskyarColors.current.hairline,
  notchColor: Color = MaterialTheme.colorScheme.background,
  notchRadius: Dp = 1.dp,
  modifier: Modifier = Modifier,
) {
  HorizontalDivider(modifier = modifier.fillMaxWidth(), thickness = 1.dp, color = lineColor)
}

/** Art-directed modal dialog shell replacing raw stock AlertDialogs. */
@Composable
fun TaskyarModalDialog(
  title: String,
  onDismiss: () -> Unit,
  icon: ImageVector? = null,
  iconTint: Color = TaskyarColors.current.tealText,
  iconBg: Color = TaskyarColors.current.tealContainer,
  content: @Composable ColumnScope.() -> Unit,
  actions: @Composable () -> Unit,
) {
  val colors = TaskyarColors.current
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(TaskyarRadius.xl),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, colors.cardBorder),
      shadowElevation = 0.dp,
      modifier = Modifier.fillMaxWidth(0.92f).padding(vertical = 16.dp),
    ) {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (icon != null) {
            Box(
              modifier = Modifier.size(44.dp).clip(RoundedCornerShape(TaskyarRadius.sm)).background(iconBg),
              contentAlignment = Alignment.Center,
            ) {
              Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
          }
          Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        }
        HorizontalDivider(color = colors.hairline)
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .weight(1f, fill = false)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          content = content,
        )
        HorizontalDivider(color = colors.hairline)
        Box(modifier = Modifier.fillMaxWidth().background(colors.surfaceElevated).padding(horizontal = 16.dp, vertical = 12.dp)) {
          actions()
        }
      }
    }
  }
}

/** Smooth Canvas donut ring chart for portfolio splits & payout breakdowns. */
@Composable
fun DonutRatioChart(
  segments: List<Pair<Float, Color>>,
  centerPrimary: String,
  centerLabel: String,
  size: Dp = 112.dp,
  strokeWidth: Dp = 13.dp,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val total = segments.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(1f)
  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val sw = strokeWidth.toPx()
      val pad = sw / 2f
      val arcSize = Size(this.size.width - sw, this.size.height - sw)
      // Background track
      drawArc(
        color = colors.surfaceAlt,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(pad, pad),
        size = arcSize,
        style = Stroke(width = sw, cap = StrokeCap.Round),
      )
      var start = -90f
      val gap = if (segments.count { it.first > 0f } > 1) 6f else 0f
      segments.forEach { (value, color) ->
        if (value > 0f) {
          val sweep = ((value / total) * 360f - gap).coerceAtLeast(4f)
          drawArc(
            color = color,
            startAngle = start + gap / 2f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = arcSize,
            style = Stroke(width = sw, cap = StrokeCap.Round),
          )
          start += (value / total) * 360f
        }
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(centerPrimary, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
      Text(centerLabel, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
    }
  }
}

/** Circular radial KPI arc gauge for strategy thresholds. */
@Composable
fun CircularArcGauge(
  progress: Float,
  valueText: String,
  accentColor: Color,
  size: Dp = 68.dp,
  strokeWidth: Dp = 7.dp,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val animated by animateFloatAsState(progress.coerceIn(0.04f, 1f), spring(stiffness = 220f), label = "arc_gauge")
  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val sw = strokeWidth.toPx()
      val pad = sw / 2f
      val arcSize = Size(this.size.width - sw, this.size.height - sw)
      drawArc(
        color = colors.surfaceAlt,
        startAngle = 135f,
        sweepAngle = 270f,
        useCenter = false,
        topLeft = Offset(pad, pad),
        size = arcSize,
        style = Stroke(width = sw, cap = StrokeCap.Round),
      )
      drawArc(
        color = accentColor,
        startAngle = 135f,
        sweepAngle = 270f * animated,
        useCenter = false,
        topLeft = Offset(pad, pad),
        size = arcSize,
        style = Stroke(width = sw, cap = StrokeCap.Round),
      )
    }
    Text(valueText, style = MaterialTheme.typography.labelLarge, color = accentColor, fontWeight = FontWeight.Bold)
  }
}

/** Subtle glowing sparkline wave rendered in drawWithCache to avoid per-frame Path allocation. */
@Composable
fun MiniSparkline(
  values: List<Float>,
  lineColor: Color,
  modifier: Modifier = Modifier,
) {
  Spacer(
    modifier =
      modifier.drawWithCache {
        if (values.size < 2) {
          onDrawBehind {}
        } else {
          val minV = values.minOrNull() ?: 0f
          val maxV = values.maxOrNull() ?: 1f
          val range = (maxV - minV).coerceAtLeast(0.01f)
          val stepX = size.width / (values.size - 1)
          val linePath = Path()
          val areaPath = Path()
          var lastY = size.height / 2f
          values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - ((v - minV) / range) * (size.height * 0.78f) - size.height * 0.1f
            if (idx == 0) {
              linePath.moveTo(x, y)
              areaPath.moveTo(x, size.height)
              areaPath.lineTo(x, y)
            } else {
              linePath.lineTo(x, y)
              areaPath.lineTo(x, y)
            }
            if (idx == values.lastIndex) {
              lastY = y
              areaPath.lineTo(x, size.height)
              areaPath.close()
            }
          }
          val areaBrush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.28f), Color.Transparent))
          val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
          val haloR = 6.dp.toPx()
          val dotR = 3.dp.toPx()
          onDrawBehind {
            drawPath(path = areaPath, brush = areaBrush)
            drawPath(path = linePath, color = lineColor, style = stroke)
            drawCircle(color = lineColor.copy(alpha = 0.3f), radius = haloR, center = Offset(size.width, lastY))
            drawCircle(color = lineColor, radius = dotR, center = Offset(size.width, lastY))
          }
        }
      }
  )
}

/** Tactile pill toggle switch for Settings booleans with 48.dp touch target and spring thumb glide. */
@Composable
fun TaskyarToggleSwitch(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  accentColor: Color = TaskyarColors.current.tealAccent,
) {
  val colors = TaskyarColors.current
  val trackBg by animateColorAsState(
    targetValue = if (checked) accentColor else colors.surfaceAlt,
    animationSpec = spring(stiffness = 450f),
    label = "toggle_track",
  )
  val border by animateColorAsState(
    targetValue = if (checked) accentColor else colors.cardBorder,
    animationSpec = spring(stiffness = 450f),
    label = "toggle_border",
  )
  val thumbOffset by animateDpAsState(
    targetValue = if (checked) 22.dp else 0.dp,
    animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
    label = "toggle_thumb",
  )
  val interaction = remember { MutableInteractionSource() }

  Box(
    modifier =
      modifier
        .height(48.dp)
        .width(58.dp)
        .clickable(
          enabled = enabled,
          interactionSource = interaction,
          indication = null,
          onClick = { onCheckedChange(!checked) },
        ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.width(52.dp)
          .height(30.dp)
          .clip(RoundedCornerShape(TaskyarRadius.pill))
          .background(if (enabled) trackBg else colors.surfaceAlt.copy(alpha = 0.5f))
          .border(1.2.dp, border, RoundedCornerShape(TaskyarRadius.pill))
          .padding(3.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      Box(
        modifier =
          Modifier.offset(x = thumbOffset)
            .size(24.dp)
            .clip(CircleShape)
            .background(if (checked && colors.isDark) colors.navyHeroDeep else Color.White)
            .border(0.6.dp, Color.Black.copy(alpha = 0.08f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        if (checked) {
          Icon(
            Icons.Rounded.Check,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(13.dp),
          )
        }
      }
    }
  }
}

/** Smooth dual-role capsule switcher between Employer (کارفرما) and Employee (انجام‌دهنده). */
@Composable
fun AccountModeSwitcher(
  activeMode: AccountMode,
  onSelectMode: (AccountMode) -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
  onDarkSurface: Boolean = false,
) {
  val colors = TaskyarColors.current
  val containerBg = if (onDarkSurface) Color.White.copy(alpha = 0.12f) else colors.surfaceAlt
  val containerBorder = if (onDarkSurface) Color.White.copy(alpha = 0.2f) else colors.hairline

  Surface(
    shape = RoundedCornerShape(TaskyarRadius.md),
    color = containerBg,
    border = BorderStroke(1.dp, containerBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(3.dp),
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      AccountMode.entries.forEach { mode ->
        val selected = activeMode == mode
        val interaction = remember { MutableInteractionSource() }
        val activeBg =
          if (onDarkSurface) Color.White else MaterialTheme.colorScheme.surface
        val activeFg =
          if (onDarkSurface) colors.navyHeroDeep else MaterialTheme.colorScheme.onSurface
        val inactiveFg = if (onDarkSurface) Color.White.copy(alpha = 0.78f) else colors.mutedInk
        val bg by animateColorAsState(if (selected) activeBg else Color.Transparent, spring(stiffness = 420f), label = "mode_bg")
        val fg by animateColorAsState(if (selected) activeFg else inactiveFg, spring(stiffness = 420f), label = "mode_fg")
        val icon = if (mode == AccountMode.EMPLOYER) Icons.Rounded.BusinessCenter else Icons.Rounded.WorkOutline

        Surface(
          shape = RoundedCornerShape(TaskyarRadius.sm),
          color = bg,
          border = if (selected && !onDarkSurface) BorderStroke(1.dp, colors.hairline) else null,
          modifier =
            Modifier.weight(1f)
              .height(if (compact) 48.dp else 48.dp)
              .testTag("account_mode_${mode.name.lowercase()}")
              .clickable(interactionSource = interaction, indication = null) { onSelectMode(mode) },
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp),
          ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
              text = if (compact) mode.shortLabel else mode.label,
              style = MaterialTheme.typography.labelMedium,
              color = fg,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

