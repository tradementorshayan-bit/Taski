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
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.WorkOutline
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccountMode
import com.example.model.ExecutionStatus
import com.example.model.TaskCase
import com.example.model.UserRoleInCase
import com.example.model.WorkspaceKind
import com.example.ui.components.ContextualInfoButton
import com.example.ui.components.TaskyarChip
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.ThreeStatusStrip
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.formatShortToman
import com.example.ui.util.toPersianNumber
import com.example.viewmodel.MyTasksSegment
import com.example.viewmodel.TaskyarUiState

private enum class EmployerOrderFilter(val label: String) {
  ALL("همه"),
  ACTION("نیاز به اقدام"),
  ACTIVE("در اجرا"),
  CLOSED("بسته"),
}

/**
 * Role-distinct task workspace:
 * - Employer Order Board: 4 interactive Status KPI Bento tiles + workspace filters + status-striped cards.
 * - Employee Personal Tracker: bold segmented toggle + active value strip + waiting-state proposal tickets.
 */
@Composable
fun MyTasksScreen(
  state: TaskyarUiState,
  onSegmentChange: (MyTasksSegment) -> Unit,
  onWorkspaceChange: (WorkspaceKind) -> Unit,
  onOpenCase: (String) -> Unit,
  onGoCreate: () -> Unit,
  onGoMarket: () -> Unit,
  onToggleAccountMode: () -> Unit,
  onOpenHelpGuide: () -> Unit = {},
  hasFloatingDock: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val compact = state.appSettings.compactCards
  val isEmployer = state.accountMode == AccountMode.EMPLOYER
  var employerFilter by remember { mutableStateOf(EmployerOrderFilter.ALL) }

  val delegatedAll =
    remember(state.cases, state.currentWorkspace) {
      state.cases.filter {
        it.roleInCase == UserRoleInCase.REQUESTER &&
          (state.currentWorkspace == WorkspaceKind.ALL || it.workspace == state.currentWorkspace)
      }
    }
  val actionCount =
    remember(delegatedAll) {
      delegatedAll.count {
        it.pendingChangeRequest?.status == "pending" ||
          it.executionStatus == ExecutionStatus.DELIVERED ||
          (it.executionStatus == ExecutionStatus.OPEN && it.proposals.isNotEmpty())
      }
    }
  val activeCount =
    remember(delegatedAll) {
      delegatedAll.count {
        it.executionStatus == ExecutionStatus.IN_PROGRESS ||
          it.executionStatus == ExecutionStatus.READY ||
          it.executionStatus == ExecutionStatus.OPEN ||
          it.executionStatus == ExecutionStatus.DRAFT
      }
    }
  val closedCount =
    remember(delegatedAll) {
      delegatedAll.count { it.executionStatus == ExecutionStatus.CLOSED || it.executionStatus == ExecutionStatus.ACCEPTED }
    }
  val employerFiltered =
    remember(delegatedAll, employerFilter) {
      when (employerFilter) {
        EmployerOrderFilter.ALL -> delegatedAll
        EmployerOrderFilter.ACTION ->
          delegatedAll.filter {
            it.pendingChangeRequest?.status == "pending" ||
              it.executionStatus == ExecutionStatus.DELIVERED ||
              (it.executionStatus == ExecutionStatus.OPEN && it.proposals.isNotEmpty())
          }
        EmployerOrderFilter.ACTIVE ->
          delegatedAll.filter {
            it.executionStatus == ExecutionStatus.IN_PROGRESS ||
              it.executionStatus == ExecutionStatus.READY ||
              it.executionStatus == ExecutionStatus.OPEN ||
              it.executionStatus == ExecutionStatus.DRAFT
          }
        EmployerOrderFilter.CLOSED ->
          delegatedAll.filter { it.executionStatus == ExecutionStatus.CLOSED || it.executionStatus == ExecutionStatus.ACCEPTED }
      }
    }

  val takenCount = remember(state.cases) { state.cases.count { it.roleInCase == UserRoleInCase.DOER } }
  val appliedCount = remember(state.cases) { state.cases.count { it.hasUserSubmittedProposal } }
  val effectiveEmployeeSegment =
    if (state.myTasksSegment == MyTasksSegment.DELEGATED) MyTasksSegment.TAKEN else state.myTasksSegment
  val employeeFiltered =
    remember(state.cases, effectiveEmployeeSegment, state.currentWorkspace) {
      state.cases.filter { c ->
        val roleOk =
          if (effectiveEmployeeSegment == MyTasksSegment.TAKEN) c.roleInCase == UserRoleInCase.DOER
          else c.hasUserSubmittedProposal
        roleOk && (state.currentWorkspace == WorkspaceKind.ALL || c.workspace == state.currentWorkspace)
      }
    }

  val displayedList = if (isEmployer) employerFiltered else employeeFiltered
  val totalDisplayedGross =
    remember(displayedList) {
      displayedList.sumOf { it.userProposalAmountToman ?: it.grossToman }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding =
      PaddingValues(
        top = TaskyarSpacing.md,
        bottom = 32.dp,
        start = TaskyarSpacing.md,
        end = TaskyarSpacing.md,
      ),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // 1. Role-specific Masthead
    item {
      Row(
        modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              if (isEmployer) "سفارش‌های سپرده‌شده" else "کارهای من",
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            ContextualInfoButton(
              title = if (isEmployer) "مدیریت سفارش‌های کارفرما" else "پیگیری تعهدها و پیشنهادها",
              description =
                if (isEmployer) "سفارش‌های ثبت‌شده بر اساس وضعیت تصمیم و اجرا فیلتر می‌شوند تا پیگیری ساده بماند."
                else "کارهای قبول‌شده و پیشنهادهایی که هنوز در صف بررسی هستند از هم تفکیک شده‌اند.",
              tips =
                if (isEmployer) {
                  listOf(
                    "نیاز به اقدام: پیشنهاد جدید، درخواست تغییر نسخه یا تحویل آماده بررسی.",
                    "برای دیدن کارهای قبلی فضای کار را روی «همه» بگذار.",
                  )
                } else {
                  listOf(
                    "گرفته‌ام: پرونده‌هایی که تحویل آن‌ها بر عهده توست.",
                    "پیشنهادهایم: درخواست‌هایی که منتظر تأیید کارفرما هستند.",
                  )
                },
              onOpenFullGuide = onOpenHelpGuide,
              testTag = "mytasks_info_button",
            )
          }
          Text(
            if (isEmployer) "${delegatedAll.size.toPersianNumber()} سفارش در ${state.currentWorkspace.label}"
            else "${(takenCount + appliedCount).toPersianNumber()} مورد فعال • فضای انجام‌دهنده",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedInk,
          )
        }
        Surface(
          onClick = onToggleAccountMode,
          shape = RoundedCornerShape(TaskyarRadius.pill),
          color = colors.surfaceAlt,
          border = BorderStroke(1.dp, colors.hairline),
          modifier = Modifier.height(48.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = if (!isEmployer) Icons.Rounded.WorkOutline else Icons.Rounded.BusinessCenter,
              contentDescription = "تغییر نقش حساب",
              tint = colors.tealText,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = state.accountMode.shortLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }

    // 2. Role-specific Control Panel
    item {
      Column(
        modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (isEmployer) {
          // 4 Interactive Status KPI Bento Tiles
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EmployerKpiFilterTile(
              label = "همه",
              count = delegatedAll.size,
              accentColor = if (colors.isDark) colors.blueInfo else colors.navyHero,
              selected = employerFilter == EmployerOrderFilter.ALL,
              onClick = { employerFilter = EmployerOrderFilter.ALL },
              modifier = Modifier.weight(1f),
            )
            EmployerKpiFilterTile(
              label = "اقدام",
              count = actionCount,
              accentColor = colors.amberAccent,
              selected = employerFilter == EmployerOrderFilter.ACTION,
              onClick = { employerFilter = EmployerOrderFilter.ACTION },
              modifier = Modifier.weight(1f),
            )
            EmployerKpiFilterTile(
              label = "در اجرا",
              count = activeCount,
              accentColor = colors.tealAccent,
              selected = employerFilter == EmployerOrderFilter.ACTIVE,
              onClick = { employerFilter = EmployerOrderFilter.ACTIVE },
              modifier = Modifier.weight(1f),
            )
            EmployerKpiFilterTile(
              label = "بسته",
              count = closedCount,
              accentColor = colors.successAccent,
              selected = employerFilter == EmployerOrderFilter.CLOSED,
              onClick = { employerFilter = EmployerOrderFilter.CLOSED },
              modifier = Modifier.weight(1f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            WorkspaceKind.entries.forEach { ws ->
              TaskyarChip(
                label = ws.label,
                selected = state.currentWorkspace == ws,
                onClick = { onWorkspaceChange(ws) },
              )
            }
          }
        } else {
          // Employee Segmented Role Focus Toggle + Total Value Banner
          Surface(
            shape = RoundedCornerShape(TaskyarRadius.md),
            color = colors.surfaceAlt,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(modifier = Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              EmployeeSegmentPill(
                label = "گرفته‌ام",
                count = takenCount,
                selected = effectiveEmployeeSegment == MyTasksSegment.TAKEN,
                onClick = { onSegmentChange(MyTasksSegment.TAKEN) },
                modifier = Modifier.weight(1f),
              )
              EmployeeSegmentPill(
                label = "پیشنهادهایم",
                count = appliedCount,
                selected = effectiveEmployeeSegment == MyTasksSegment.APPLIED,
                onClick = { onSegmentChange(MyTasksSegment.APPLIED) },
                modifier = Modifier.weight(1f),
              )
            }
          }

          if (displayedList.isNotEmpty()) {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(TaskyarRadius.sm))
                  .background(colors.tealContainer.copy(alpha = 0.5f))
                  .padding(horizontal = 12.dp, vertical = 9.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                if (effectiveEmployeeSegment == MyTasksSegment.TAKEN) "ارزش کل تعهدهای فعال"
                else "مجموع مبلغ پیشنهادهای باز",
                style = MaterialTheme.typography.labelSmall,
                color = colors.tealText,
              )
              Text(
                totalDisplayedGross.formatShortToman(),
                style = MaterialTheme.typography.labelLarge,
                color = colors.tealText,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }

    // 3. Individual Case Cards or Role-Tailored Empty State
    if (displayedList.isEmpty()) {
      item {
        Column(
          modifier =
            Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
              .fillMaxWidth()
              .padding(vertical = 44.dp, horizontal = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier.size(52.dp).clip(CircleShape).background(colors.surfaceAlt),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Outlined.Inbox, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(26.dp))
          }
          Text(
            if (isEmployer) "سفارشی در این فیلتر نیست"
            else if (effectiveEmployeeSegment == MyTasksSegment.TAKEN) "هنوز کاری قبول نکرده‌ای"
            else "هنوز پیشنهادی ثبت نکرده‌ای",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            if (isEmployer) "با چند جمله و یک قالب آماده، سفارش جدیدی ثبت کن."
            else if (effectiveEmployeeSegment == MyTasksSegment.TAKEN) "از بازار کار یک فرصت با قیمت ثابت یا پیشنهاد منتخب بردار."
            else "روی فرصت‌های متناسب با زمان آزادت پیشنهاد بفرست تا این‌جا پیگیری شوند.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedInk,
            textAlign = TextAlign.Center,
          )
          TaskyarPrimaryButton(
            text = if (isEmployer) "ثبت سفارش جدید" else "مشاهده بازار کار",
            onClick = if (isEmployer) onGoCreate else onGoMarket,
            icon = if (isEmployer) Icons.Rounded.Add else Icons.Rounded.Explore,
            useDarkSpruce = isEmployer,
            height = 48.dp,
            modifier = Modifier.padding(top = 6.dp),
          )
        }
      }
    } else {
      items(displayedList, key = { it.id }) { taskCase ->
        MyTaskOrderCard(
          taskCase = taskCase,
          isEmployer = isEmployer,
          compact = compact,
          onClick = { onOpenCase(taskCase.id) },
          modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun EmployerKpiFilterTile(
  label: String,
  count: Int,
  accentColor: Color,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val bg by animateColorAsState(
    if (selected) MaterialTheme.colorScheme.surface else colors.surfaceAlt,
    spring(),
    label = "kpi_bg",
  )
  val border by animateColorAsState(
    if (selected) accentColor else colors.hairline,
    spring(),
    label = "kpi_bd",
  )

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(TaskyarRadius.md),
    color = bg,
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, border),
    modifier = modifier.height(74.dp),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(accentColor))
        Text(
          count.toPersianNumber(),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        label,
        style = MaterialTheme.typography.labelSmall,
        color = if (selected) MaterialTheme.colorScheme.onSurface else colors.mutedInk,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun EmployeeSegmentPill(
  label: String,
  count: Int,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val bg by animateColorAsState(
    if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
    spring(),
    label = "emp_seg_bg",
  )
  val fg by animateColorAsState(
    if (selected) MaterialTheme.colorScheme.onSurface else colors.mutedInk,
    spring(),
    label = "emp_seg_fg",
  )
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(TaskyarRadius.sm),
    color = bg,
    border = if (selected) BorderStroke(1.dp, colors.hairline) else null,
    modifier = modifier.height(48.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 10.dp),
    ) {
      Text(label, style = MaterialTheme.typography.labelLarge, color = fg, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
      Spacer(Modifier.width(6.dp))
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(TaskyarRadius.pill))
            .background(if (selected) colors.tealContainer else colors.hairline.copy(alpha = 0.7f))
            .padding(horizontal = 7.dp, vertical = 2.dp),
      ) {
        Text(
          count.toPersianNumber(),
          style = MaterialTheme.typography.labelSmall,
          color = if (selected) colors.tealText else colors.mutedInk,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
private fun MyTaskOrderCard(
  taskCase: TaskCase,
  isEmployer: Boolean,
  compact: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val needsAction =
    taskCase.pendingChangeRequest?.status == "pending" ||
      taskCase.executionStatus == ExecutionStatus.DELIVERED ||
      (isEmployer && taskCase.executionStatus == ExecutionStatus.OPEN && taskCase.proposals.isNotEmpty())
  val isWaitingBid = !isEmployer && taskCase.hasUserSubmittedProposal

  val accentColor =
    when {
      isWaitingBid || needsAction -> colors.amberAccent
      taskCase.executionStatus == ExecutionStatus.CLOSED || taskCase.executionStatus == ExecutionStatus.ACCEPTED -> colors.successAccent
      isEmployer -> if (colors.isDark) colors.blueInfo else colors.navyHero
      else -> colors.tealAccent
    }
  val borderColor = if (isWaitingBid || needsAction) colors.amberBorder else colors.hairline

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(TaskyarRadius.md),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier,
  ) {
    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
      Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(accentColor))
      Column(modifier = Modifier.weight(1f)) {
        ActiveCaseLedgerRow(taskCase = taskCase, compact = compact, onClick = onClick)
        if (isWaitingBid) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .background(colors.amberContainer.copy(alpha = 0.65f))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Outlined.Schedule, contentDescription = null, tint = colors.amberInk, modifier = Modifier.size(15.dp))
              Text(
                "منتظر پاسخ کارفرما",
                style = MaterialTheme.typography.labelSmall,
                color = colors.amberInk,
                fontWeight = FontWeight.SemiBold,
              )
            }
            Text(
              "پیشنهاد: ${(taskCase.userProposalAmountToman ?: taskCase.grossToman).formatShortToman()}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.amberInk,
              fontWeight = FontWeight.Bold,
            )
          }
        } else {
          HorizontalDivider(color = colors.hairline)
          Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            ThreeStatusStrip(
              execution = taskCase.executionStatus,
              payment = taskCase.paymentStatus,
              dispute = taskCase.disputeStatus,
            )
          }
        }
      }
    }
  }
}
