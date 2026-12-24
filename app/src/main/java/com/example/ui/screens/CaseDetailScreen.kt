package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccountMode
import com.example.model.CaseMessage
import com.example.model.DeliverableSlot
import com.example.model.ExecutionStatus
import com.example.model.PaymentStatus
import com.example.model.Proposal
import com.example.model.TaskCase
import com.example.model.TaskStage
import com.example.model.UserRoleInCase
import com.example.ui.components.ContextualInfoButton
import com.example.ui.components.DonutRatioChart
import com.example.ui.components.ExecutionProgressRail
import com.example.ui.components.MoneySplitBar
import com.example.ui.components.PillTag
import com.example.ui.components.ReadableCenteredContainer
import com.example.ui.components.RiskBadge
import com.example.ui.components.StrategyCallout
import com.example.ui.components.TaskModeBadge
import com.example.ui.components.TaskyarCard
import com.example.ui.components.TaskyarModalDialog
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.components.TaskyarUnderlineTabBar
import com.example.ui.components.ThreeStatusStrip
import com.example.ui.components.TicketPerforationRow
import com.example.ui.components.WaitingStateWorkspace
import com.example.ui.components.modeArtworkRes
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.calculateCommission
import com.example.ui.util.calculateNetTakeHome
import com.example.ui.util.formatShortToman
import com.example.ui.util.formatToman
import com.example.ui.util.toPersianNumber

