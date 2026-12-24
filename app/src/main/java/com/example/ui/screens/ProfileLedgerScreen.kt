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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.model.AccountMode
import com.example.model.LedgerEntry
import com.example.model.PaymentStatus
import com.example.model.WorkspaceKind
import com.example.ui.components.AccountModeSwitcher
import com.example.ui.components.ContextualInfoButton
import com.example.ui.components.FloatingDockBottomInset
import com.example.ui.components.MoneySplitBar
import com.example.ui.components.PillTag
import com.example.ui.components.StrategyCallout
import com.example.ui.components.TaskyarPrecisionSlider
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarThemeSwitch
import com.example.ui.components.TaskyarUnderlineTabBar
import com.example.ui.components.VerticalMetricBarChart
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.formatShortToman
import com.example.ui.util.toPersianNumber
import com.example.viewmodel.TaskyarUiState

private val EmployerProfileTabs = listOf("حساب", "هزینه‌ها", "اعتبار")
private val EmployeeProfileTabs = listOf("حساب", "درآمد", "مهارت‌ها")

/**
 * Profile, Financial Ledger & Trust Workspace:
 * Dark identity hero + split KPI tiles -> 2x2 Metadata Bento + sunken actions (Tab 0) |
 * Chart Studio + elevated Hourly Net Calculator + open hairline ledger (Tab 1) |
 * Featured Trust Certificate + 5-segment Skill Mastery Matrix (Tab 2).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileLedgerScreen(
  state: TaskyarUiState,
  onToggleTheme: () -> Unit,
  onSwitchAccountMode: (AccountMode) -> Unit,
  onOpenSettings: () -> Unit,
  onOpenPilotLab: () -> Unit,
  onOpenCase: (String) -> Unit,
  onGoCreate: () -> Unit,
  onGoMarket: () -> Unit,
  onUpdateProfile: (
    displayName: String,
    roleTagline: String,
    cityZone: String,
    email: String,
    bio: String,
    hourlyFloorK: Int,
    freeUntilHourDefault: Int,
    defaultWorkspace: WorkspaceKind,
  ) -> Unit,
  onAddSkill: (String) -> Unit,
  onRemoveSkill: (String) -> Unit,
  onUpdateCalc: (wageK: Float?, hours: Float?, personalCostK: Float?, extraRevHours: Float?) -> Unit,
  onSignInDemo: () -> Unit,
  onOpenHelpGuide: () -> Unit = {},
  hasFloatingDock: Boolean = true,
  modifier: Modifier = Modifier,
) {
  if (state.isSignedOutDemo) {
    SignedOutDemoView(
      profile = state.userProfile,
      onSignInDemo = onSignInDemo,
      modifier = modifier,
    )
    return
  }

  val colors = TaskyarColors.current
  val profile = state.userProfile
  val isEmployer = state.accountMode == AccountMode.EMPLOYER
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var showEditDialog by remember { mutableStateOf(false) }
  var showAddSkillDialog by remember { mutableStateOf(false) }

  val ledgerSummary =
    remember(state.ledger) {
      val incomingConfirmed =
        state.ledger.filter { it.isIncoming && it.paymentStatus == PaymentStatus.CONFIRMED }
          .sumOf { (it.grossToman - it.commissionToman) + it.passThroughToman }
      val incomingPayable =
        state.ledger.filter { it.isIncoming && it.paymentStatus == PaymentStatus.PAYABLE }
          .sumOf { it.grossToman - it.commissionToman }
      val outgoingConfirmed =
        state.ledger.filter { !it.isIncoming && it.paymentStatus == PaymentStatus.CONFIRMED }
          .sumOf { it.grossToman }
      val outgoingPending =
        state.ledger.filter { !it.isIncoming && it.paymentStatus != PaymentStatus.CONFIRMED }
          .sumOf { it.grossToman }
      listOf(incomingConfirmed, incomingPayable, outgoingConfirmed, outgoingPending)
    }
  val incomingNetConfirmed = ledgerSummary[0]
  val payablePending = ledgerSummary[1]
  val outgoingPaid = ledgerSummary[2]
  val outgoingPending = ledgerSummary[3]

  val grossK = state.calcWageK
  val commK = grossK * 0.12f
  val netK = (grossK - commK - state.calcPersonalCostK).coerceAtLeast(0f)
  val totalHours = (state.calcHours + state.calcExtraRevisionHours).coerceAtLeast(0.5f)
  val netPerHourK = netK / totalHours

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding =
      PaddingValues(
        top = TaskyarSpacing.sm,
        bottom = if (hasFloatingDock) FloatingDockBottomInset + 20.dp else 32.dp,
        start = TaskyarSpacing.md,
        end = TaskyarSpacing.md,
      ),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // 1. Calm Profile Header
    item(key = "masthead") {
      Row(
        modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          if (isEmployer) "حساب کارفرما" else "درآمد و مهارت",
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .clickable { showEditDialog = true }
                .testTag("profile_edit_button"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Outlined.Edit, contentDescription = "ویرایش پروفایل", tint = colors.tealText, modifier = Modifier.size(20.dp))
          }
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenSettings)
                .testTag("profile_open_settings"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Outlined.Settings, contentDescription = "تنظیمات", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(21.dp))
          }
        }
      }
    }

    // 2. Dark Architectural Identity Hero + Integrated Role Switcher
    item(key = "identity_card") {
      val heroBg = if (colors.isDark) colors.surfaceElevated else colors.navyHero
      val onHero = Color.White
      val onHeroMuted = Color.White.copy(alpha = 0.72f)
      val heroRule = Color.White.copy(alpha = 0.14f)

      Column(
        modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(TaskyarRadius.xl),
          color = heroBg,
          border = if (colors.isDark) BorderStroke(1.dp, colors.cardBorder) else null,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(58.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  profile.avatarInitial,
                  style = MaterialTheme.typography.headlineMedium,
                  color = onHero,
                  fontWeight = FontWeight.Bold,
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(
                    profile.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = onHero,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (profile.verifiedIdentityBadge) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = "حساب آزمایشی تأییدشده", tint = colors.tealGlow, modifier = Modifier.size(17.dp))
                  }
                }
                Text(
                  profile.roleTagline,
                  style = MaterialTheme.typography.labelSmall,
                  color = onHeroMuted,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  "${profile.memberSinceLabel} • ${profile.completedDealsCount.toPersianNumber()} معامله موفق",
                  style = MaterialTheme.typography.labelSmall,
                  color = onHeroMuted,
                )
              }
            }

            HorizontalDivider(color = heroRule)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("حالت فعال حساب", style = MaterialTheme.typography.labelSmall, color = onHeroMuted)
                ContextualInfoButton(
                  title = "حساب دونقشی (کارفرما / انجام‌دهنده)",
                  description = "با یک حساب می‌توانی هم کار بسپاری و هم از انجام کار دیگران درآمد داشته باشی. این کلید تمرکز فعلی برنامه را عوض می‌کند.",
                  tips =
                    listOf(
                      "در نمای کارفرما، تمرکز روی ثبت کار جدید، هزینه‌ها و بررسی تحویل است.",
                      "در نمای انجام‌دهنده، تمرکز روی بازار کار، خالص ساعتی و دریافتی تسویه‌شده است.",
                    ),
                  onOpenFullGuide = onOpenHelpGuide,
                  testTag = "profile_role_info_button",
                )
              }
              AccountModeSwitcher(
                activeMode = state.accountMode,
                onSelectMode = onSwitchAccountMode,
                compact = true,
                onDarkSurface = true,
              )
            }
          }
        }

        // Split 2-Column Financial KPI Strip
        AnimatedContent(
          targetState = isEmployer,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "profile_kpi_swap",
        ) { employer ->
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
              onClick = { selectedTab = 1 },
              shape = RoundedCornerShape(TaskyarRadius.md),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, colors.tealBorder),
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  if (employer) "پرداخت‌شده" else "خالص تسویه‌شده",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.mutedInk,
                )
                Text(
                  (if (employer) outgoingPaid else incomingNetConfirmed).formatShortToman(),
                  style = MaterialTheme.typography.titleLarge,
                  color = colors.tealText,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }
            }
            Surface(
              onClick = { selectedTab = 1 },
              shape = RoundedCornerShape(TaskyarRadius.md),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, colors.hairline),
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  if (employer) "در انتظار پرداخت" else "قابل تسویه",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.mutedInk,
                )
                Text(
                  (if (employer) outgoingPending else payablePending).formatShortToman(),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }

    // 3. Role-Specific Underline Tabs
    item(key = "profile_tabs") {
      Box(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
        TaskyarUnderlineTabBar(
          tabs = if (isEmployer) EmployerProfileTabs else EmployeeProfileTabs,
          selectedIndex = selectedTab,
          onSelect = { selectedTab = it },
        )
      }
    }

    when (selectedTab) {
      // TAB 0 — OVERVIEW & ACCOUNT ACTIONS
      0 -> {
        item(key = "overview_info") {
          Column(
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("مشخصات و ترجیحات کار", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Box(
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(TaskyarRadius.sm))
                    .clickable { showEditDialog = true }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text("ویرایش", style = MaterialTheme.typography.labelMedium, color = colors.tealText, fontWeight = FontWeight.SemiBold)
              }
            }

            if (profile.bio.isNotBlank()) {
              Text(
                profile.bio,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 2.dp),
              )
            }

            // 2×2 Personal Metadata Bento Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetadataBentoTile(Icons.Outlined.LocationOn, "محدوده فعالیت", profile.cityZone, Modifier.weight(1f))
                MetadataBentoTile(Icons.Outlined.Storefront, "فضای کار پیش‌فرض", profile.defaultWorkspace.label, Modifier.weight(1f))
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetadataBentoTile(Icons.Outlined.Tune, "کف ساعتی", "${profile.hourlyFloorK.toPersianNumber()} ه‍/س", Modifier.weight(1f))
                MetadataBentoTile(Icons.Outlined.Schedule, "آزاد تا ساعت", "${profile.freeUntilHourDefault.toPersianNumber()}:۰۰", Modifier.weight(1f))
              }
            }

            if (state.appSettings.privacyLimitPublicProfile) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.amberInk, modifier = Modifier.size(16.dp))
                Text("حریم خصوصی فعال است: جزئیات کامل فقط پس از ارسال پیشنهاد نمایش داده می‌شوند.", style = MaterialTheme.typography.labelSmall, color = colors.amberInk)
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("مهارت‌های ثبت‌شده (${profile.skills.size.toPersianNumber()})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Box(
                  modifier =
                    Modifier.height(48.dp)
                      .clip(RoundedCornerShape(TaskyarRadius.sm))
                      .clickable { showAddSkillDialog = true }
                      .padding(horizontal = 10.dp)
                      .testTag("profile_add_skill_button"),
                  contentAlignment = Alignment.Center,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.tealText, modifier = Modifier.size(16.dp))
                    Text("افزودن", style = MaterialTheme.typography.labelMedium, color = colors.tealText, fontWeight = FontWeight.SemiBold)
                  }
                }
              }

              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                profile.skills.forEach { skill ->
                  Surface(
                    shape = RoundedCornerShape(TaskyarRadius.pill),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier.height(48.dp).clickable { onRemoveSkill(skill) },
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(skill, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                      Icon(Icons.Rounded.Close, contentDescription = "حذف مهارت $skill", tint = colors.mutedInk, modifier = Modifier.size(14.dp))
                    }
                  }
                }
              }
            }
          }
        }

        // Sunken Tonal Action Group
        item(key = "overview_actions_group") {
          Surface(
            shape = RoundedCornerShape(TaskyarRadius.lg),
            color = colors.surfaceAlt,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
          ) {
            Column {
              ProfileActionRow(
                icon = Icons.Rounded.Settings,
                title = "تنظیمات و حریم خصوصی",
                subtitle = "${state.appSettings.activeNotificationCount.toPersianNumber()} اعلان • ${state.appSettings.activePrivacyCount.toPersianNumber()} محافظت فعال",
                onClick = onOpenSettings,
                testTag = "profile_settings_card",
              )
              HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 46.dp))
              ProfileActionRow(
                icon = Icons.Rounded.Analytics,
                title = "آزمایشگاه پایلوت و اقتصاد",
                subtitle = "شبیه‌ساز کارمزد، برنامه ۶ هفته‌ای و متن توافق",
                onClick = onOpenPilotLab,
                testTag = "profile_open_pilot_lab",
              )
              HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 46.dp))
              ProfileActionRow(
                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                title = "راهنمای کامل تسکی",
                subtitle = "آموزش گام‌به‌گام، حساب دونقشی و پرسش‌های رایج",
                onClick = onOpenHelpGuide,
                testTag = "profile_open_help",
              )
              HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 46.dp))
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable(onClick = onToggleTheme)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                  Text("پوستهٔ روز و شب", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                  Text(if (state.isDarkTheme) "شب (سرمه‌ای گرافیتی)" else "روز (کاغذ خنک)", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                }
                TaskyarThemeSwitch(isDark = state.isDarkTheme, onToggle = onToggleTheme)
              }
            }
          }
        }

        item(key = "overview_cta") {
          Box(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
            TaskyarPrimaryButton(
              text = if (isEmployer) "سپردن کار جدید در نقش کارفرما" else "کشف فرصت‌های بازار کار",
              onClick = if (isEmployer) onGoCreate else onGoMarket,
              icon = if (isEmployer) Icons.Rounded.AddTask else Icons.Rounded.Explore,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      // TAB 1 — FINANCIALS & ANALYTICS
      1 -> {
        item(key = "weekly_chart") {
          val chartTitle = if (isEmployer) "هزینهٔ سفارش‌های ۴ هفتهٔ اخیر" else "درآمد خالص ۴ هفتهٔ اخیر"
          val chartValues = remember(isEmployer) { if (isEmployer) listOf(290f, 600f, 350f, 500f) else listOf(420f, 580f, 350f, 728f) }
          Column(
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(chartTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text("برای جزئیات، روی هفته بزن", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
            }
            Surface(
              shape = RoundedCornerShape(TaskyarRadius.lg),
              color = colors.surfaceAlt,
              border = BorderStroke(1.dp, colors.hairline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Box(modifier = Modifier.padding(16.dp)) {
                VerticalMetricBarChart(
                  labels = listOf("هفته ۱", "هفته ۲", "هفته ۳", "هفته ۴"),
                  values = chartValues,
                  positiveColor = if (isEmployer) (if (colors.isDark) colors.blueInfo else colors.navyHero) else colors.tealAccent,
                  negativeColor = colors.coralAccent,
                  axisColor = colors.cardBorder,
                  reducedMotion = state.appSettings.reducedMotion,
                )
              }
            }
          }
        }

        if (isEmployer) {
          item(key = "employer_pilot_shortcut") {
            Surface(
              onClick = onOpenPilotLab,
              shape = RoundedCornerShape(TaskyarRadius.lg),
              color = colors.tealContainer.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, colors.tealBorder),
              modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
            ) {
              ProfileActionRow(
                icon = Icons.Rounded.Analytics,
                title = "تحلیل اقتصاد سفارش و کارمزد",
                subtitle = "شبیه‌سازی حاشیه سود و مقایسه نرخ ۱۲٪ برای سفارش‌های بسته‌ای",
                onClick = onOpenPilotLab,
              )
            }
          }
        }

        if (!isEmployer) {
          item(key = "hourly_calculator") {
            val isLowHourly = netPerHourK < profile.hourlyFloorK.toFloat()
            Surface(
              shape = RoundedCornerShape(TaskyarRadius.lg),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, if (isLowHourly) colors.amberBorder else colors.tealBorder),
              modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text("ماشین‌حساب خالص ساعتی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    ContextualInfoButton(
                      title = "محاسبهٔ واقعی خالص ساعتی",
                      description = "دستمزد ناخالص ملاک تصمیم نیست. این ابزار کارمزد ۱۲٪، هزینه شخصی و ساعات اصلاح احتمالی را کسر می‌کند.",
                      tips =
                        listOf(
                          "مخارج عبوری با رسید (مثل چاپ) از این محاسبه جدا نگه داشته می‌شوند.",
                          "وقتی نتیجه زیر کف ساعتی تو باشد، رنگ عدد به کهربایی تغییر می‌کند.",
                        ),
                      onOpenFullGuide = onOpenHelpGuide,
                      testTag = "profile_calc_info_button",
                    )
                  }
                  PillTag(
                    "کف ${profile.hourlyFloorK.toPersianNumber()} ه‍",
                    if (isLowHourly) colors.amberContainer else colors.successContainer,
                    if (isLowHourly) colors.amberInk else colors.successText,
                  )
                }

                Row(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.Bottom,
                ) {
                  Column {
                    Text("خالص واقعی هر ساعت", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                    Text("${netPerHourK.toInt().toPersianNumber()} هزار", style = MaterialTheme.typography.displaySmall, color = if (isLowHourly) colors.amberInk else colors.tealText, fontWeight = FontWeight.Bold)
                  }
                  Column(horizontalAlignment = Alignment.End) {
                    Text("دریافتی کل خالص", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                    Text("${netK.toInt().toPersianNumber()} هزار تومان", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  }
                }
                MoneySplitBar(
                  netToman = (netK * 1000f).toLong(),
                  commissionToman = (commK * 1000f).toLong(),
                  passThroughToman = (state.calcPersonalCostK * 1000f).toLong(),
                  showLegend = true,
                  reducedMotion = state.appSettings.reducedMotion,
                )
                Column(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(TaskyarRadius.md))
                      .background(colors.surfaceAlt)
                      .padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("اجرت کل: ${state.calcWageK.toInt().toPersianNumber()} هزار", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                    Text("کارمزد: ${commK.toInt().toPersianNumber()} هزار", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                  }
                  TaskyarPrecisionSlider(value = state.calcWageK, onValueChange = { onUpdateCalc(it, null, null, null) }, valueRange = 100f..1000f)
                  HorizontalDivider(color = colors.hairline)
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("زمان پایه: ${state.calcHours.toInt().toPersianNumber()} ساعت", style = MaterialTheme.typography.labelMedium)
                    Text("اصلاح اضافه: +${state.calcExtraRevisionHours.toInt().toPersianNumber()} ساعت", style = MaterialTheme.typography.labelSmall, color = colors.amberInk, fontWeight = FontWeight.Medium)
                  }
                  TaskyarPrecisionSlider(value = state.calcExtraRevisionHours, onValueChange = { onUpdateCalc(null, null, null, it) }, valueRange = 0f..3f, steps = 2, accentColor = colors.amberAccent)
                  HorizontalDivider(color = colors.hairline)
                  Text("هزینه شخصی: ${state.calcPersonalCostK.toInt().toPersianNumber()} هزار تومان", style = MaterialTheme.typography.labelMedium)
                  TaskyarPrecisionSlider(value = state.calcPersonalCostK, onValueChange = { onUpdateCalc(null, null, it, null) }, valueRange = 0f..120f, accentColor = if (colors.isDark) colors.blueInfo else colors.navyHero)
                }
              }
            }
          }
        }

        item(key = "transparency") {
          Box(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
            StrategyCallout(
              title = "شفافیت تسویه (نسخهٔ آزمایشی محلی)",
              body = "در این نسخهٔ فرانت‌اند کیف پول قفل‌شده یا اتصال بانکی واقعی وجود ندارد. مبلغ هر پرونده با تفکیک کارمزد ۱۲٪ و مخارج عبوری نمایش داده می‌شود.",
              isAmber = true,
            )
          }
        }

        // Open Hairline-Divided Financial Ledger
        item(key = "ledger_sheet") {
          Column(
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text("صورت‌حساب تفکیکی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 2.dp))
            HorizontalDivider(color = colors.hairline)
            state.ledger.forEach { entry ->
              StatementLedgerRow(entry = entry, onClick = { onOpenCase(entry.caseId) })
              HorizontalDivider(color = colors.hairline)
            }
          }
        }
      }

      // TAB 2 — TRUST CERTIFICATE & SKILL MASTERY MATRIX
      else -> {
        item(key = "requester_trust") {
          val req = TaskyarSeedData.myRequesterTrust
          Surface(
            shape = RoundedCornerShape(TaskyarRadius.xl),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, colors.tealBorder),
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
          ) {
            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
              Box(
                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(TaskyarRadius.md)).background(colors.tealContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = colors.tealText, modifier = Modifier.size(24.dp))
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Text("گواهی اعتبار سفارش‌دهنده", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  PillTag(req.tier.label, colors.tealContainer, colors.tealText)
                }
                Text(req.recentSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }

        item(key = "skill_reputation_matrix") {
          Column(
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("سطح مهارت‌ها به تفکیک هر تخصص", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              TaskyarSeedData.skillReputations.forEach { rep ->
                val accent = if (rep.level.code >= 2) colors.tealAccent else colors.amberAccent
                Surface(
                  shape = RoundedCornerShape(TaskyarRadius.md),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, colors.hairline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                      Text(rep.skillName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      Text(
                        "سطح ${rep.level.code.toPersianNumber()} • ${rep.level.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (rep.level.code >= 2) colors.tealText else colors.amberInk,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      (0..4).forEach { seg ->
                        Box(modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape).background(if (seg <= rep.level.code) accent else colors.surfaceAlt))
                      }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                      Text("${rep.acceptedFromClients} • ${rep.recentOnTime}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                      if (rep.isLimitedHistory) {
                        Text("سابقه محدود", style = MaterialTheme.typography.labelSmall, color = colors.amberInk, fontWeight = FontWeight.SemiBold)
                      }
                    }
                  }
                }
              }
            }
          }
        }

        item(key = "reputation_note") {
          Box(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
            StrategyCallout(
              title = "سابقه هر مهارت جدا محاسبه می‌شود",
              body = "موفقیت در ترجمه یا فایل فروش، به‌صورت خودکار به‌عنوان اعتبار عکاسی یا کار حضوری نمایش داده نمی‌شود تا انتخاب منصفانه بماند.",
            )
          }
        }
      }
    }
  }

  if (showEditDialog) {
    EditProfileDialog(
      profile = profile,
      onDismiss = { showEditDialog = false },
      onSave = { name, tagline, city, email, bio, floorK, freeHour, defaultWs ->
        showEditDialog = false
        onUpdateProfile(name, tagline, city, email, bio, floorK, freeHour, defaultWs)
      },
    )
  }

  if (showAddSkillDialog) {
    AddSkillDialog(
      onDismiss = { showAddSkillDialog = false },
      onAdd = { skill ->
        showAddSkillDialog = false
        onAddSkill(skill)
      },
    )
  }
}

@Composable
private fun MetadataBentoTile(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  Surface(
    shape = RoundedCornerShape(TaskyarRadius.md),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, colors.hairline),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(15.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk, maxLines = 1)
      }
      Text(
        value,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ProfileActionRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String? = null,
) {
  val colors = TaskyarColors.current
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 13.dp)
        .let { if (testTag != null) it.testTag(testTag) else it },
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(16.dp))
  }
}

@Composable
private fun StatementLedgerRow(entry: LedgerEntry, onClick: () -> Unit) {
  val colors = TaskyarColors.current
  val net = entry.grossToman - entry.commissionToman + entry.passThroughToman
  Row(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 13.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier =
        Modifier.size(34.dp)
          .clip(CircleShape)
          .background(if (entry.isIncoming) colors.tealContainer else colors.surfaceAlt),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        if (entry.isIncoming) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
        contentDescription = null,
        tint = if (entry.isIncoming) colors.tealText else colors.mutedInk,
        modifier = Modifier.size(17.dp),
      )
    }
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Text(
        "اجرت ${entry.grossToman.formatShortToman(false)} • کارمزد ${entry.commissionToman.formatShortToman(false)}" +
          (if (entry.passThroughToman > 0L) " • عبوری ${entry.passThroughToman.formatShortToman(false)}" else ""),
        style = MaterialTheme.typography.labelSmall,
        color = colors.mutedInk,
      )
    }
    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        (if (entry.isIncoming) "+" else "−") + net.formatShortToman(false),
        style = MaterialTheme.typography.titleSmall,
        color = if (entry.isIncoming) colors.tealText else MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Text(
        entry.paymentStatus.label,
        style = MaterialTheme.typography.labelSmall,
        color = if (entry.paymentStatus == PaymentStatus.CONFIRMED) colors.successText else colors.mutedInk,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}
