package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DisputeStatus
import com.example.model.ExecutionStatus
import com.example.model.PaymentStatus
import com.example.model.RiskLevel
import com.example.model.TaskMode
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.formatShortToman
import com.example.ui.util.toPersianNumber
import kotlin.math.abs
import kotlin.math.max

/** Bottom breathing room below list content above the docked bottom navigation bar. */
val FloatingDockBottomInset = 16.dp

@DrawableRes
fun modeArtworkRes(mode: TaskMode): Int =
  when (mode) {
    TaskMode.ONLINE -> R.drawable.img_mode_online
    TaskMode.IN_PERSON -> R.drawable.img_mode_inperson
    TaskMode.HYBRID -> R.drawable.img_mode_hybrid
  }

/** Centered editorial column constraint for wide screens/tablets. */
@Composable
fun ReadableCenteredContainer(
  maxWidth: Dp = TaskyarSize.maxReadableWidth,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = maxWidth).fillMaxWidth(), content = content)
  }
}

/** Tactile layered porcelain surface with whisper-soft depth and fine hairline border. */
@Composable
fun TaskyarCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  borderColor: Color = TaskyarColors.current.hairline,
  borderWidth: Dp = 1.dp,
  cornerRadius: Dp = TaskyarRadius.md,
  elevation: Dp = 0.dp,
  content: @Composable ColumnScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  val shadowMod = modifier

  if (onClick != null) {
    Card(
      onClick = onClick,
      modifier = shadowMod,
      shape = shape,
      colors = CardDefaults.cardColors(containerColor = containerColor),
      border = BorderStroke(borderWidth, borderColor),
      elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
      content = content,
    )
  } else {
    Card(
      modifier = shadowMod,
      shape = shape,
      colors = CardDefaults.cardColors(containerColor = containerColor),
      border = BorderStroke(borderWidth, borderColor),
      elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
      content = content,
    )
  }
}

/** Architectural dashed perforation line for receipts and splits. */
@Composable
fun TaskyarDashedDivider(
  color: Color = TaskyarColors.current.cardBorder,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.fillMaxWidth().height(1.dp)) {
    drawLine(
      color = color,
      start = Offset(0f, 0f),
      end = Offset(size.width, 0f),
      strokeWidth = 1.2.dp.toPx(),
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
      cap = StrokeCap.Round,
    )
  }
}

/** Geometric Taski brand mark. */
@Composable
fun TaskyarLogoMark(
  size: Dp = 40.dp,
  darkVariant: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val bg = if (darkVariant) colors.tealAccent else colors.navyHero
  val fg = if (darkVariant) colors.navyHeroDeep else Color.White
  val shape = RoundedCornerShape(size * 0.24f)
  Box(
    modifier = modifier.size(size).clip(shape).background(bg),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.Check,
      contentDescription = "نشان تسکی",
      tint = fg,
      modifier = Modifier.size(size * 0.56f),
    )
  }
}