private val QuickReplies =
  listOf(
    "فایل نمونه آماده است؟",
    "مهلت بررسی چقدر است؟",
    "مبلغ شامل اصلاح است؟",
  )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CaseDetailScreen(
  taskCase: TaskCase,
  accountMode: AccountMode = AccountMode.EMPLOYER,
  onBack: () -> Unit,
  onResolveChangeRequest: (Boolean) -> Unit,
  onResolveIncompleteInput: (String) -> Unit,
  onToggleSlotVerify: (String) -> Unit,
  onToggleSlotDispute: (String) -> Unit,
  onAcceptProposal: (String) -> Unit,
  onWithdrawMyProposal: () -> Unit,
  onAcceptDelivery: () -> Unit,
  onConfirmSettlement: () -> Unit,
  onRequestRevision: (String, String) -> Unit,
  onSubmitDelivery: (String) -> Unit,
  onSendMessage: (String) -> Unit,
  onAddAttachment: (String) -> Unit,
  onReportSafety: (String) -> Unit,
  onCreateLinkedTask: (TaskCase) -> Unit,
  onCopiedMessage: (String) -> Unit,
  onOpenHelpGuide: () -> Unit = {},
  reducedMotion: Boolean = false,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val colors = TaskyarColors.current
  val clipboard = LocalClipboardManager.current
  var selectedTab by remember { mutableIntStateOf(0) }
  var showRevisionDialog by remember { mutableStateOf(false) }
  var showSafetyDialog by remember { mutableStateOf(false) }
  var showDeliveryDialog by remember { mutableStateOf(false) }
  var draftMessage by remember { mutableStateOf("") }

  val hasProposalsTab = taskCase.proposals.isNotEmpty() && taskCase.roleInCase == UserRoleInCase.MARKET_OPEN
  val tabs =
    remember(hasProposalsTab, taskCase.proposals.size, taskCase.messages.size) {
      buildList {
        add("پرونده")
        if (hasProposalsTab) add("پیشنهادها (${taskCase.proposals.size.toPersianNumber()})")
        add("گفت‌وگو (${taskCase.messages.size.toPersianNumber()})")
        add("توافق")
      }
    }
  val safeSelectedTab = selectedTab.coerceAtMost(tabs.lastIndex)
  val currentTabLabel = tabs.getOrElse(safeSelectedTab) { "پرونده" }
  val netToman = calculateNetTakeHome(taskCase.grossToman, taskCase.commissionPercent)
  val commToman = taskCase.grossToman - netToman

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    // 1. Airy Executive Masthead with Tactile Circular Back & Safety Medallions
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
      ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
        Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              onClick = onBack,
              shape = CircleShape,
              color = Color.Transparent,
              modifier = Modifier.size(48.dp).testTag("case_back_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "بازگشت", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                "پرونده • نسخهٔ ${taskCase.agreementVersion.toPersianNumber()} • ${accountMode.shortLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedInk,
                fontWeight = FontWeight.Medium,
              )
              Text(taskCase.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(
              onClick = { showSafetyDialog = true },
              shape = CircleShape,
              color = Color.Transparent,
              modifier = Modifier.size(48.dp).testTag("case_safety_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Shield, contentDescription = "گزارش ایمنی و توقف", tint = colors.coralAccent, modifier = Modifier.size(20.dp))
              }
            }
          }

          Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Box(modifier = Modifier.weight(1f)) {
                ThreeStatusStrip(execution = taskCase.executionStatus, payment = taskCase.paymentStatus, dispute = taskCase.disputeStatus)
              }
              ContextualInfoButton(
                title = "سه وضعیت مستقل پرونده",
                description = "در تسکی اجرا، پرداخت و اختلاف جداگانه ثبت می‌شوند تا یک ابهام مالی باعث توقف کل کار یا مخدوش‌شدن سابقه تحویل نشود.",
                tips =
                  listOf(
                    "اجرا: وضعیت پیشرفت تا پذیرش و بسته‌شدن خروجی.",
                    "پرداخت: وضعیت مالی از قابل تسویه تا واریز تأییدشده.",
                    "اختلاف: بررسی مجزای بندهای مورد اعتراض بدون مسدودکردن بخش‌های سالم.",
                  ),
                onOpenFullGuide = onOpenHelpGuide,
                testTag = "case_status_info_button",
              )
            }
            ExecutionProgressRail(status = taskCase.executionStatus, onDarkBackground = false)
          }

          TaskyarUnderlineTabBar(tabs = tabs, selectedIndex = safeSelectedTab, onSelect = { selectedTab = it })
        }
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = TaskyarSpacing.md, vertical = TaskyarSpacing.md),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      when {
        currentTabLabel.startsWith("پرونده") -> {
          // Dark Receipt-Style Financial Hero Panel
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              val heroBg = if (colors.isDark) colors.surfaceElevated else colors.navyHero
              val onHero = Color.White
              val onHeroMuted = Color.White.copy(alpha = 0.72f)
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                  shape = RoundedCornerShape(TaskyarRadius.xl),
                  color = heroBg,
                  border = if (colors.isDark) BorderStroke(1.dp, colors.cardBorder) else null,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        "${taskCase.mode.label} • ${taskCase.commitmentType.label} • سطح ${taskCase.complexity.code.toPersianNumber()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = onHeroMuted,
                      )
                      RiskBadge(risk = taskCase.risk)
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.Bottom,
                    ) {
                      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("دریافتی خالص مجری", style = MaterialTheme.typography.labelSmall, color = onHeroMuted)
                        Text(netToman.formatShortToman(), style = MaterialTheme.typography.headlineLarge, color = onHero, fontWeight = FontWeight.Bold)
                      }
                      Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("اجرت: ${taskCase.grossToman.formatShortToman(false)}", style = MaterialTheme.typography.labelSmall, color = onHero)
                        Text("کارمزد: ${commToman.formatShortToman(false)} • ${taskCase.deadlineLabel}", style = MaterialTheme.typography.labelSmall, color = onHeroMuted)
                      }
                    }
                    MoneySplitBar(
                      netToman = netToman,
                      commissionToman = commToman,
                      passThroughToman = taskCase.passThroughExpenseToman,
                      showLegend = false,
                      reducedMotion = reducedMotion,
                    )
                    if (taskCase.unsuccessfulVisitFeeToman > 0L || taskCase.passThroughExpenseToman > 0L) {
                      HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (taskCase.unsuccessfulVisitFeeToman > 0L) Text("مراجعه ناموفق: ${taskCase.unsuccessfulVisitFeeToman.formatShortToman()}", style = MaterialTheme.typography.labelSmall, color = colors.amberAccent, fontWeight = FontWeight.SemiBold)
                        if (taskCase.passThroughExpenseToman > 0L) Text("مخارج عبوری: ${taskCase.passThroughExpenseToman.formatShortToman()}", style = MaterialTheme.typography.labelSmall, color = colors.tealGlow, fontWeight = FontWeight.SemiBold)
                      }
                    }
                  }
                }
                Text(
                  taskCase.summaryPublic,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 4.dp),
                )
              }
            }
          }

          // Calm interactive waiting-state workspace when awaiting the other party
          if (taskCase.hasUserSubmittedProposal) {
            item {
              ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
                val chatIdx = tabs.indexOfFirst { it.startsWith("گفت‌وگو") }.coerceAtLeast(0)
                WaitingStateWorkspace(
                  title = "پیشنهاد شما در حال بررسی است",
                  statusSubtitle = "در انتظار تصمیم کارفرما • مبلغ ${(taskCase.userProposalAmountToman ?: taskCase.grossToman).formatShortToman()}",
                  nextStepNote = "پس از بررسی کارفرما، در صورت انتخاب پرونده به بخش «گرفته‌ام» منتقل می‌شود. تا آن زمان می‌توانید سؤال بپرسید یا پیشنهاد را پس بگیرید.",
                  actionNeededByUser = false,
                  primaryActionLabel = "گفت‌وگو / سؤال",
                  onPrimaryAction = { selectedTab = chatIdx },
                  secondaryActionLabel = "پس‌گرفتن پیشنهاد",
                  onSecondaryAction = onWithdrawMyProposal,
                  reducedMotion = reducedMotion,
                )
              }
            }
          } else if (taskCase.roleInCase == UserRoleInCase.REQUESTER && taskCase.executionStatus == ExecutionStatus.OPEN && taskCase.proposals.isEmpty()) {
            item {
              ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
                WaitingStateWorkspace(
                  title = "منتظر پیشنهادهای قابل مقایسه",
                  statusSubtitle = "سفارش در بازار منتشر شده است",
                  nextStepNote = "انجام‌دهنده‌های واجد شرایط بر اساس زمان آزاد و دریافتی خالص پیشنهاد خود را ارسال می‌کنند. می‌توانید خلاصهٔ کار را کپی و به اشتراک بگذارید.",
                  actionNeededByUser = false,
                  primaryActionLabel = "کپی خلاصهٔ سفارش",
                  onPrimaryAction = {
                    val shareText = "${taskCase.title} — ${taskCase.grossToman.formatToman()} • ${taskCase.deadlineLabel}"
                    clipboard.setText(AnnotatedString(shareText))
                    onCopiedMessage("خلاصهٔ سفارش برای اشتراک‌گذاری کپی شد!")
                  },
                  reducedMotion = reducedMotion,
                )
              }
            }
          }

          // Notched Before -> After Change Request Diff Ticket
          taskCase.pendingChangeRequest?.let { cr ->
            if (cr.status == "pending") {
              val newGross = taskCase.grossToman + cr.addedAmountToman
              item {
                ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
                  TaskyarCard(
                    modifier = Modifier.fillMaxWidth().testTag("change_request_card"),
                    containerColor = colors.amberContainer,
                    borderColor = colors.amberAccent,
                    borderWidth = 1.dp,
                    cornerRadius = TaskyarRadius.md,
                  ) {
                    Column {
                      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                          Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = colors.amberInk, modifier = Modifier.size(18.dp))
                          Text("درخواست تغییر به نسخهٔ ${cr.versionTarget.toPersianNumber()}", style = MaterialTheme.typography.titleSmall, color = colors.amberInk, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                          Text(cr.requestedAtLabel, style = MaterialTheme.typography.labelSmall, color = colors.amberInk.copy(alpha = 0.8f))
                        }
                        Text(cr.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                          Surface(shape = RoundedCornerShape(TaskyarRadius.md), color = MaterialTheme.colorScheme.surface, modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                              Text("فعلی (نسخه ${taskCase.agreementVersion.toPersianNumber()})", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                              Text(taskCase.grossToman.formatShortToman(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                          }
                          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = colors.amberInk, modifier = Modifier.size(18.dp))
                          Surface(shape = RoundedCornerShape(TaskyarRadius.md), color = colors.tealContainer, border = BorderStroke(1.2.dp, colors.tealAccent), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                              Text("پیشنهادی (نسخه ${cr.versionTarget.toPersianNumber()})", style = MaterialTheme.typography.labelSmall, color = colors.tealText, fontWeight = FontWeight.Bold)
                              Text("${newGross.formatShortToman()} (+${cr.addedHours.toPersianNumber()} ساعت)", style = MaterialTheme.typography.titleSmall, color = colors.tealText, fontWeight = FontWeight.Bold)
                            }
                          }
                        }
                      }
                      HorizontalDivider(color = colors.amberBorder)
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        TaskyarPrimaryButton(
                          text = "تأیید نسخهٔ ${cr.versionTarget.toPersianNumber()}",
                          onClick = { onResolveChangeRequest(true) },
                          height = 48.dp,
                          modifier = Modifier.weight(1.25f).testTag("accept_v2_button"),
                        )
                        TaskyarSecondaryButton(
                          text = "رد تغییر",
                          onClick = { onResolveChangeRequest(false) },
                          tint = colors.amberInk,
                          borderColor = colors.amberInk.copy(alpha = 0.45f),
                          modifier = Modifier.weight(0.75f),
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          // Incomplete Input resolution
          taskCase.incompleteInput?.let { inc ->
            item {
              ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
                TaskyarCard(modifier = Modifier.fillMaxWidth(), cornerRadius = TaskyarRadius.md) {
                  Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = colors.amberInk, modifier = Modifier.size(20.dp))
                      Text("وضعیت ورودی ناقص", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(inc.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (inc.resolvedChoice == null) {
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TaskyarSecondaryButton(text = "تکمیل ورودی", onClick = { onResolveIncompleteInput("completed") }, modifier = Modifier.weight(1f))
                        TaskyarPrimaryButton(text = "پذیرش علامت‌خورده", onClick = { onResolveIncompleteInput("marked_accept") }, useDarkSpruce = true, height = 48.dp, modifier = Modifier.weight(1f))
                      }
                    } else {
                      PillTag(if (inc.resolvedChoice == "completed") "انتخاب‌شده: تکمیل ورودی" else "انتخاب‌شده: پذیرش بدون حدس داده", colors.tealContainer, colors.tealText, icon = Icons.Rounded.CheckCircle)
                    }
                  }
                }
              }
            }
          }

          // Independent Branch Slots
          if (taskCase.slots.isNotEmpty()) {
            val verifiedCount = taskCase.slots.count { it.isVerified }
            val verifiedSum = taskCase.slots.filter { it.isVerified }.sumOf { it.amountToman }
            val unused = (taskCase.grossToman - taskCase.slots.sumOf { it.amountToman }).coerceAtLeast(0L)
            item {
              ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
                TaskyarCard(modifier = Modifier.fillMaxWidth(), cornerRadius = TaskyarRadius.md) {
                  Column {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                          Icon(Icons.Rounded.Storefront, contentDescription = null, tint = colors.tealText, modifier = Modifier.size(19.dp))
                          Text("خروجی‌های مستقل (تلاش مستند)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        PillTag("${verifiedCount.toPersianNumber()} از ${taskCase.slots.size.toPersianNumber()}", colors.tealContainer, colors.tealText)
                      }
                      Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(colors.hairline)) {
                        Box(modifier = Modifier.fillMaxWidth(verifiedCount.toFloat() / taskCase.slots.size.coerceAtLeast(1)).fillMaxHeight().clip(CircleShape).background(colors.tealAccent))
                      }
                      taskCase.slots.forEachIndexed { idx, slot ->
                        SlotRow(slot = slot, onVerify = { onToggleSlotVerify(slot.id) }, onDispute = { onToggleSlotDispute(slot.id) })
                        if (idx < taskCase.slots.lastIndex) HorizontalDivider(color = colors.hairline)
                      }
                    }
                    HorizontalDivider(color = colors.hairline)
                    Row(modifier = Modifier.fillMaxWidth().background(colors.surfaceAlt).padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text("جمع تأییدشده: ${verifiedSum.formatToman()}", style = MaterialTheme.typography.labelLarge, color = colors.tealText, fontWeight = FontWeight.Bold)
                      Text("مانده: ${unused.formatShortToman()}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                    }
                  }
                }
              }
            }
          }

          // Hybrid 3-Stage Vertical Connected Pipeline
          if (taskCase.stages.isNotEmpty()) {
            item {
              ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("زنجیرهٔ سه‌مرحله‌ای", style = MaterialTheme.typography.headlineSmall)
                    PillTag("سه نفر، سه پرداخت", colors.tealContainer, colors.tealText)
                  }
                  taskCase.stages.forEachIndexed { idx, stage ->
                    StageTimelineRow(stage = stage, isFirst = idx == 0, isLast = idx == taskCase.stages.lastIndex)
                  }
                  TaskyarPrimaryButton(
                    text = "با این خروجی یک کار تازه بساز",
                    onClick = { onCreateLinkedTask(taskCase) },
                    icon = Icons.Rounded.AddLink,
                    modifier = Modifier.fillMaxWidth().testTag("create_linked_task_button"),
                  )
                }
              }
            }
          }

          // Open-Canvas Attachments Shelf
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = colors.hairline)
                Column(modifier = Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("پیوست‌ها و مدارک (${taskCase.attachments.size.toPersianNumber()})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { onAddAttachment("مدرک_تحویل_${(taskCase.attachments.size + 1).toPersianNumber()}.pdf") }, modifier = Modifier.height(48.dp)) {
                      Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("افزودن فایل", fontWeight = FontWeight.Bold)
                    }
                  }
                  if (taskCase.attachments.isEmpty()) {
                    Text("هنوز فایلی ضمیمه نشده است.", style = MaterialTheme.typography.bodySmall, color = colors.mutedInk)
                  } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      taskCase.attachments.forEach { file ->
                        PillTag(file, colors.blueContainer, colors.blueInfo, icon = Icons.Rounded.AttachFile)
                      }
                    }
                  }
                }
                HorizontalDivider(color = colors.hairline)
              }
            }
          }

          taskCase.hasSafetyNote?.let { note ->
            item { ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) { StrategyCallout("مرز ایمنی و حریم خصوصی", note, isAmber = true) } }
          }

          taskCase.deliveryNote?.let { del ->
            item { ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) { StrategyCallout("یادداشت تحویل مجری (${taskCase.assignedDoerName ?: "مجری"})", del) } }
          }

          // Requester Trust Strip
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Surface(shape = RoundedCornerShape(TaskyarRadius.md), color = colors.surfaceAlt, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = colors.tealText, modifier = Modifier.padding(top = 2.dp).size(19.dp))
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${taskCase.requesterTrust.displayName} • ${taskCase.requesterTrust.tier.label}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(taskCase.requesterTrust.decisionMakerLabel, style = MaterialTheme.typography.labelSmall, color = colors.tealText)
                    Text(taskCase.requesterTrust.recentSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            }
          }
        }

        currentTabLabel.startsWith("پیشنهادها") -> {
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              StrategyCallout("مقایسهٔ پیشنهادها بر اساس خوش‌قولی و مهارت", "هر پیشنهاد زمان، مبلغ و سابقهٔ مرتبط را نشان می‌دهد.")
            }
          }
          items(taskCase.proposals, key = { it.id }) { prop ->
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              ProposalComparisonCard(
                proposal = prop,
                baseGrossToman = taskCase.grossToman,
                onSelect = { onAcceptProposal(prop.id) },
              )
            }
          }
        }

        currentTabLabel.startsWith("گفت‌وگو") -> {
          if (taskCase.messages.isEmpty()) {
            item {
              ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(colors.surfaceAlt), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(28.dp))
                  }
                  Text("هنوز پیامی ثبت نشده است", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  Text("از پرسش‌های آماده پایین استفاده کن یا پیامت را بنویس.", style = MaterialTheme.typography.bodySmall, color = colors.mutedInk)
                }
              }
            }
          } else {
            items(taskCase.messages, key = { it.id }) { msg ->
              ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
                MessageBubble(message = msg)
              }
            }
          }
        }

        else -> {
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("بندهای توافق نسخهٔ ${taskCase.agreementVersion.toPersianNumber()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TaskyarSecondaryButton(
                  text = "کپی متن",
                  icon = Icons.Rounded.ContentCopy,
                  onClick = {
                    val txt = buildString {
                      appendLine("قرارداد تسکی — ${taskCase.title} (نسخه ${taskCase.agreementVersion})")
                      appendLine("مبلغ: ${taskCase.grossToman.formatToman()} | مهلت: ${taskCase.deadlineLabel}")
                      taskCase.agreementClauses.forEach { appendLine("• ${it.title}: ${it.detail}") }
                    }
                    clipboard.setText(AnnotatedString(txt))
                    onCopiedMessage("متن سادهٔ توافق کپی شد!")
                  },
                )
              }
            }
          }
          // Editorial Numbered Clauses directly on canvas
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = colors.hairline)
                taskCase.agreementClauses.forEachIndexed { idx, clause ->
                  Row(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                    Text(
                      (idx + 1).toPersianNumber().padStart(2, '۰'),
                      style = MaterialTheme.typography.titleSmall,
                      color = colors.tealText,
                      fontWeight = FontWeight.Bold,
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                      Text(clause.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      Text(clause.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                  }
                  HorizontalDivider(color = colors.hairline)
                }
              }
            }
          }
          item {
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(18.dp))
                Text("تاریخچهٔ نسخه‌ها و تصمیم‌ها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              }
            }
          }
          itemsIndexed(taskCase.versionHistory) { idx, hist ->
            val isLatest = idx == taskCase.versionHistory.lastIndex
            ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
              Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(16.dp).fillMaxHeight()) {
                  Box(
                    modifier = Modifier.width(2.dp).height(6.dp).background(if (idx == 0) Color.Transparent else colors.hairline)
                  )
                  Box(
                    modifier = Modifier.size(if (isLatest) 11.dp else 8.dp).clip(CircleShape).background(if (isLatest) colors.tealAccent else colors.cardBorder)
                  )
                  Box(
                    modifier = Modifier.width(2.dp).weight(1f).background(if (isLatest) Color.Transparent else colors.hairline)
                  )
                }
                Text(
                  hist,
                  style = MaterialTheme.typography.bodySmall,
                  color = if (isLatest) MaterialTheme.colorScheme.onSurface else colors.mutedInk,
                  fontWeight = if (isLatest) FontWeight.SemiBold else FontWeight.Normal,
                  modifier = Modifier.padding(bottom = if (isLatest) 0.dp else 12.dp),
                )
              }
            }
          }
        }
      }
      item { Spacer(Modifier.height(10.dp)) }
    }

    // Bottom Messenger Composer / Action Bar
    if (currentTabLabel.startsWith("گفت‌وگو")) {
      Surface(color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, colors.hairline), modifier = Modifier.fillMaxWidth()) {
        ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
          Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              QuickReplies.forEach { reply ->
                Surface(
                  onClick = { onSendMessage(reply) },
                  shape = RoundedCornerShape(TaskyarRadius.pill),
                  color = colors.tealContainer,
                  border = BorderStroke(0.8.dp, colors.tealBorder),
                  modifier = Modifier.height(48.dp),
                ) {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 13.dp)) {
                    Text(reply, style = MaterialTheme.typography.labelSmall, color = colors.tealText, fontWeight = FontWeight.SemiBold)
                  }
                }
              }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              TaskyarTextField(
                value = draftMessage,
                onValueChange = { draftMessage = it },
                placeholder = "پیام یا سؤال خود را بنویس...",
                cornerRadius = TaskyarRadius.pill,
                modifier = Modifier.weight(1f),
              )
              Surface(
                onClick = {
                  if (draftMessage.isNotBlank()) {
                    onSendMessage(draftMessage)
                    draftMessage = ""
                  }
                },
                shape = CircleShape,
                color = if (draftMessage.isNotBlank()) colors.tealAccent else colors.surfaceAlt,
                modifier = Modifier.size(48.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "ارسال پیام", tint = if (draftMessage.isNotBlank()) (if (colors.isDark) colors.navyHeroDeep else Color.White) else colors.mutedInk, modifier = Modifier.size(20.dp))
                }
              }
            }
          }
        }
      }
    } else if (taskCase.roleInCase != UserRoleInCase.MARKET_OPEN || taskCase.hasUserSubmittedProposal) {
      Surface(color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, colors.hairline), modifier = Modifier.fillMaxWidth()) {
        ReadableCenteredContainer(maxWidth = TaskyarSize.maxDetailWidth) {
          Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
              taskCase.hasUserSubmittedProposal -> {
                TaskyarSecondaryButton(text = "لغو پیشنهاد من", onClick = onWithdrawMyProposal, tint = colors.coralAccent, borderColor = colors.coralBorder, modifier = Modifier.weight(1f))
              }
              taskCase.executionStatus == ExecutionStatus.DELIVERED && taskCase.roleInCase == UserRoleInCase.REQUESTER -> {
                TaskyarPrimaryButton(text = "پذیرش تحویل", onClick = onAcceptDelivery, icon = Icons.Rounded.CheckCircle, modifier = Modifier.weight(1.2f).testTag("accept_delivery_button"))
                TaskyarSecondaryButton(text = "ایراد مطابق بند", onClick = { showRevisionDialog = true }, modifier = Modifier.weight(0.9f))
              }
              taskCase.executionStatus == ExecutionStatus.ACCEPTED || taskCase.paymentStatus == PaymentStatus.PAYABLE -> {
                TaskyarPrimaryButton(text = "تأیید واریز و بستن پرونده", onClick = onConfirmSettlement, useDarkSpruce = true, modifier = Modifier.weight(1f))
              }
              taskCase.executionStatus == ExecutionStatus.IN_PROGRESS && taskCase.roleInCase == UserRoleInCase.DOER -> {
                TaskyarPrimaryButton(text = "ثبت تحویل خروجی", onClick = { showDeliveryDialog = true }, modifier = Modifier.weight(1f))
              }
              else -> {
                TaskyarSecondaryButton(text = "ثبت کار مرتبط بعدی", onClick = { onCreateLinkedTask(taskCase) }, modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
    }
  }

  if (showRevisionDialog) {
    var selectedClause by remember { mutableStateOf(taskCase.agreementClauses.firstOrNull()?.title ?: "معیار پذیرش") }
    var note by remember { mutableStateOf("") }
    TaskyarModalDialog(
      title = "ثبت ایراد مطابق بند توافق",
      onDismiss = { showRevisionDialog = false },
      icon = Icons.Rounded.Gavel,
      iconTint = colors.amberInk,
      iconBg = colors.amberContainer,
      content = {
        Text("به‌جای «خوشم نیامد»، مشخص کن کدام بند توافق رعایت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        taskCase.agreementClauses.take(3).forEach { c ->
          val sel = selectedClause == c.title
          Surface(
            onClick = { selectedClause = c.title },
            shape = RoundedCornerShape(TaskyarRadius.md),
            color = if (sel) colors.tealContainer else colors.surfaceAlt,
            border = BorderStroke(if (sel) 1.6.dp else 1.dp, if (sel) colors.tealAccent else colors.hairline),
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
              Text(c.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge, color = if (sel) colors.tealText else MaterialTheme.colorScheme.onSurface, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium)
              if (sel) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.tealText, modifier = Modifier.size(18.dp))
            }
          }
        }
        TaskyarTextField(value = note, onValueChange = { note = it }, label = "شرح دقیق نقص", singleLine = false, minLines = 2, maxLines = 3)
      },
      actions = {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TaskyarSecondaryButton(text = "انصراف", onClick = { showRevisionDialog = false }, modifier = Modifier.weight(0.75f))
          TaskyarPrimaryButton(text = "ثبت اصلاح", onClick = { onRequestRevision(selectedClause, note.ifBlank { "عدم تطابق با معیار پذیرش" }); showRevisionDialog = false }, height = 48.dp, modifier = Modifier.weight(1.25f))
        }
      },
    )
  }

  if (showDeliveryDialog) {
    var note by remember { mutableStateOf("") }
    TaskyarModalDialog(
      title = "ثبت تحویل خروجی",
      onDismiss = { showDeliveryDialog = false },
      icon = Icons.Rounded.CheckCircle,
      content = {
        TaskyarTextField(value = note, onValueChange = { note = it }, label = "توضیح خروجی و موارد ابهام", singleLine = false, minLines = 3, maxLines = 4)
      },
      actions = {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TaskyarSecondaryButton(text = "انصراف", onClick = { showDeliveryDialog = false }, modifier = Modifier.weight(0.75f))
          TaskyarPrimaryButton(text = "ارسال تحویل", onClick = { onSubmitDelivery(note); showDeliveryDialog = false }, height = 48.dp, modifier = Modifier.weight(1.25f))
        }
      },
    )
  }

  if (showSafetyDialog) {
    var reason by remember { mutableStateOf("") }
    TaskyarModalDialog(
      title = "توقف ایمنی و گزارش محرمانه",
      onDismiss = { showSafetyDialog = false },
      icon = Icons.Rounded.ReportProblem,
      iconTint = colors.coralAccent,
      iconBg = colors.coralContainer,
      content = {
        Text("خروج از موقعیت ناامن، قطع ارتباط مستقیم و ارجاع فوری به پشتیبانی، پیش از امتیازدهی قرار می‌گیرند.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TaskyarTextField(value = reason, onValueChange = { reason = it }, label = "شرح کوتاه وضعیت (محرمانه)", singleLine = false, minLines = 3, maxLines = 4)
      },
      actions = {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TaskyarSecondaryButton(text = "بستن", onClick = { showSafetyDialog = false }, modifier = Modifier.weight(0.75f))
          Surface(
            onClick = { onReportSafety(reason.ifBlank { "درخواست توقف ایمنی" }); showSafetyDialog = false },
            shape = RoundedCornerShape(TaskyarRadius.pill),
            color = colors.coralAccent,
            modifier = Modifier.weight(1.25f).height(48.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text("توقف امن", style = MaterialTheme.typography.labelLarge, color = if (colors.isDark) colors.navyHeroDeep else Color.White, fontWeight = FontWeight.Bold)
            }
          }
        }
      },
    )
  }
}

