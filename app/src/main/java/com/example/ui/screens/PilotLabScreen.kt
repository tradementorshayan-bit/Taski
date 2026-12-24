package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TaskyarSeedData
import com.example.model.PilotWeekItem
import com.example.ui.components.ReadableCenteredContainer
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusInlineDot
import com.example.ui.components.StrategyCallout
import com.example.ui.components.TaskyarCheckCircle
import com.example.ui.components.TaskyarPrecisionSlider
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarUnderlineTabBar
import com.example.ui.components.VerticalMetricBarChart
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.formatDecimalPersian
import com.example.ui.util.toPersianNumber
import kotlin.math.abs

/**
 * Pilot & Economy Strategy Lab:
 * Tab 0: Live Simulator Studio + visual-bar Unit Economics ledger |
 * Tab 1: 2-Column Decision Metrics Bento Grid + Connected Vertical 6-Week Timeline |
 * Tab 2: Editorial Numbered Contract Clause Library.
 */
@Composable
fun PilotLabScreen(
  pilotWeeks: List<PilotWeekItem>,
  commissionPercent: Int,
  extraSupportMinutes: Int,
  onUpdateSimulator: (commission: Int?, extraMin: Int?) -> Unit,
  onToggleWeek: (Int) -> Unit,
  onCopied: (String) -> Unit,
  onBack: () -> Unit,
  showBackButton: Boolean = true,
  reducedMotion: Boolean = false,
  modifier: Modifier = Modifier,
) {
  if (showBackButton) {
    BackHandler(onBack = onBack)
  }

  val colors = TaskyarColors.current
  val clipboard = LocalClipboardManager.current
  var tab by remember { mutableIntStateOf(0) }
  var copiedSnippetKey by remember { mutableStateOf<String?>(null) }
  val tabs = listOf("اقتصاد سفارش", "پایلوت ۶ هفته‌ای", "متن توافق")

  val simulatedRows =
    remember(commissionPercent, extraSupportMinutes) {
      TaskyarSeedData.unitEconomicsRows.map { row ->
        val comm = (row.wageK * commissionPercent) / 100.0
        val support = row.supportCostK + extraSupportMinutes.toDouble()
        row.copy(commissionK = comm, supportCostK = support)
      }
    }
  val profitableCount = simulatedRows.count { it.marginK >= 0 }
  val completedWeeksCount = pilotWeeks.count { it.isCompleted }
  val maxAbsMargin = remember(simulatedRows) { simulatedRows.maxOfOrNull { abs(it.marginK) }?.coerceAtLeast(1.0) ?: 1.0 }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    // Tonal Executive Header
    Column(modifier = Modifier.fillMaxWidth().background(colors.surfaceAlt)) {
      ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
        Column {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = if (showBackButton) 8.dp else 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (showBackButton) {
              Surface(onClick = onBack, shape = CircleShape, color = Color.Transparent, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "بازگشت", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                }
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                if (showBackButton) "آزمایشگاه اقتصاد و پایلوت" else "اقتصاد و پایلوت",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
              )
              Text("تحلیل زنده حاشیه سود و معیارهای تصمیم", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
            }
            StatusInlineDot(
              "${profitableCount.toPersianNumber()} از ${simulatedRows.size.toPersianNumber()} سودآور",
              if (profitableCount == simulatedRows.size) colors.successAccent else colors.amberAccent,
              if (profitableCount == simulatedRows.size) colors.successText else colors.amberInk,
              modifier = Modifier.padding(end = if (showBackButton) 8.dp else 0.dp),
            )
          }
          TaskyarUnderlineTabBar(tabs = tabs, selectedIndex = tab, onSelect = { tab = it })
        }
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = TaskyarSpacing.md, vertical = TaskyarSpacing.md),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      when (tab) {
        0 -> {
          // Live Simulator Studio
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                  shape = RoundedCornerShape(TaskyarRadius.xl),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, colors.hairline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                      Text("ماندهٔ هر سفارش (هزار تومان)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      Text("کارمزد ${commissionPercent.toPersianNumber()}٪", style = MaterialTheme.typography.labelLarge, color = colors.tealText, fontWeight = FontWeight.Bold)
                    }
                    VerticalMetricBarChart(
                      labels = simulatedRows.map { it.typeName.replace("بستهٔ ۵ ", "بسته ") },
                      values = simulatedRows.map { it.marginK.toFloat() },
                      positiveColor = colors.tealAccent,
                      negativeColor = colors.coralAccent,
                      axisColor = colors.cardBorder,
                      reducedMotion = reducedMotion,
                    )
                  }
                }

                // Sunken Controls Panel
                Surface(
                  shape = RoundedCornerShape(TaskyarRadius.lg),
                  color = colors.surfaceAlt,
                  border = BorderStroke(1.dp, colors.hairline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text("نرخ کارمزد آزمایشی", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                      Text("${commissionPercent.toPersianNumber()}٪", style = MaterialTheme.typography.labelLarge, color = colors.tealText, fontWeight = FontWeight.Bold)
                    }
                    TaskyarPrecisionSlider(
                      value = commissionPercent.toFloat(),
                      onValueChange = { onUpdateSimulator(it.toInt(), null) },
                      valueRange = 6f..20f,
                      steps = 13,
                    )
                    HorizontalDivider(color = colors.hairline)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text("دقیقهٔ تماس و پشتیبانی اضافه", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                      Text("+${extraSupportMinutes.toPersianNumber()} دقیقه", style = MaterialTheme.typography.labelLarge, color = colors.amberInk, fontWeight = FontWeight.Bold)
                    }
                    TaskyarPrecisionSlider(
                      value = extraSupportMinutes.toFloat(),
                      onValueChange = { onUpdateSimulator(null, it.toInt()) },
                      valueRange = 0f..25f,
                      accentColor = colors.amberAccent,
                    )
                  }
                }

                Surface(
                  shape = RoundedCornerShape(TaskyarRadius.md),
                  color = if (profitableCount == simulatedRows.size) colors.successContainer else colors.amberContainer,
                  border = BorderStroke(1.dp, if (profitableCount == simulatedRows.size) colors.successBorder else colors.amberBorder),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(if (profitableCount == simulatedRows.size) Icons.Rounded.Check else Icons.Rounded.Warning, contentDescription = null, tint = if (profitableCount == simulatedRows.size) colors.successText else colors.amberInk, modifier = Modifier.size(18.dp))
                    Text(
                      if (profitableCount == simulatedRows.size) "همهٔ مدل‌های سفارش در نرخ ${commissionPercent.toPersianNumber()}٪ سودآورند."
                      else "${(simulatedRows.size - profitableCount).toPersianNumber()} مدل سفارش زیان‌ده است — تجمیع بسته‌ای یا کاهش زمان تماس را بسنج.",
                      style = MaterialTheme.typography.bodySmall,
                      color = if (profitableCount == simulatedRows.size) colors.successText else colors.amberInk,
                    )
                  }
                }
              }
            }
          }

          // Visual-Bar Unit-Economics Breakdown Rows
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("تفکیک اقتصاد هر نوع سفارش", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                HorizontalDivider(color = colors.hairline)
                simulatedRows.forEach { row ->
                  val negative = row.marginK < 0
                  val barFrac = (abs(row.marginK) / maxAbsMargin).toFloat().coerceIn(0.06f, 1f)
                  val totalCost = row.paymentCostK + row.supportCostK + row.lossAllowanceK + row.acquisitionK
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                      Text(row.typeName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                      Text(
                        "${row.marginK.formatDecimalPersian(1)} ه‍",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (negative) colors.coralAccent else colors.successText,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(colors.surfaceAlt)) {
                      Box(
                        modifier =
                          Modifier.fillMaxWidth(barFrac)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (negative) colors.coralAccent else colors.tealAccent)
                      )
                    }
                    Text(
                      "اجرت ${row.wageK.formatDecimalPersian(0)} • کارمزد ${row.commissionK.formatDecimalPersian(1)} • هزینه کل ${totalCost.formatDecimalPersian(0)}",
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.mutedInk,
                    )
                  }
                  HorizontalDivider(color = colors.hairline)
                }
              }
            }
          }
        }

        1 -> {
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              SectionHeader(title = "معیارهای تصمیم و شرط توقف", subtitle = "برگرفته از سند راهبرد")
            }
          }
          // 2-Column Bento Decision Metrics Grid
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              val pairs = remember { TaskyarSeedData.pilotMetrics.chunked(2) }
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pairs.forEach { rowMetrics ->
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowMetrics.forEach { metric ->
                      val frac =
                        when {
                          metric.currentValueLabel.contains("۷۰") -> 0.70f
                          metric.currentValueLabel.contains("۸۵") -> 0.85f
                          metric.currentValueLabel.contains("۳۰") -> 0.30f
                          metric.status == "pass" -> 0.84f
                          else -> 0.45f
                        }
                      val accent = if (metric.status == "pass") colors.successAccent else colors.amberAccent
                      val textAccent = if (metric.status == "pass") colors.successText else colors.amberInk
                      Surface(
                        shape = RoundedCornerShape(TaskyarRadius.md),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (metric.status == "pass") colors.successBorder else colors.amberBorder),
                        modifier = Modifier.weight(1f),
                      ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accent))
                            Text(metric.currentValueLabel, style = MaterialTheme.typography.titleMedium, color = textAccent, fontWeight = FontWeight.Bold)
                          }
                          Text(metric.question, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                          Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(colors.hairline)) {
                            Box(modifier = Modifier.fillMaxWidth(frac).fillMaxHeight().background(accent))
                          }
                          Text("آستانه: ${metric.thresholdLabel}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                      }
                    }
                    if (rowMetrics.size == 1) Spacer(Modifier.weight(1f))
                  }
                }
              }
            }
          }

          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionHeader(title = "تقویم اجرایی ۶ هفته‌ای", modifier = Modifier.weight(1f))
                Text("${completedWeeksCount.toPersianNumber()} از ${pilotWeeks.size.toPersianNumber()} انجام‌شده", style = MaterialTheme.typography.labelMedium, color = colors.tealText, fontWeight = FontWeight.Bold)
              }
            }
          }

          // Connected Vertical 6-Week Timeline
          itemsIndexed(pilotWeeks, key = { _, w -> "week_${w.weekNumber}" }) { idx, week ->
            val isLast = idx == pilotWeeks.lastIndex
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(34.dp).fillMaxHeight()) {
                  Box(modifier = Modifier.width(2.dp).height(6.dp).background(if (idx == 0) Color.Transparent else if (week.isCompleted) colors.tealAccent else colors.hairline))
                  Box(
                    modifier =
                      Modifier.size(28.dp)
                        .clip(CircleShape)
                        .background(if (week.isCompleted) colors.tealAccent else colors.surfaceAlt),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (week.isCompleted) Icon(Icons.Rounded.Check, contentDescription = null, tint = if (colors.isDark) colors.navyHeroDeep else Color.White, modifier = Modifier.size(15.dp))
                    else Text(week.weekNumber.toPersianNumber(), style = MaterialTheme.typography.labelSmall, color = colors.mutedInk, fontWeight = FontWeight.Bold)
                  }
                  Box(modifier = Modifier.width(2.dp).weight(1f).background(if (isLast) Color.Transparent else if (week.isCompleted) colors.tealAccent else colors.hairline))
                }
                Surface(
                  shape = RoundedCornerShape(TaskyarRadius.md),
                  color = if (week.isCompleted) colors.surfaceAlt else MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, if (week.isCompleted) colors.tealBorder else colors.hairline),
                  modifier = Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 10.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f).padding(start = 6.dp)) {
                      Text("هفتهٔ ${week.weekNumber.toPersianNumber()} • ${week.focus}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      Text(week.ownerAndOutput, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                    }
                    TaskyarCheckCircle(checked = week.isCompleted, onToggle = { onToggleWeek(week.weekNumber) })
                  }
                }
              }
            }
          }
        }

        2 -> {
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              StrategyCallout("متن ساده و قابل کپی برای توافق", "هر بند را با یک لمس کپی کن و پیش از شروع کار استفاده کن.")
            }
          }
          itemsIndexed(TaskyarSeedData.copyableSnippets) { idx, snippet ->
            val isCopied = copiedSnippetKey == snippet.title
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      (idx + 1).toPersianNumber().padStart(2, '۰'),
                      style = MaterialTheme.typography.headlineSmall,
                      color = colors.tealText,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(snippet.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  }
                  if (isCopied) StatusInlineDot("کپی شد", colors.successAccent, colors.successText)
                }
                Surface(
                  shape = RoundedCornerShape(TaskyarRadius.md),
                  color = colors.surfaceAlt,
                  border = BorderStroke(1.dp, if (isCopied) colors.successAccent else colors.hairline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    snippet.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                  )
                }
                TaskyarSecondaryButton(
                  text = if (isCopied) "کپی شد" else "کپی متن توافق",
                  icon = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                  tint = if (isCopied) colors.successText else MaterialTheme.colorScheme.onSurface,
                  borderColor = if (isCopied) colors.successAccent else colors.hairline,
                  height = 48.dp,
                  modifier = Modifier.fillMaxWidth(),
                  onClick = {
                    clipboard.setText(AnnotatedString(snippet.body))
                    copiedSnippetKey = snippet.title
                    onCopied("متن «${snippet.title}» کپی شد!")
                  },
                )
                if (idx < TaskyarSeedData.copyableSnippets.lastIndex) HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(top = 4.dp))
              }
            }
          }
        }
      }
      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}
