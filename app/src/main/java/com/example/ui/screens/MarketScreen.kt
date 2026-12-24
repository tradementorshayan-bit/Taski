package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccountMode
import com.example.model.AssignmentMethod
import com.example.model.RiskLevel
import com.example.model.SkipReason
import com.example.model.TaskCase
import com.example.model.TaskMode
import com.example.model.UserRoleInCase
import com.example.ui.components.ContextualInfoButton
import com.example.ui.components.MoneySplitBar
import com.example.ui.components.StatusInlineDot
import com.example.ui.components.TaskyarChip
import com.example.ui.components.TaskyarModalDialog
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.calculateNetTakeHome
import com.example.ui.util.formatShortToman
import com.example.ui.util.formatToman
import com.example.ui.util.toPersianNumber
import com.example.viewmodel.TaskyarUiState

/**
 * Market Discovery Feed:
 * Full-bleed tonal control band (search + hour rail + mode chips + live KPI bar) ->
 * individual asymmetric job cards with start-edge hourly-floor accent rail & bold net callout.
 */
@Composable
fun MarketScreen(
  state: TaskyarUiState,
  onModeChange: (TaskMode?) -> Unit,
  onFreeUntilChange: (Int) -> Unit,
  onMinNetChange: (Long) -> Unit,
  onQueryChange: (String) -> Unit,
  onToggleShowSkipped: () -> Unit,
  onRestoreSkipped: (String) -> Unit,
  onOpenCase: (String) -> Unit,
  onSubmitProposal: (String, Long, String, String) -> Unit,
  onWithdrawProposal: (String) -> Unit,
  onAskQuestion: (String, String) -> Unit,
  onSkipWithReason: (String, SkipReason) -> Unit,
  onSwitchToEmployee: () -> Unit,
  onOpenHelpGuide: () -> Unit = {},
  hasFloatingDock: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val compact = state.appSettings.compactCards
  val showHourlyHint = state.appSettings.showHourlyNetHint
  val isEmployer = state.accountMode == AccountMode.EMPLOYER
  var proposalTarget by remember { mutableStateOf<TaskCase?>(null) }
  var questionTarget by remember { mutableStateOf<TaskCase?>(null) }
  var skipTarget by remember { mutableStateOf<TaskCase?>(null) }

  val skippedCount =
    remember(state.cases) {
      state.cases.count { it.roleInCase == UserRoleInCase.MARKET_OPEN && it.skippedReason != null }
    }
  val hasActiveFilter =
    state.marketModeFilter != null ||
      state.marketFreeUntilHour < 23 ||
      state.marketMinNetToman > 0L ||
      state.marketSearchQuery.isNotBlank() ||
      state.marketShowSkipped

  val filteredTasks =
    remember(
      state.cases,
      state.marketModeFilter,
      state.marketFreeUntilHour,
      state.marketMinNetToman,
      state.marketSearchQuery,
      state.marketShowSkipped,
    ) {
      state.cases.filter { c ->
        c.roleInCase == UserRoleInCase.MARKET_OPEN &&
          (state.marketShowSkipped || c.skippedReason == null) &&
          (state.marketModeFilter == null || c.mode == state.marketModeFilter) &&
          c.deadlineHour <= state.marketFreeUntilHour &&
          calculateNetTakeHome(c.grossToman, c.commissionPercent) >= state.marketMinNetToman &&
          (state.marketSearchQuery.isBlank() ||
            c.title.contains(state.marketSearchQuery, ignoreCase = true) ||
            c.summaryPublic.contains(state.marketSearchQuery, ignoreCase = true) ||
            c.categoryFamily.contains(state.marketSearchQuery, ignoreCase = true))
      }
    }

  val avgNet =
    remember(filteredTasks) {
      if (filteredTasks.isEmpty()) 0L
      else filteredTasks.map { calculateNetTakeHome(it.grossToman, it.commissionPercent) }.average().toLong()
    }
  val maxNet =
    remember(filteredTasks) {
      filteredTasks.maxOfOrNull { calculateNetTakeHome(it.grossToman, it.commissionPercent) } ?: 0L
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // 1. Full-Bleed Tonal Search & Filter Control Studio Band
    item {
      Column(
        modifier = Modifier.fillMaxWidth().background(colors.surfaceAlt),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier =
            Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
              .fillMaxWidth()
              .padding(start = TaskyarSpacing.md, end = TaskyarSpacing.md, top = TaskyarSpacing.md, bottom = 14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                "بازار کار",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                "${filteredTasks.size.toPersianNumber()} فرصت باز • دریافتی خالص پس از ۱۲٪ کارمزد",
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedInk,
              )
            }
            ContextualInfoButton(
              title = "چطور فرصت مناسب پیدا کنم؟",
              description = "بازار تسکی بر پایهٔ زمان آزاد، دریافتی خالص و شفافیت خوش‌حسابی کارفرما فیلتر می‌شود.",
              tips =
                listOf(
                  "ابتدا از نوار ساعت، بازهٔ زمانی آزاد خود را مشخص کن تا فقط کارهای قابل تحویل دیده شوند.",
                  "دریافتی خالص ساعتی با کف ساعتی ثبت‌شده در پروفایلت مقایسه می‌شود.",
                  "در کارهای «قیمت ثابت» قبول قطعی ثبت کن؛ در کارهای دیگر پیشنهاد خصوصی بفرست.",
                  "اگر موردی مبهم است «سؤال» را بزن و اگر مناسب نبود با دلیل کوتاه رد کن.",
                ),
              onOpenFullGuide = onOpenHelpGuide,
              testTag = "market_help_banner",
            )
          }

          if (isEmployer) {
            Surface(
              shape = RoundedCornerShape(TaskyarRadius.sm),
              color = colors.amberContainer,
              border = BorderStroke(1.dp, colors.amberBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  "در نمای کارفرما هستی؛ برای ثبت پیشنهاد به نمای مجری برو.",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.amberInk,
                  modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onSwitchToEmployee, modifier = Modifier.height(48.dp)) {
                  Text(
                    "حالت مجری",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.amberInk,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }

          TaskyarTextField(
            value = state.marketSearchQuery,
            onValueChange = onQueryChange,
            placeholder = "جستجو: اکسل، عکاسی، زیرنویس، شعبه...",
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.mutedInk) },
            trailingIcon = {
              if (state.marketSearchQuery.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                  Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                }
              }
            },
            cornerRadius = TaskyarRadius.md,
            modifier = Modifier.testTag("market_search_input"),
          )

          // Time-Window Rail
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  "تا چه ساعتی وقت داری؟",
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.mutedInk,
                  fontWeight = FontWeight.Medium,
                )
                ContextualInfoButton(
                  title = "فیلتر بر اساس زمان آزاد",
                  description = "فقط کارهایی نمایش داده می‌شوند که مهلت تحویل آن‌ها از ساعت انتخابی تو دیرتر نباشد.",
                  tips =
                    listOf(
                      "برای کارهای حضوری، زمان رفت‌وآمد و هماهنگی محل را هم در نظر بگیر.",
                      "ساعت آزاد پیش‌فرض در بخش ویرایش پروفایل قابل تغییر است.",
                    ),
                  onOpenFullGuide = onOpenHelpGuide,
                  testTag = "market_time_info_button",
                )
              }
              if (hasActiveFilter) {
                TextButton(
                  onClick = {
                    onModeChange(null)
                    onFreeUntilChange(23)
                    onMinNetChange(0L)
                    onQueryChange("")
                    if (state.marketShowSkipped) onToggleShowSkipped()
                  },
                  modifier = Modifier.height(48.dp),
                ) {
                  Icon(Icons.Rounded.FilterListOff, contentDescription = null, tint = colors.coralAccent, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("پاک‌سازی", style = MaterialTheme.typography.labelSmall, color = colors.coralAccent, fontWeight = FontWeight.SemiBold)
                }
              }
            }

            Surface(
              shape = RoundedCornerShape(TaskyarRadius.sm),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, colors.hairline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(modifier = Modifier.fillMaxWidth().padding(3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf(19 to "۱۹", 20 to "۲۰", 21 to "۲۱", 22 to "۲۲", 23 to "همه").forEach { (h, label) ->
                  val selected = state.marketFreeUntilHour == h
                  val bg by animateColorAsState(
                    if (selected) colors.tealContainer else Color.Transparent,
                    spring(),
                    label = "dial_bg",
                  )
                  val fg by animateColorAsState(
                    if (selected) colors.tealText else colors.mutedInk,
                    spring(),
                    label = "dial_fg",
                  )
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(TaskyarRadius.xs))
                        .background(bg)
                        .clickable { onFreeUntilChange(h) },
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = if (h == 23) label else "تا $label",
                      style = MaterialTheme.typography.labelMedium,
                      color = fg,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }

          // Mode & Threshold Chips
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            TaskyarChip(label = "همه", selected = state.marketModeFilter == null, onClick = { onModeChange(null) })
            TaskMode.entries.forEach { mode ->
              val sel = state.marketModeFilter == mode
              TaskyarChip(label = mode.label, selected = sel, onClick = { onModeChange(if (sel) null else mode) })
            }
            TaskyarChip(
              label = "بالای ۲۵۰ ه‍ خالص",
              selected = state.marketMinNetToman == 250_000L,
              onClick = { onMinNetChange(if (state.marketMinNetToman == 250_000L) 0L else 250_000L) },
            )
            if (skippedCount > 0) {
              TaskyarChip(
                label = "ردشده‌ها (${skippedCount.toPersianNumber()})",
                selected = state.marketShowSkipped,
                onClick = onToggleShowSkipped,
              )
            }
          }

          // 3-Column Live Match Metrics Strip
          if (filteredTasks.isNotEmpty()) {
            Surface(
              shape = RoundedCornerShape(TaskyarRadius.sm),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, colors.hairline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                MarketMetricCell("منطبق", "${filteredTasks.size.toPersianNumber()} کار", colors.tealText, Modifier.weight(0.85f))
                VerticalDivider(color = colors.hairline)
                MarketMetricCell("میانگین خالص", avgNet.formatShortToman(false), MaterialTheme.colorScheme.onSurface, Modifier.weight(1.1f))
                VerticalDivider(color = colors.hairline)
                MarketMetricCell("بیشترین خالص", maxNet.formatShortToman(false), colors.successText, Modifier.weight(1.05f))
              }
            }
          }
        }
        HorizontalDivider(color = colors.hairline)
      }
    }

    // 2. Asymmetric Individual Job Feed Cards
    if (filteredTasks.isEmpty()) {
      item {
        Column(
          modifier =
            Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
              .fillMaxWidth()
              .padding(vertical = 40.dp, horizontal = 24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier.size(52.dp).clip(CircleShape).background(colors.surfaceAlt),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.FilterListOff, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(26.dp))
          }
          Text(
            "کاری با این فیلترها پیدا نشد",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            "بازهٔ ساعتی یا حداقل دریافتی را بازتر کن تا فرصت‌های بیشتری دیده شوند.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedInk,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(4.dp))
          if (hasActiveFilter) {
            TaskyarSecondaryButton(
              text = "پاک‌سازی فیلترها",
              onClick = {
                onModeChange(null)
                onFreeUntilChange(23)
                onMinNetChange(0L)
                onQueryChange("")
                if (state.marketShowSkipped) onToggleShowSkipped()
              },
              icon = Icons.Rounded.FilterListOff,
              height = 48.dp,
            )
          }
          TextButton(onClick = onOpenHelpGuide, modifier = Modifier.height(48.dp)) {
            Text(
              "راهنمای بازار کار",
              style = MaterialTheme.typography.labelMedium,
              color = colors.tealText,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    } else {
      items(filteredTasks, key = { it.id }) { taskCase ->
        MarketJobCard(
          taskCase = taskCase,
          compact = compact,
          showHourlyNetHint = showHourlyHint,
          hourlyFloorK = state.userProfile.hourlyFloorK,
          onOpen = { onOpenCase(taskCase.id) },
          onBid = { proposalTarget = taskCase },
          onWithdraw = { onWithdrawProposal(taskCase.id) },
          onQuestion = { questionTarget = taskCase },
          onSkip = { skipTarget = taskCase },
          onRestore = { onRestoreSkipped(taskCase.id) },
          modifier =
            Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
              .fillMaxWidth()
              .padding(horizontal = TaskyarSpacing.md),
        )
      }
    }
  }

  proposalTarget?.let { target ->
    ProposalDialog(
      taskCase = target,
      onDismiss = { proposalTarget = null },
      onConfirm = { bid, eta, note -> onSubmitProposal(target.id, bid, eta, note); proposalTarget = null },
    )
  }

  questionTarget?.let { target ->
    QuestionDialog(
      taskCase = target,
      onDismiss = { questionTarget = null },
      onSend = { q -> onAskQuestion(target.id, q); questionTarget = null },
    )
  }

  skipTarget?.let { target ->
    SkipReasonDialog(
      taskTitle = target.title,
      onDismiss = { skipTarget = null },
      onSelectReason = { reason -> onSkipWithReason(target.id, reason); skipTarget = null },
    )
  }
}

@Composable
private fun MarketMetricCell(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  Column(
    modifier = modifier.padding(horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk, maxLines = 1)
    Text(
      value,
      style = MaterialTheme.typography.labelLarge,
      color = valueColor,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun MarketJobCard(
  taskCase: TaskCase,
  compact: Boolean,
  showHourlyNetHint: Boolean,
  hourlyFloorK: Int,
  onOpen: () -> Unit,
  onBid: () -> Unit,
  onWithdraw: () -> Unit,
  onQuestion: () -> Unit,
  onSkip: () -> Unit,
  onRestore: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val netToman = calculateNetTakeHome(taskCase.grossToman, taskCase.commissionPercent)
  val hourlyNetK = ((netToman / 1000.0) / taskCase.doerEstimatedHours.coerceAtLeast(0.5)).toInt()
  val meetsFloor = hourlyNetK >= hourlyFloorK
  val isFixedPrice = taskCase.assignmentMethod == AssignmentMethod.FIXED_PRICE

  val accentBarColor =
    when {
      taskCase.skippedReason != null -> colors.hairline
      taskCase.hasUserSubmittedProposal -> colors.successAccent
      showHourlyNetHint && !meetsFloor -> colors.amberAccent
      else -> colors.tealAccent
    }
  val cardBorder =
    when {
      taskCase.hasUserSubmittedProposal -> colors.successBorder
      else -> colors.hairline
    }

  Surface(
    onClick = onOpen,
    shape = RoundedCornerShape(TaskyarRadius.md),
    color = if (taskCase.hasUserSubmittedProposal) colors.successContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, cardBorder),
    modifier = modifier.testTag("market_card_${taskCase.id}"),
  ) {
    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
      Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(accentBarColor))
      Column(modifier = Modifier.weight(1f)) {
        // Asymmetric Main Body: Title/Meta (start) vs Net Payout Callout (end)
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 13.dp, end = 13.dp, top = if (compact) 12.dp else 14.dp, bottom = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              taskCase.title,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )

            // Compact Tag Row
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(TaskyarRadius.xs),
                color = colors.surfaceAlt,
              ) {
                Text(
                  taskCase.mode.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(13.dp))
                Text(
                  "${taskCase.durationMinutes.toPersianNumber()} د • ${taskCase.deadlineLabel}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.mutedInk,
                  maxLines = 1,
                )
              }
            }

            if (!compact) {
              Text(
                taskCase.summaryPublic,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          // Dedicated Net Payout Callout Box
          Surface(
            shape = RoundedCornerShape(TaskyarRadius.sm),
            color = if (meetsFloor || !showHourlyNetHint) colors.tealContainer.copy(alpha = 0.65f) else colors.amberContainer.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, if (meetsFloor || !showHourlyNetHint) colors.tealBorder else colors.amberBorder),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalAlignment = Alignment.End,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                netToman.formatShortToman(false),
                style = MaterialTheme.typography.titleMedium,
                color = if (meetsFloor || !showHourlyNetHint) colors.tealText else colors.amberInk,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
              Text(
                "خالص",
                style = MaterialTheme.typography.labelSmall,
                color = if (meetsFloor || !showHourlyNetHint) colors.tealText else colors.amberInk,
              )
              if (showHourlyNetHint) {
                Text(
                  "${hourlyNetK.toPersianNumber()} ه‍/س",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (meetsFloor) colors.mutedInk else colors.amberInk,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                )
              }
            }
          }
        }

        // Requester Trust & Risk Strip
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(14.dp))
          Text(
            "${taskCase.requesterTrust.displayName} (${taskCase.requesterTrust.tier.label})",
            style = MaterialTheme.typography.labelSmall,
            color = colors.mutedInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (taskCase.unsuccessfulVisitFeeToman > 0L) {
            Text(
              "مراجعه ${taskCase.unsuccessfulVisitFeeToman.formatShortToman(false)}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.mutedInk,
            )
          }
          if (taskCase.risk != RiskLevel.GREEN) {
            val riskColor = if (taskCase.risk == RiskLevel.YELLOW) colors.amberAccent else colors.coralAccent
            StatusInlineDot(taskCase.risk.label, riskColor, if (taskCase.risk == RiskLevel.YELLOW) colors.amberInk else colors.coralAccent)
          }
          if (taskCase.hasUserSubmittedProposal) {
            StatusInlineDot("ثبت‌شده", colors.successAccent, colors.successText)
          }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 6.dp), color = colors.hairline)

        // Action Bar
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (taskCase.skippedReason != null) {
            Text(
              "ردشده: ${taskCase.skippedReason.label}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.mutedInk,
              modifier = Modifier.padding(start = 6.dp).weight(1f),
            )
            TaskyarSecondaryButton(text = "بازگرداندن", onClick = onRestore, icon = Icons.Rounded.Restore, height = 48.dp)
          } else if (taskCase.hasUserSubmittedProposal) {
            TextButton(onClick = onWithdraw, modifier = Modifier.height(48.dp)) {
              Text("لغو پیشنهاد", style = MaterialTheme.typography.labelMedium, color = colors.coralAccent)
            }
            TaskyarSecondaryButton(text = "مشاهده پرونده", onClick = onOpen, height = 48.dp)
          } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = onSkip, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "به من نمی‌خوره", tint = colors.mutedInk, modifier = Modifier.size(18.dp))
              }
              TextButton(onClick = onQuestion, modifier = Modifier.height(48.dp)) {
                Text("سؤال", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            TaskyarPrimaryButton(
              text = if (isFixedPrice) "قبول قطعی" else "ارسال پیشنهاد",
              onClick = onBid,
              useDarkSpruce = false,
              height = 48.dp,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProposalDialog(taskCase: TaskCase, onDismiss: () -> Unit, onConfirm: (Long, String, String) -> Unit) {
  val colors = TaskyarColors.current
  var bidText by remember { mutableStateOf(taskCase.grossToman.toString()) }
  var etaText by remember { mutableStateOf(taskCase.deadlineLabel) }
  var noteText by remember { mutableStateOf("") }
  val bidVal = bidText.toLongOrNull() ?: taskCase.grossToman
  val netVal = calculateNetTakeHome(bidVal, taskCase.commissionPercent)
  val commVal = (bidVal - netVal).coerceAtLeast(0L)

  TaskyarModalDialog(
    title = if (taskCase.assignmentMethod == AssignmentMethod.FIXED_PRICE) "تأیید قبول با قیمت ثابت" else "ارسال پیشنهاد خصوصی",
    onDismiss = onDismiss,
    icon = if (taskCase.assignmentMethod == AssignmentMethod.FIXED_PRICE) Icons.Rounded.CheckCircle else Icons.Rounded.Gavel,
    content = {
      Text(taskCase.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      Surface(
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = colors.surfaceAlt,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("دریافتی خالص تو", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
            Text(netVal.formatToman(), style = MaterialTheme.typography.titleMedium, color = colors.tealText, fontWeight = FontWeight.Bold)
          }
          MoneySplitBar(
            netToman = netVal,
            commissionToman = commVal,
            passThroughToman = taskCase.passThroughExpenseToman,
            showLegend = true,
          )
        }
      }
      TaskyarTextField(
        value = bidText,
        onValueChange = { bidText = it.filter(Char::isDigit) },
        label = "مبلغ پیشنهادی (تومان)",
        leadingIcon = { Icon(Icons.Rounded.AttachMoney, contentDescription = null, tint = colors.tealText) },
        enabled = taskCase.assignmentMethod != AssignmentMethod.FIXED_PRICE,
      )
      TaskyarTextField(value = etaText, onValueChange = { etaText = it }, label = "زمان تحویل")
      TaskyarTextField(value = noteText, onValueChange = { noteText = it }, label = "توضیح کوتاه مرتبط با این مهارت", singleLine = false, minLines = 2, maxLines = 3)
    },
    actions = {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskyarSecondaryButton(text = "انصراف", onClick = onDismiss, modifier = Modifier.weight(0.75f))
        TaskyarPrimaryButton(text = "ثبت و ارسال", onClick = { onConfirm(bidVal, etaText, noteText) }, height = 48.dp, modifier = Modifier.weight(1.25f))
      }
    },
  )
}

@Composable
private fun QuestionDialog(taskCase: TaskCase, onDismiss: () -> Unit, onSend: (String) -> Unit) {
  var q by remember { mutableStateOf("") }
  TaskyarModalDialog(
    title = "سؤال برای رفع ابهام",
    onDismiss = onDismiss,
    icon = Icons.AutoMirrored.Rounded.HelpOutline,
    iconTint = TaskyarColors.current.tealText,
    iconBg = TaskyarColors.current.tealContainer,
    content = {
      Text("سؤالت در گفت‌وگوی پرونده «${taskCase.title}» ثبت می‌شود.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      TaskyarTextField(
        value = q,
        onValueChange = { q = it },
        label = "متن سؤال",
        placeholder = "مثلاً: فایل ورودی اکسل است یا تصویر؟",
        singleLine = false,
        minLines = 3,
        maxLines = 4,
      )
    },
    actions = {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskyarSecondaryButton(text = "بستن", onClick = onDismiss, modifier = Modifier.weight(0.75f))
        TaskyarPrimaryButton(text = "ارسال سؤال", onClick = { onSend(q) }, enabled = q.isNotBlank(), height = 48.dp, modifier = Modifier.weight(1.25f))
      }
    },
  )
}

@Composable
private fun SkipReasonDialog(taskTitle: String, onDismiss: () -> Unit, onSelectReason: (SkipReason) -> Unit) {
  val colors = TaskyarColors.current
  TaskyarModalDialog(
    title = "چرا به تو نمی‌خورد؟",
    onDismiss = onDismiss,
    icon = Icons.Rounded.Close,
    iconTint = colors.amberInk,
    iconBg = colors.amberContainer,
    content = {
      Text("ثبت دلیل کمک می‌کند سفارش‌دهنده فقط همان عامل را اصلاح کند ($taskTitle).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SkipReason.entries.forEach { reason ->
          Surface(
            onClick = { onSelectReason(reason) },
            shape = RoundedCornerShape(TaskyarRadius.sm),
            color = colors.surfaceAlt,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Row(modifier = Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
              Text(reason.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
              Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(colors.amberAccent.copy(alpha = 0.7f)))
            }
          }
        }
      }
    },
    actions = {
      TaskyarSecondaryButton(text = "انصراف", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
    },
  )
}