@Composable
private fun MessageBubble(message: CaseMessage) {
  val colors = TaskyarColors.current
  val bubbleShape =
    if (message.isFromMe) RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomEnd = 18.dp, bottomStart = 18.dp)
    else RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp)
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (message.isFromMe) Arrangement.Start else Arrangement.End,
    verticalAlignment = Alignment.Bottom,
  ) {
    if (!message.isFromMe) {
      Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(colors.blueContainer), contentAlignment = Alignment.Center) {
        Text(message.senderName.take(1), style = MaterialTheme.typography.labelSmall, color = colors.blueInfo, fontWeight = FontWeight.Bold)
      }
      Spacer(Modifier.width(6.dp))
    }
    Surface(
      shape = bubbleShape,
      color = if (message.isFromMe) colors.navyHero else MaterialTheme.colorScheme.surface,
      border = if (message.isFromMe) null else BorderStroke(1.dp, colors.hairline),
      modifier = Modifier.fillMaxWidth(0.8f),
    ) {
      Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text(message.senderName, style = MaterialTheme.typography.labelSmall, color = if (message.isFromMe) colors.tealGlow else colors.blueInfo, fontWeight = FontWeight.Bold)
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(message.timeLabel, style = MaterialTheme.typography.labelSmall, color = if (message.isFromMe) Color.White.copy(alpha = 0.6f) else colors.mutedInk)
            if (message.isFromMe) Icon(Icons.Rounded.DoneAll, contentDescription = null, tint = colors.tealGlow, modifier = Modifier.size(13.dp))
          }
        }
        Text(message.text, style = MaterialTheme.typography.bodySmall, color = if (message.isFromMe) Color.White else MaterialTheme.colorScheme.onSurface)
      }
    }
  }
}