/** Crisp pill metadata badge with optional leading icon or dot. */
@Composable
fun PillTag(
  text: String,
  containerColor: Color,
  contentColor: Color,
  borderColor: Color? = null,
  icon: ImageVector? = null,
  dotColor: Color? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(TaskyarRadius.xs),
    color = containerColor,
    border = borderColor?.let { BorderStroke(0.8.dp, it) },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (dotColor != null) {
        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(dotColor))
      }
      if (icon != null) {
        Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(12.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun TaskModeBadge(mode: TaskMode, modifier: Modifier = Modifier) {
  val colors = TaskyarColors.current
  val icon =
    when (mode) {
      TaskMode.ONLINE -> Icons.Rounded.Wifi
      TaskMode.IN_PERSON -> Icons.Rounded.LocationOn
      TaskMode.HYBRID -> Icons.Rounded.Layers
    }
  PillTag(
    text = mode.label,
    containerColor = colors.surfaceAlt,
    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    icon = icon,
    modifier = modifier,
  )
}

@Composable
fun RiskBadge(risk: RiskLevel, modifier: Modifier = Modifier) {
  val colors = TaskyarColors.current
  val (bg, fg, dot, border) =
    when (risk) {
      RiskLevel.GREEN -> listOf(colors.surfaceAlt, colors.successText, colors.successAccent, null)
      RiskLevel.YELLOW -> listOf(colors.amberContainer, colors.amberInk, colors.amberAccent, null)
      RiskLevel.ORANGE -> listOf(colors.coralContainer, colors.coralAccent, colors.coralAccent, null)
      RiskLevel.RED -> listOf(colors.coralContainer, colors.coralAccent, colors.coralAccent, colors.coralBorder)
    }
  PillTag(
    text = "ریسک ${risk.label}",
    containerColor = bg as Color,
    contentColor = fg as Color,
    borderColor = border as Color?,
    dotColor = dot as Color,
    modifier = modifier,
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThreeStatusStrip(
  execution: ExecutionStatus,
  payment: PaymentStatus,
  dispute: DisputeStatus,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val execDot =
    when (execution) {
      ExecutionStatus.ACCEPTED, ExecutionStatus.CLOSED -> colors.successAccent
      ExecutionStatus.DELIVERED -> colors.tealAccent
      ExecutionStatus.IN_PROGRESS, ExecutionStatus.READY -> colors.amberAccent
      else -> colors.mutedInk
    }
  val execText =
    when (execution) {
      ExecutionStatus.ACCEPTED, ExecutionStatus.CLOSED -> colors.successText
      ExecutionStatus.DELIVERED -> colors.tealText
      ExecutionStatus.IN_PROGRESS, ExecutionStatus.READY -> colors.amberInk
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
  val payDot =
    when (payment) {
      PaymentStatus.CONFIRMED -> colors.successAccent
      PaymentStatus.PAYABLE, PaymentStatus.FUNDED -> colors.tealAccent
      PaymentStatus.DISPUTED, PaymentStatus.FAILED -> colors.coralAccent
      else -> colors.mutedInk
    }
  val payText =
    when (payment) {
      PaymentStatus.CONFIRMED -> colors.successText
      PaymentStatus.PAYABLE, PaymentStatus.FUNDED -> colors.tealText
      PaymentStatus.DISPUTED, PaymentStatus.FAILED -> colors.coralAccent
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  FlowRow(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    StatusInlineDot("اجرا: ${execution.label}", execDot, execText)
    StatusInlineDot("پول: ${payment.label}", payDot, payText)
    if (dispute != DisputeStatus.NONE) {
      StatusInlineDot("رسیدگی: ${dispute.label}", colors.coralAccent, colors.coralAccent)
    }
  }
}

@Composable
fun StatusInlineDot(
  text: String,
  dotColor: Color,
  textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = textColor,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

/** 7-segment architectural execution progress bar for compact rows. */
@Composable
fun ExecutionMiniTrack(
  status: ExecutionStatus,
  accentColor: Color = TaskyarColors.current.tealAccent,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val stageIndex =
    when (status) {
      ExecutionStatus.DRAFT -> 0
      ExecutionStatus.OPEN -> 1
      ExecutionStatus.READY -> 2
      ExecutionStatus.IN_PROGRESS -> 3
      ExecutionStatus.DELIVERED -> 4
      ExecutionStatus.ACCEPTED -> 5
      ExecutionStatus.CLOSED -> 6
    }
  Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
    (0..6).forEach { idx ->
      val active = idx <= stageIndex
      val segHeight = if (idx == stageIndex) 4.5.dp else 3.5.dp
      Box(
        modifier =
          Modifier.weight(1f)
            .height(segHeight)
            .align(Alignment.CenterVertically)
            .clip(RoundedCornerShape(TaskyarRadius.pill))
            .background(if (active) accentColor else colors.hairline)
      )
    }
  }
}

/** Labeled 7-stage connected milestone rail for case headers. */
@Composable
fun ExecutionProgressRail(
  status: ExecutionStatus,
  onDarkBackground: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val stageIndex =
    when (status) {
      ExecutionStatus.DRAFT -> 0
      ExecutionStatus.OPEN -> 1
      ExecutionStatus.READY -> 2
      ExecutionStatus.IN_PROGRESS -> 3
      ExecutionStatus.DELIVERED -> 4
      ExecutionStatus.ACCEPTED -> 5
      ExecutionStatus.CLOSED -> 6
    }
  val labels = listOf("ثبت", "انتشار", "توافق", "اجرا", "تحویل", "پذیرش", "بسته")
  val activeColor = if (onDarkBackground) colors.tealGlow else colors.tealAccent
  val inactiveColor = if (onDarkBackground) Color.White.copy(alpha = 0.2f) else colors.hairline
  val labelActive = if (onDarkBackground) Color.White else MaterialTheme.colorScheme.onSurface
  val labelInactive = if (onDarkBackground) Color.White.copy(alpha = 0.54f) else colors.mutedInk

  Row(modifier = modifier.fillMaxWidth()) {
    labels.forEachIndexed { idx, lbl ->
      val done = idx <= stageIndex
      val isCurrent = idx == stageIndex
      val isFirst = idx == 0
      val isLast = idx == labels.lastIndex
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().height(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.weight(1f)
                .height(2.5.dp)
                .background(
                  when {
                    isFirst -> Color.Transparent
                    idx <= stageIndex -> activeColor
                    else -> inactiveColor
                  }
                )
          )
          Box(
            modifier =
              Modifier.size(if (isCurrent) 12.dp else 8.dp)
                .clip(CircleShape)
                .background(if (done) activeColor else inactiveColor),
            contentAlignment = Alignment.Center,
          ) {
            if (isCurrent) {
              Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(if (onDarkBackground) colors.navyHeroDeep else Color.White))
            }
          }
          Box(
            modifier =
              Modifier.weight(1f)
                .height(2.5.dp)
                .background(
                  when {
                    isLast -> Color.Transparent
                    idx < stageIndex -> activeColor
                    else -> inactiveColor
                  }
                )
          )
        }
        Text(
          text = lbl,
          style = MaterialTheme.typography.labelSmall,
          color = if (isCurrent) labelActive else labelInactive,
          fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

/** Refined sliding capsule-underline tab bar with soft highlight and crisp spring transition. */
@Composable
fun TaskyarUnderlineTabBar(
  tabs: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      tabs.forEachIndexed { idx, label ->
        val selected = selectedIndex == idx
        val fg by animateColorAsState(
          targetValue = if (selected) MaterialTheme.colorScheme.onSurface else colors.mutedInk,
          animationSpec = spring(),
          label = "tab_fg",
        )
        val barColor by animateColorAsState(
          targetValue = if (selected) colors.tealAccent else Color.Transparent,
          animationSpec = spring(),
          label = "tab_bar",
        )
        Column(
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .clickable { onSelect(idx) },
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(modifier = Modifier.weight(1f).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelLarge,
              color = fg,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Box(
            modifier =
              Modifier.fillMaxWidth(0.75f)
                .height(2.dp)
                .background(barColor)
          )
        }
      }
    }
    HorizontalDivider(color = colors.hairline, thickness = 1.dp)
  }
}

@Composable
fun TaskyarPillTabBar(
  tabs: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) = TaskyarUnderlineTabBar(tabs = tabs, selectedIndex = selectedIndex, onSelect = onSelect, modifier = modifier)

/** Sleek animated segmented money split bar with optional micro legend dots. */
@Composable
fun MoneySplitBar(
  netToman: Long,
  commissionToman: Long,
  passThroughToman: Long = 0L,
  showLegend: Boolean = false,
  reducedMotion: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val total = (netToman + commissionToman + passThroughToman).coerceAtLeast(1L).toFloat()
  val targetNetW = (netToman / total).coerceAtLeast(0.08f)
  val targetCommW = (commissionToman / total).coerceAtLeast(0.05f)
  val targetPassW = if (passThroughToman > 0L) (passThroughToman / total).coerceAtLeast(0.05f) else 0f

  val animSpec = if (reducedMotion) androidx.compose.animation.core.tween<Float>(0) else spring(dampingRatio = 0.82f, stiffness = 260f)
  val netW by androidx.compose.animation.core.animateFloatAsState(targetNetW, animSpec, label = "split_net")
  val commW by androidx.compose.animation.core.animateFloatAsState(targetCommW, animSpec, label = "split_comm")
  val passW by androidx.compose.animation.core.animateFloatAsState(targetPassW, animSpec, label = "split_pass")

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(TaskyarRadius.pill)),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Box(modifier = Modifier.weight(netW.coerceAtLeast(0.01f)).fillMaxHeight().background(colors.tealAccent))
      Box(modifier = Modifier.weight(commW.coerceAtLeast(0.01f)).fillMaxHeight().background(colors.mutedInk.copy(alpha = 0.45f)))
      if (passW > 0.01f) {
        Box(modifier = Modifier.weight(passW).fillMaxHeight().background(colors.amberAccent))
      }
    }
    if (showLegend) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LegendDot(colors.tealAccent, "خالص مجری")
        LegendDot(colors.mutedInk.copy(alpha = 0.45f), "کارمزد")
        if (passThroughToman > 0L) LegendDot(colors.amberAccent, "عبوری")
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
    Text(label, style = MaterialTheme.typography.labelSmall, color = TaskyarColors.current.mutedInk)
  }
}

/** Restrained editorial callout with thin accent edge. */
@Composable
fun StrategyCallout(
  title: String,
  body: String,
  isAmber: Boolean = false,
  isDanger: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val bg = when { isDanger -> colors.coralContainer; isAmber -> colors.amberContainer; else -> colors.surfaceAlt }
  val border = when { isDanger -> colors.coralBorder; isAmber -> colors.amberBorder; else -> colors.hairline }
  val accent = when { isDanger -> colors.coralAccent; isAmber -> colors.amberAccent; else -> colors.tealAccent }
  val titleColor = when { isDanger -> colors.coralAccent; isAmber -> colors.amberInk; else -> MaterialTheme.colorScheme.onSurface }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(TaskyarRadius.sm),
    color = bg,
    border = BorderStroke(1.dp, border),
  ) {
    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
      Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(accent))
      Column(
        modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = titleColor, fontWeight = FontWeight.SemiBold)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@Composable
fun TransparentMoneyRow(
  grossToman: Long,
  commissionPercent: Int,
  netToman: Long,
  unsuccessfulVisitFeeToman: Long = 0L,
  passThroughToman: Long = 0L,
  showSplitBar: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val commissionToman = grossToman - netToman
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(TaskyarRadius.sm))
        .background(colors.surfaceAlt)
        .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MoneyMiniStat("دستمزد ناخالص", grossToman.formatShortToman(false))
      MoneyMiniStat("کارمزد ${commissionPercent.toPersianNumber()}٪", commissionToman.formatShortToman(false), MaterialTheme.colorScheme.onSurfaceVariant)
      MoneyMiniStat("دریافتی خالص", netToman.formatShortToman(true), colors.tealText, isBold = true)
    }
    if (showSplitBar) {
      MoneySplitBar(netToman = netToman, commissionToman = commissionToman, passThroughToman = passThroughToman)
    }
    if (unsuccessfulVisitFeeToman > 0L || passThroughToman > 0L) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (unsuccessfulVisitFeeToman > 0L) {
          Text("مراجعهٔ ناموفق: ${unsuccessfulVisitFeeToman.formatShortToman()}", style = MaterialTheme.typography.labelSmall, color = colors.amberInk, fontWeight = FontWeight.Medium)
        }
        if (passThroughToman > 0L) {
          Text("مخارج عبوری: ${passThroughToman.formatShortToman()}", style = MaterialTheme.typography.labelSmall, color = colors.blueInfo, fontWeight = FontWeight.Medium)
        }
      }
    }
  }
}

