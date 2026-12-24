package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TaskyarSeedData
import com.example.model.ExecutionStatus
import com.example.model.PaymentStatus
import com.example.model.TaskCase
import com.example.model.TaskTemplate
import com.example.model.UserRoleInCase
import com.example.model.WorkspaceKind
import com.example.ui.components.OrderPipelineInteractive
import com.example.ui.components.PipelineStageNode
import com.example.ui.components.SectionHeader
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.formatShortToman
import com.example.ui.util.toPersianNumber
import com.example.viewmodel.TaskyarUiState

/**
 * Employer Command Center:
 * Asymmetric ink hero bento -> swipeable decision queue tickets -> open-canvas pipeline &
 * ledger rows -> 2-column Bento shortcuts -> editorial numbered template index.
 */
@Composable
fun EmployerHomeScreen(
  state: TaskyarUiState,
  onDelegateClick: () -> Unit,
  onOpenCase: (String) -> Unit,
  onStartTemplate: (TaskTemplate) -> Unit,
  onSelectWorkspace: (WorkspaceKind) -> Unit,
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
  var selectedStageKey by remember { mutableStateOf("all") }

  val firstName =
    remember(state.userProfile.displayName) {
      state.userProfile.displayName.trim().substringBefore(" ").ifBlank { "دوست عزیز" }
    }

  val delegatedOrders =
    remember(state.cases, state.currentWorkspace) {
      state.cases.filter {
        it.roleInCase == UserRoleInCase.REQUESTER &&
          (state.currentWorkspace == WorkspaceKind.ALL || it.workspace == state.currentWorkspace)
      }
    }

  val waitingOrders =
    remember(delegatedOrders) {
      delegatedOrders.filter {
        it.executionStatus == ExecutionStatus.DRAFT ||
          it.executionStatus == ExecutionStatus.OPEN ||
          it.executionStatus == ExecutionStatus.READY
      }
    }
  val inProgressOrders =
    remember(delegatedOrders) {
      delegatedOrders.filter { it.executionStatus == ExecutionStatus.IN_PROGRESS }
    }
  val deliveredOrders =
    remember(delegatedOrders) {
      delegatedOrders.filter {
        it.executionStatus == ExecutionStatus.DELIVERED || it.executionStatus == ExecutionStatus.ACCEPTED
      }
    }
  val closedOrders =
    remember(delegatedOrders) {
      delegatedOrders.filter { it.executionStatus == ExecutionStatus.CLOSED }
    }

  val filteredOrders =
    remember(selectedStageKey, delegatedOrders, waitingOrders, inProgressOrders, deliveredOrders, closedOrders) {
      when (selectedStageKey) {
        "waiting" -> waitingOrders
        "in_progress" -> inProgressOrders
        "delivered" -> deliveredOrders
        "closed" -> closedOrders
        else -> delegatedOrders
      }
    }

  val decisionQueue =
    remember(delegatedOrders) {
      delegatedOrders.filter {
        it.pendingChangeRequest?.status == "pending" ||
          it.executionStatus == ExecutionStatus.DELIVERED ||
          (it.executionStatus == ExecutionStatus.OPEN && it.proposals.isNotEmpty())
      }
    }

  val totalOutgoingConfirmed =
    remember(state.ledger) {
      state.ledger.filter { !it.isIncoming && it.paymentStatus == PaymentStatus.CONFIRMED }.sumOf { it.grossToman }
    }
  val totalOutgoingPending =
    remember(state.ledger) {
      state.ledger.filter { !it.isIncoming && it.paymentStatus != PaymentStatus.CONFIRMED }.sumOf { it.grossToman }
    }

  val pipelineStages =
    remember(waitingOrders.size, inProgressOrders.size, deliveredOrders.size, closedOrders.size, colors) {
      listOf(
        PipelineStageNode("waiting", "انتظار", waitingOrders.size, colors.amberAccent),
        PipelineStageNode("in_progress", "در اجرا", inProgressOrders.size, colors.tealAccent),
        PipelineStageNode("delivered", "بررسی", deliveredOrders.size, colors.blueInfo),
        PipelineStageNode("closed", "بسته", closedOrders.size, colors.successAccent),
      )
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

    // 2. Dark Architectural Command Hero Bento
    item {
      val heroBg = if (colors.isDark) colors.surfaceElevated else colors.navyHero
      val heroBorder = if (colors.isDark) colors.cardBorder else Color.Transparent
      val onHero = Color.White
      val onHeroMuted = Color.White.copy(alpha = 0.70f)
      val heroRule = Color.White.copy(alpha = 0.14f)

      Surface(
        shape = RoundedCornerShape(TaskyarRadius.xl),
        color = heroBg,
        border = BorderStroke(if (colors.isDark) 1.dp else 0.dp, heroBorder),
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpacing.md),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          // Greeting + Workspace pill
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                "میز کار $firstName",
                style = MaterialTheme.typography.headlineLarge,
                color = onHero,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                "${delegatedOrders.size.toPersianNumber()} سفارش در ${state.currentWorkspace.label}",
                style = MaterialTheme.typography.bodySmall,
                color = onHeroMuted,
              )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
              onClick = {
                val next =
                  when (state.currentWorkspace) {
                    WorkspaceKind.ALL -> WorkspaceKind.SHOP_MARYAM
                    WorkspaceKind.SHOP_MARYAM -> WorkspaceKind.PERSONAL
                    WorkspaceKind.PERSONAL -> WorkspaceKind.ALL
                  }
                onSelectWorkspace(next)
              },
              shape = RoundedCornerShape(TaskyarRadius.pill),
              color = Color.White.copy(alpha = 0.12f),
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
              modifier = Modifier.height(48.dp).testTag("workspace_switcher"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  Icons.Outlined.Storefront,
                  contentDescription = "تغییر فضای کار",
                  tint = onHero,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  state.currentWorkspace.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = onHero,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                )
              }
            }
          }

          HorizontalDivider(color = heroRule)

          // Live KPI pair inside Hero
          Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(
              modifier =
                Modifier.weight(1f)
                  .clip(RoundedCornerShape(TaskyarRadius.sm))
                  .clickable(onClick = onOpenProfile)
                  .padding(vertical = 4.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text("هزینهٔ تسویه‌شده", style = MaterialTheme.typography.labelSmall, color = onHeroMuted)
              Text(
                totalOutgoingConfirmed.formatShortToman(),
                style = MaterialTheme.typography.headlineSmall,
                color = onHero,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                "در انتظار: ${totalOutgoingPending.formatShortToman(false)}",
                style = MaterialTheme.typography.labelSmall,
                color = onHeroMuted,
                maxLines = 1,
              )
            }
            VerticalDivider(modifier = Modifier.fillMaxHeight().padding(horizontal = 14.dp, vertical = 2.dp), color = heroRule)
            Column(
              modifier =
                Modifier.weight(0.75f)
                  .clip(RoundedCornerShape(TaskyarRadius.sm))
                  .clickable(onClick = onOpenMyTasks)
                  .padding(vertical = 4.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(7.dp)
                      .clip(CircleShape)
                      .background(if (decisionQueue.isNotEmpty()) colors.amberAccent else colors.successAccent)
                )
                Text("تصمیم باز", style = MaterialTheme.typography.labelSmall, color = onHeroMuted)
              }
              Text(
                "${decisionQueue.size.toPersianNumber()} مورد",
                style = MaterialTheme.typography.headlineSmall,
                color = if (decisionQueue.isNotEmpty()) colors.amberAccent else onHero,
                fontWeight = FontWeight.Bold,
              )
              Text(
                "${inProgressOrders.size.toPersianNumber()} در حال اجرا",
                style = MaterialTheme.typography.labelSmall,
                color = onHeroMuted,
              )
            }
          }

          // Primary + Secondary Hero Actions
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            TaskyarPrimaryButton(
              text = "ثبت کار جدید",
              onClick = onDelegateClick,
              icon = Icons.Rounded.Add,
              useDarkSpruce = false,
              height = 48.dp,
              modifier = Modifier.weight(1.25f).testTag("home_delegate_button"),
            )
            Surface(
              onClick = onOpenMyTasks,
              shape = RoundedCornerShape(TaskyarRadius.md),
              color = Color.White.copy(alpha = 0.10f),
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
              modifier = Modifier.weight(0.75f).height(48.dp).testTag("employer_open_orders_button"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 10.dp),
              ) {
                Icon(Icons.Rounded.Assignment, contentDescription = null, tint = onHero, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                  "سفارش‌ها",
                  style = MaterialTheme.typography.labelLarge,
                  color = onHero,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }

    // 3. Horizontal Swipeable Decision Queue Strip
    if (decisionQueue.isNotEmpty()) {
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
                "نیاز به تصمیم تو",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              "${decisionQueue.size.toPersianNumber()} مورد",
              style = MaterialTheme.typography.labelMedium,
              color = colors.amberInk,
              fontWeight = FontWeight.SemiBold,
            )
          }

          LazyRow(
            contentPadding = PaddingValues(horizontal = TaskyarSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(decisionQueue, key = { "decision_${it.id}" }) { taskCase ->
              DecisionTicketCard(taskCase = taskCase, onClick = { onOpenCase(taskCase.id) })
            }
          }
        }
      }
    }

    // 4. Open-Canvas Order Pipeline & Accent-Striped Ledger Rows (no outer box cage)
    item {
      Column(
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SectionHeader(
          title = "خط جریان سفارش‌ها",
          subtitle =
            if (selectedStageKey == "all") "برای فیلتر زنده، روی هر مرحله بزن"
            else "فیلتر فعال — لمس دوباره برای نمایش همه",
          actionLabel = if (selectedStageKey != "all") "همه" else null,
          onAction = if (selectedStageKey != "all") { { selectedStageKey = "all" } } else null,
        )

        OrderPipelineInteractive(
          stages = pipelineStages,
          selectedKey = selectedStageKey,
          onSelectStage = { selectedStageKey = it },
          reducedMotion = reducedMotion,
        )

        AnimatedContent(
          targetState = selectedStageKey to filteredOrders,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "employer_pipeline_list",
        ) { (_, orders) ->
          Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = colors.hairline)
            if (orders.isEmpty()) {
              Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 26.dp, horizontal = 12.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  "سفارشی در این مرحله ثبت نشده است.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.mutedInk,
                )
              }
              HorizontalDivider(color = colors.hairline)
            } else {
              orders.forEach { taskCase ->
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
    }

    // 5. Editorial Numbered Templates Index (directly on canvas)
    item {
      Column(
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpacing.md),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SectionHeader(
          title = "قالب‌های آمادهٔ سفارش",
          subtitle = "بندهای پذیرش و حریم خصوصی از پیش تنظیم شده",
        )
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(color = colors.hairline)
          TaskyarSeedData.templates.forEachIndexed { idx, tpl ->
            TemplateListRow(
              number = (idx + 1).toPersianNumber().padStart(2, '۰'),
              template = tpl,
              onClick = { onStartTemplate(tpl) },
            )
            HorizontalDivider(color = colors.hairline)
          }
        }
      }
    }

    // 6. 2-Column Bento Quick Workspace Tiles (Pilot Lab + Help Guide)
    item {
      Row(
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        EmployerBentoShortcutTile(
          icon = Icons.Outlined.Analytics,
          title = "آزمایشگاه اقتصاد",
          subtitle = "شبیه‌ساز کارمزد و پایلوت ۶ هفته",
          accentColor = colors.tealText,
          containerColor = colors.tealContainer,
          onClick = onOpenPilotLab,
          testTag = "home_pilot_lab_card",
          modifier = Modifier.weight(1f),
        )
        EmployerBentoShortcutTile(
          icon = Icons.AutoMirrored.Rounded.HelpOutline,
          title = "راهنمای تسکی",
          subtitle = "۷ فصل عملی ثبت و تسویه",
          accentColor = MaterialTheme.colorScheme.onSurface,
          containerColor = colors.surfaceAlt,
          onClick = onOpenHelpGuide,
          testTag = "home_open_help_button",
          modifier = Modifier.weight(1f),
        )
      }
    }

    // 7. Quiet Trust Footer
    item {
      Row(
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpacing.md + 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(Icons.Outlined.Shield, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(15.dp))
        Text(
          "حق توقف امن، حداقل دسترسی به نشانی و فایل، و تفکیک پرداخت هر خروجی در همهٔ پرونده‌ها فعال است.",
          style = MaterialTheme.typography.labelSmall,
          color = colors.mutedInk,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun DecisionTicketCard(
  taskCase: TaskCase,
  onClick: () -> Unit,
) {
  val colors = TaskyarColors.current
  val (badgeText, icon) =
    when {
      taskCase.pendingChangeRequest?.status == "pending" ->
        "درخواست تغییر نسخهٔ ${taskCase.pendingChangeRequest.versionTarget.toPersianNumber()}" to Icons.Rounded.SwapHoriz
      taskCase.executionStatus == ExecutionStatus.DELIVERED ->
        "خروجی تحویل شده • آماده تأیید" to Icons.Rounded.CheckCircleOutline
      else ->
        "${taskCase.proposals.size.toPersianNumber()} پیشنهاد جدید آماده مقایسه" to Icons.Rounded.Gavel
    }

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
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(icon, contentDescription = null, tint = colors.amberInk, modifier = Modifier.size(15.dp))
            Text(
              badgeText,
              style = MaterialTheme.typography.labelSmall,
              color = colors.amberInk,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Icon(
            Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "بررسی",
            tint = colors.mutedInk,
            modifier = Modifier.size(15.dp),
          )
        }
        Text(
          taskCase.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            taskCase.mode.label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.mutedInk,
          )
          Text(
            taskCase.grossToman.formatShortToman(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
private fun EmployerBentoShortcutTile(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accentColor: Color,
  containerColor: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(TaskyarRadius.lg),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, colors.hairline),
    modifier = modifier.testTag(testTag),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier.size(38.dp)
            .clip(RoundedCornerShape(TaskyarRadius.sm))
            .background(containerColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
      }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = colors.mutedInk,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