@Composable
private fun SlotRow(slot: DeliverableSlot, onVerify: () -> Unit, onDispute: () -> Unit) {
  val colors = TaskyarColors.current
  val (label, bg, ink) =
    when (slot.outcome) {
      "found" -> Triple("کالا دارد", colors.successContainer, colors.successText)
      "not_found" -> Triple("ناموجود (معتبر)", colors.blueContainer, colors.blueInfo)
      "closed" -> Triple("تعطیل / مراجعهٔ ناموفق", colors.amberContainer, colors.amberInk)
      else -> Triple("در حال بررسی", colors.surfaceAlt, MaterialTheme.colorScheme.onSurfaceVariant)
    }
  Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Text(slot.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
      Text(slot.amountToman.formatShortToman(), style = MaterialTheme.typography.labelLarge, color = colors.tealText, fontWeight = FontWeight.Bold)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
      PillTag(label, bg, ink)
      if (slot.isVerified) PillTag("تأیید‌شده", colors.successAccent, if (colors.isDark) colors.navyHeroDeep else Color.White, icon = Icons.Rounded.Check)
      if (slot.isDisputed) PillTag("اختلاف", colors.coralAccent, if (colors.isDark) colors.navyHeroDeep else Color.White)
    }
    Text(slot.evidenceLabel, style = MaterialTheme.typography.bodySmall, color = colors.mutedInk)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      TaskyarSecondaryButton(
        text = if (slot.isVerified) "تأیید‌شده ✓" else "تأیید شعبه",
        onClick = onVerify,
        tint = if (slot.isVerified) colors.successText else MaterialTheme.colorScheme.onSurface,
        borderColor = if (slot.isVerified) colors.successAccent else colors.cardBorder,
      )
      TextButton(onClick = onDispute, modifier = Modifier.height(48.dp)) {
        Text(if (slot.isDisputed) "لغو اختلاف" else "اختلاف جداگانه", style = MaterialTheme.typography.labelSmall, color = colors.coralAccent, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun StageTimelineRow(stage: TaskStage, isFirst: Boolean, isLast: Boolean) {
  val colors = TaskyarColors.current
  val net = calculateNetTakeHome(stage.grossToman, 12)
  val comm = calculateCommission(stage.grossToman, 12)
  val isDone = stage.executionStatus == ExecutionStatus.ACCEPTED || stage.executionStatus == ExecutionStatus.CLOSED

  Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(28.dp).fillMaxHeight()) {
      Box(modifier = Modifier.width(2.5.dp).height(14.dp).background(if (isFirst) Color.Transparent else if (isDone) colors.successAccent else colors.cardBorder))
      Box(
        modifier =
          Modifier.size(28.dp)
            .clip(CircleShape)
            .background(if (isDone) colors.successAccent else if (colors.isDark) colors.blueInfo else colors.navyHero),
        contentAlignment = Alignment.Center,
      ) {
        if (isDone) Icon(Icons.Rounded.Check, contentDescription = null, tint = if (colors.isDark) colors.navyHeroDeep else Color.White, modifier = Modifier.size(15.dp))
        else Text(stage.stepNumber.toPersianNumber(), style = MaterialTheme.typography.labelSmall, color = if (colors.isDark) colors.navyHeroDeep else Color.White, fontWeight = FontWeight.Bold)
      }
      Box(modifier = Modifier.width(2.5.dp).weight(1f).background(if (isLast) Color.Transparent else if (isDone) colors.successAccent else colors.cardBorder))
    }

    TaskyarCard(modifier = Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 4.dp), cornerRadius = TaskyarRadius.md) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          Text(stage.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text("خالص ${net.formatShortToman()}", style = MaterialTheme.typography.labelLarge, color = colors.tealText, fontWeight = FontWeight.Bold)
        }
        MoneySplitBar(netToman = net, commissionToman = comm)
        Text("مسئول: ${stage.assigneeName} • شرط شروع: ${stage.startCondition}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          PillTag("اجرا: ${stage.executionStatus.label}", if (isDone) colors.successContainer else colors.surfaceAlt, if (isDone) colors.successText else MaterialTheme.colorScheme.onSurfaceVariant)
          PillTag("پول: ${stage.paymentStatus.label}", if (stage.paymentStatus == PaymentStatus.CONFIRMED) colors.successContainer else colors.amberContainer, if (stage.paymentStatus == PaymentStatus.CONFIRMED) colors.successText else colors.amberInk)
        }
      }
    }
  }
}