@Composable
private fun MoneyMiniStat(
  label: String,
  value: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
  isBold: Boolean = false,
) {
  Column {
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(1.dp))
    Text(
      text = value,
      style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.labelLarge,
      color = valueColor,
      fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
    )
  }
}

/** Clean editorial section header without decorative chrome. */
@Composable
fun SectionHeader(
  title: String,
  subtitle: String? = null,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
      Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
      if (!subtitle.isNullOrBlank()) {
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.mutedInk)
      }
    }
    if (actionLabel != null && onAction != null) {
      TextButton(onClick = onAction) {
        Text(actionLabel, style = MaterialTheme.typography.labelMedium, color = colors.tealText, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

/** Interactive animated vertical bar chart with tap-to-inspect highlight and dashed guides. */
@Composable
fun VerticalMetricBarChart(
  labels: List<String>,
  values: List<Float>,
  positiveColor: Color,
  negativeColor: Color,
  axisColor: Color,
  reducedMotion: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val maxAbs = max(1f, values.maxOfOrNull { abs(it) } ?: 1f)
  val maxPositiveIdx = values.indices.maxByOrNull { values[it] } ?: -1
  val hasNegative = values.any { it < 0f }
  var selectedIdx by remember(labels.size) { androidx.compose.runtime.mutableIntStateOf(-1) }
  val growth = remember { androidx.compose.animation.core.Animatable(if (reducedMotion) 1f else 0f) }

  androidx.compose.runtime.LaunchedEffect(values, reducedMotion) {
    if (reducedMotion) {
      growth.snapTo(1f)
    } else {
      growth.snapTo(0.25f)
      growth.animateTo(1f, animationSpec = androidx.compose.animation.core.tween(420, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
  }

  val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(TaskyarSpacing.xs)) {
    val inspectedIdx = selectedIdx.takeIf { it in values.indices }
    if (inspectedIdx != null) {
      val iv = values[inspectedIdx]
      val iLabel = labels.getOrElse(inspectedIdx) { "" }
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(TaskyarRadius.xs))
            .background(colors.surfaceAlt)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("انتخاب‌شده: $iLabel", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
        Text(
          text = (if (iv >= 0) "+" else "−") + "${abs(iv).toInt().toPersianNumber()} هزار تومان",
          style = MaterialTheme.typography.labelMedium,
          color = if (iv >= 0) positiveColor else negativeColor,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    Canvas(modifier = Modifier.fillMaxWidth().height(148.dp)) {
      val count = values.size.coerceAtLeast(1)
      val slotWidth = size.width / count
      val barWidth = (slotWidth * 0.42f).coerceAtMost(38.dp.toPx())
      val baselineY = if (hasNegative) size.height * 0.58f else size.height * 0.88f

      // Dashed architectural grid guides
      val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
      listOf(0.33f, 0.66f, 1.0f).forEach { frac ->
        val y = baselineY - (baselineY - 18.dp.toPx()) * frac
        drawLine(
          color = axisColor.copy(alpha = 0.55f),
          start = Offset(0f, y),
          end = Offset(size.width, y),
          strokeWidth = 0.9.dp.toPx(),
          pathEffect = dash,
        )
      }

      // Main zero axis
      drawLine(
        color = axisColor,
        start = Offset(0f, baselineY),
        end = Offset(size.width, baselineY),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round,
      )

      val animFactor = growth.value
      values.forEachIndexed { idx, v ->
        val visualIdx = if (isRtl) (count - 1 - idx) else idx
        val xCenter = slotWidth * visualIdx + slotWidth / 2f
        val left = xCenter - barWidth / 2f
        val ratio = (abs(v) / maxAbs).coerceIn(0.08f, 1f) * animFactor
        val maxSpan =
          if (hasNegative) {
            if (v >= 0f) baselineY - 18.dp.toPx() else size.height - baselineY - 10.dp.toPx()
          } else {
            baselineY - 18.dp.toPx()
          }
        val barH = ratio * maxSpan
        val top = if (v >= 0f) baselineY - barH else baselineY
        val baseColor = if (v >= 0f) positiveColor else negativeColor
        val isDimmed = inspectedIdx != null && inspectedIdx != idx
        val alphaTop = if (isDimmed) 0.35f else 1f
        val alphaBottom = if (isDimmed) 0.22f else 0.62f
        val brush =
          if (v >= 0f) Brush.verticalGradient(listOf(baseColor.copy(alpha = alphaTop), baseColor.copy(alpha = alphaBottom)), startY = top, endY = top + barH)
          else Brush.verticalGradient(listOf(baseColor.copy(alpha = alphaBottom), baseColor.copy(alpha = alphaTop)), startY = top, endY = top + barH)

        drawRoundRect(
          brush = brush,
          topLeft = Offset(left, top),
          size = Size(barWidth, barH),
          cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
        )

        if ((idx == maxPositiveIdx && v > 0f && inspectedIdx == null) || idx == inspectedIdx) {
          val markerY = if (v >= 0f) top - 8.dp.toPx() else top + barH + 8.dp.toPx()
          drawCircle(color = baseColor.copy(alpha = 0.24f), radius = 7.dp.toPx(), center = Offset(xCenter, markerY))
          drawCircle(color = baseColor, radius = 3.5.dp.toPx(), center = Offset(xCenter, markerY))
        }
      }
    }
    Row(modifier = Modifier.fillMaxWidth()) {
      labels.forEachIndexed { idx, lbl ->
        val v = values.getOrNull(idx) ?: 0f
        val isSel = selectedIdx == idx
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(TaskyarRadius.xs))
              .background(if (isSel) colors.surfaceAlt else Color.Transparent)
              .clickable { selectedIdx = if (isSel) -1 else idx },
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = if (v >= 0) "+${v.toInt().toPersianNumber()}" else "−${abs(v).toInt().toPersianNumber()}",
            style = MaterialTheme.typography.labelSmall,
            color = if (v >= 0) positiveColor else negativeColor,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = lbl,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSel) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}
