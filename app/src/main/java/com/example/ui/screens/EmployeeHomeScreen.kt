package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PaymentStatus
import com.example.model.TaskCase
import com.example.model.TaskMode
import com.example.model.UserRoleInCase
import com.example.ui.components.ContextualInfoButton
import com.example.ui.components.DailyAvailabilityDial
import com.example.ui.components.DialTaskMarker
import com.example.ui.components.SectionHeader
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.calculateNetTakeHome
import com.example.ui.util.formatShortToman
import com.example.ui.util.toPersianNumber
import com.example.viewmodel.TaskyarUiState

/**
 * Employee Daily Focus Studio:
 * Editorial focus header + floor badge -> full-bleed tonal Availability Dial band ->
 * horizontal waiting proposals tickets -> 3-tile Mode Bento -> open-canvas commitments ->
 * split Earnings Ticket.
 */
@Composable
fun EmployeeHomeScreen(
  state: TaskyarUiState,
  onFindWorkClick: (TaskMode?) -> Unit,
  onSelectFreeUntilHour: (Int) -> Unit,
  onOpenCase: (String) -> Unit,
  onToggleTheme: () -> Unit,
  onToggleAccountMode: () -> Unit,
  onOpenProfile: () -> Unit,
  onOpenPilotLab: () -> Unit,
  onOpenMyTasks: () -> Unit,
  onOpenHelpGuide: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val compact = state.appSettings.compactCards
  val reducedMotion = state.appSettings.reducedMotion
  val firstName =
    remember(state.userProfile.displayName) {
      state.userProfile.displayName.trim().substringBefore(" ").ifBlank { "دوست عزیز" }
    }

  val openMarketTasks =
    remember(state.cases) {
      state.cases.filter { it.roleInCase == UserRoleInCase.MARKET_OPEN && it.skippedReason == null }
    }

  val dialMarkers =
    remember(openMarketTasks, state.userProfile.hourlyFloorK) {
      openMarketTasks.map { task ->
        val net = calculateNetTakeHome(task.grossToman, task.commissionPercent)
        val hourlyNetK = ((net / 1000.0) / task.doerEstimatedHours.coerceAtLeast(0.5)).toInt()
        DialTaskMarker(
          id = task.id,
          deadlineHour = task.deadlineHour,
          netToman = net,
          meetsFloor = hourlyNetK >= state.userProfile.hourlyFloorK,
        )
      }
    }
  val matchingNowCount =
    remember(openMarketTasks, state.marketFreeUntilHour) {
      openMarketTasks.count { it.deadlineHour <= state.marketFreeUntilHour }
    }

  val takenCases =
    remember(state.cases) { state.cases.filter { it.roleInCase == UserRoleInCase.DOER } }
  val waitingProposals =
    remember(state.cases) { state.cases.filter { it.hasUserSubmittedProposal } }

  val onlineCount = remember(openMarketTasks) { openMarketTasks.count { it.mode == TaskMode.ONLINE } }
  val inPersonCount = remember(openMarketTasks) { openMarketTasks.count { it.mode == TaskMode.IN_PERSON } }
  val hybridCount = remember(openMarketTasks) { openMarketTasks.count { it.mode == TaskMode.HYBRID } }

  val confirmedEarnings =
    remember(state.ledger) {
      state.ledger.filter { it.isIncoming && it.paymentStatus == PaymentStatus.CONFIRMED }
        .sumOf { (it.grossToman - it.commissionToman) + it.passThroughToman }
    }
  val payableEarnings =
    remember(state.ledger) {
      state.ledger.filter { it.isIncoming && it.paymentStatus == PaymentStatus.PAYABLE }
        .sumOf { it.grossToman - it.commissionToman }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(top = TaskyarSpacing.sm, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(if (compact) 18.dp else 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // 1. Calm Top Bar
    item {
      HomeTopBar(
        state = state,
        onToggleTheme = onToggleTheme,
        onToggleAccountMode = onToggleAccountMode,
        onOpenProfile = onOpenProfile,
        onOpenPilotLab = onOpenPilotLab,
        onOpenHelpGuide = onOpenHelpGuide,
        onOpenSettings = onOpenSettings,
      )
    }

    // 2. Editorial Daily Focus Greeting + Clickable Hourly Floor Pill
    item {
      Row(
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            "برنامه امروز، $firstName",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            "${takenCases.size.toPersianNumber()} تعهد فعال • ${waitingProposals.size.toPersianNumber()} پیشنهاد در انتظار",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedInk,
          )
        }
        Surface(
          onClick = onOpenProfile,
          shape = RoundedCornerShape(TaskyarRadius.pill),
          color = colors.tealContainer,
          border = BorderStroke(1.dp, colors.tealBorder),
          modifier = Modifier.height(48.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(Icons.Rounded.Tune, contentDescription = "تغییر کف ساعتی", tint = colors.tealText, modifier = Modifier.size(15.dp))
            Text(
              "کف ${state.userProfile.hourlyFloorK.toPersianNumber()} ه‍",
              style = MaterialTheme.typography.labelSmall,
              color = colors.tealText,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    // 3. Full-Bleed Tonal Availability Dial Studio Band
    item {
      Column(
        modifier = Modifier.fillMaxWidth().background(colors.surfaceAlt),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        HorizontalDivider(color = colors.hairline)
        Column(
          modifier =
            Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
              .fillMaxWidth()
              .padding(horizontal = TaskyarSpacing.md, vertical = 18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              "تطبیق زمان آزاد با بازار",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Bold,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(colors.tealAccent))
              Text(
                "بالای کف ساعتی",
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedInk,
              )
            }
          }

          DailyAvailabilityDial(
            freeUntilHour = state.marketFreeUntilHour,
            onSelectHour = onSelectFreeUntilHour,
            allOpenTasks = dialMarkers,
            reducedMotion = reducedMotion,
          )

          TaskyarPrimaryButton(
            text = "مشاهده ${matchingNowCount.toPersianNumber()} فرصت منطبق در بازار",
            onClick = { onFindWorkClick(null) },
            icon = Icons.Rounded.Search,
            useDarkSpruce = false,
            height = 50.dp,
            modifier = Modifier.fillMaxWidth().testTag("home_find_work_button"),
          )
        }
        HorizontalDivider(color = colors.hairline)
      }
    }

    // 4. Horizontal Waiting Proposals Ticket Strip
    if (waitingProposals.isNotEmpty()) {
      item {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier =
              Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = TaskyarSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(colors.amberAccent))
              Text(
                "پیشنهادهای در انتظار پاسخ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              "${waitingProposals.size.toPersianNumber()} مورد",
              style = MaterialTheme.typography.labelMedium,
              color = colors.amberInk,
              fontWeight = FontWeight.SemiBold,
            )
          }

          LazyRow(
            contentPadding = PaddingValues(horizontal = TaskyarSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(waitingProposals, key = { "waiting_${it.id}" }) { taskCase ->
              WaitingProposalTicket(taskCase = taskCase, onClick = { onOpenCase(taskCase.id) })
            }
          }
        }
      }
    }

    // 5. 3-Tile Mode Launcher Bento with Live Open Counts
    item {
      Column(
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpacing.md),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SectionHeader(title = "فرصت‌ها بر اساس شیوه اجرا", modifier = Modifier.weight(1f))
          ContextualInfoButton(
            title = "تفاوت سه مسیر اجرای کار",
            description = "هر کار در تسکی یکی از سه ساختار آنلاین، حضوری یا ترکیبی را دارد تا ریسک، حریم خصوصی و روش تسویه از ابتدا روشن باشد.",
            tips =
              listOf(
                "آنلاین: هیچ نشانی پرسیده نمی‌شود و تحویل از طریق فایل انجام می‌شود.",
                "حضوری: تا لحظه توافق فقط محدوده نمایش داده می‌شود و بند مراجعه ناموفق فعال است.",
                "ترکیبی: چند مرحله وابسته با مسئول و سهم مالی کاملاً مجزا.",
              ),
            onOpenFullGuide = onOpenHelpGuide,
            testTag = "home_modes_info_button",
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          EmployeeModeBentoCard(
            icon = Icons.Outlined.Wifi,
            title = "آنلاین",
            count = onlineCount,
            onClick = { onFindWorkClick(TaskMode.ONLINE) },
            modifier = Modifier.weight(1f),
          )
          EmployeeModeBentoCard(
            icon = Icons.Outlined.LocationOn,
            title = "حضوری",
            count = inPersonCount,
            onClick = { onFindWorkClick(TaskMode.IN_PERSON) },
            modifier = Modifier.weight(1f),
          )
          EmployeeModeBentoCard(
            icon = Icons.Outlined.Layers,
            title = "ترکیبی",
            count = hybridCount,
            onClick = { onFindWorkClick(TaskMode.HYBRID) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // 6. Open-Canvas Active Commitments Ledger
    item {
      Column(
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpacing.md),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SectionHeader(
          title = "تعهدهای در حال انجام",
          subtitle = "پرونده‌هایی که تحویل آن‌ها بر عهده توست",
          actionLabel = "همه",
          onAction = onOpenMyTasks,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(color = colors.hairline)
          if (takenCases.isEmpty()) {
            Box(
              modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 12.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                "هنوز کاری قبول نکرده‌ای؛ از دکمه بازار کار شروع کن.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedInk,
              )
            }
            HorizontalDivider(color = colors.hairline)
          } else {
            takenCases.forEach { taskCase ->
              ActiveCaseLedgerRow(
                taskCase = taskCase,
                compact = compact,
                showStartAccentBar = true,
                horizontalPadding = 10.dp,
                onClick = { onOpenCase(taskCase.id) },
              )
              HorizontalDivider(color = colors.hairline)
            }
          }
        }
      }
    }

    // 7. Split Earnings Ticket
    item {
      Surface(
        onClick = onOpenProfile,
        shape = RoundedCornerShape(TaskyarRadius.lg),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.tealBorder),
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpacing.md),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1.2f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier.size(40.dp).clip(RoundedCornerShape(TaskyarRadius.sm)).background(colors.tealContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = colors.tealText, modifier = Modifier.size(20.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text("خالص تسویه‌شده", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
              Text(
                confirmedEarnings.formatShortToman(),
                style = MaterialTheme.typography.titleLarge,
                color = colors.tealText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          VerticalDivider(modifier = Modifier.fillMaxHeight().padding(horizontal = 12.dp), color = colors.hairline)
          Column(
            modifier = Modifier.weight(0.8f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text("قابل تسویه", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
            Text(
              payableEarnings.formatShortToman(),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }

    // 8. Help & Trust Footer
    item {
      Column(
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        HorizontalDivider(color = colors.hairline)
        UtilityNavigationRow(
          icon = Icons.AutoMirrored.Rounded.HelpOutline,
          title = "راهنمای کامل تسکی",
          subtitle = "نحوه ارسال پیشنهاد، دریافتی خالص و حق توقف امن",
          onClick = onOpenHelpGuide,
          testTag = "home_open_help_button",
        )
        HorizontalDivider(color = colors.hairline)
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Outlined.Shield, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(15.dp))
          Text(
            "بند مراجعهٔ ناموفق، تفکیک کارمزد و حق توقف امن برای محافظت از زمان شما فعال است.",
            style = MaterialTheme.typography.labelSmall,
            color = colors.mutedInk,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun WaitingProposalTicket(
  taskCase: TaskCase,
  onClick: () -> Unit,
) {
  val colors = TaskyarColors.current
  val bid = taskCase.userProposalAmountToman ?: taskCase.grossToman
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(TaskyarRadius.md),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, colors.amberBorder),
    modifier = Modifier.width(268.dp),
  ) {
    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
      Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(colors.amberAccent))
      Column(
        modifier = Modifier.weight(1f).padding(horizontal = 13.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = colors.amberInk, modifier = Modifier.size(14.dp))
            Text(
              "منتظر پاسخ کارفرما",
              style = MaterialTheme.typography.labelSmall,
              color = colors.amberInk,
              fontWeight = FontWeight.SemiBold,
            )
          }
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "مشاهده", tint = colors.mutedInk, modifier = Modifier.size(15.dp))
        }
        Text(
          taskCase.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("مبلغ پیشنهادی", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
          Text(bid.formatShortToman(), style = MaterialTheme.typography.labelMedium, color = colors.tealText, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun EmployeeModeBentoCard(
  icon: ImageVector,
  title: String,
  count: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val hasOpen = count > 0
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(TaskyarRadius.md),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, if (hasOpen) colors.tealBorder else colors.hairline),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(CircleShape)
            .background(if (hasOpen) colors.tealContainer else colors.surfaceAlt),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          icon,
          contentDescription = title,
          tint = if (hasOpen) colors.tealText else colors.mutedInk,
          modifier = Modifier.size(18.dp),
        )
      }
      Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
      )
      Text(
        "${count.toPersianNumber()} فرصت",
        style = MaterialTheme.typography.labelSmall,
        color = if (hasOpen) colors.tealText else colors.mutedInk,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}