@Composable
private fun ProposalComparisonCard(
  proposal: Proposal,
  baseGrossToman: Long,
  onSelect: () -> Unit,
) {
  val colors = TaskyarColors.current
  val delta = proposal.bidToman - baseGrossToman
  val deltaLabel =
    when {
      delta == 0L -> "مطابق مبلغ پایه"
      delta > 0L -> "+${delta.formatShortToman(false)} بالاتر"
      else -> "−${(-delta).formatShortToman(false)} کمتر"
    }
  val deltaColor =
    when {
      delta < 0L -> colors.successText
      delta > 0L -> colors.amberInk
      else -> colors.mutedInk
    }

  Surface(
    shape = RoundedCornerShape(TaskyarRadius.md),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(if (proposal.isAccepted) 1.5.dp else 1.dp, if (proposal.isAccepted) colors.tealAccent else colors.hairline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
      Box(
        modifier =
          Modifier.width(4.dp)
            .fillMaxHeight()
            .background(if (proposal.isAccepted) colors.tealAccent else if (proposal.isNewcomerSlot) colors.amberAccent else colors.hairline)
      )
      Column(modifier = Modifier.weight(1f).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(colors.tealContainer), contentAlignment = Alignment.Center) {
              Text(proposal.doerName.take(1), style = MaterialTheme.typography.titleSmall, color = colors.tealText, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(proposal.doerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                if (proposal.isNewcomerSlot) PillTag("تازه‌وارد", colors.amberContainer, colors.amberInk)
              }
              Text("${proposal.skillTitle} • سطح ${proposal.skillLevel.code.toPersianNumber()} • ${proposal.deliveryEta}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
            }
          }
          Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(proposal.bidToman.formatShortToman(), style = MaterialTheme.typography.titleSmall, color = colors.tealText, fontWeight = FontWeight.Bold)
            Text(deltaLabel, style = MaterialTheme.typography.labelSmall, color = deltaColor, fontWeight = FontWeight.Medium)
          }
        }
        Text(proposal.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TaskyarPrimaryButton(
          text = if (proposal.isAccepted) "انتخاب شده ✓" else "انتخاب این پیشنهاد",
          onClick = onSelect,
          enabled = !proposal.isAccepted,
          useDarkSpruce = true,
          height = 48.dp,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}
