package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccountMode
import com.example.model.AppSettings
import com.example.model.TaskMode
import com.example.model.WorkspaceKind
import com.example.ui.components.AccountModeSwitcher
import com.example.ui.components.PillTag
import com.example.ui.components.TaskyarChip
import com.example.ui.components.TaskyarModalDialog
import com.example.ui.components.TaskyarPrecisionSlider
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarThemeSwitch
import com.example.ui.components.TaskyarToggleSwitch
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarIvoryCanvas
import com.example.ui.theme.TaskyarObsidianCanvas
import com.example.ui.theme.TaskyarObsidianSurface
import com.example.ui.theme.TaskyarPaperSurface
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.toPersianNumber
import com.example.viewmodel.TaskyarUiState

private enum class SettingsFilter(val label: String) {
  ALL("همه"),
  APPEARANCE("ظاهر و زبان"),
  NOTIFICATIONS("اعلان‌ها"),
  PRIVACY("حریم خصوصی"),
  WORKFLOW("ترجیحات"),
  ACCOUNT("حساب"),
}

/**
 * Settings Control Studio (varied layouts — zero repetitive identical card stack):
 * Tonal account banner -> Visual Day/Night preview cards -> Open Privacy Shield meter & list ->
 * Open Notifications list -> Sunken Workflow defaults band -> Isolated Danger/Demo Reset zone.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  state: TaskyarUiState,
  onBack: () -> Unit,
  onToggleTheme: () -> Unit,
  onSwitchAccountMode: (AccountMode) -> Unit,
  onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
  onUpdateHourlyFloor: (Int) -> Unit,
  onUpdateDefaultWorkspace: (WorkspaceKind) -> Unit,
  onResetDemoData: () -> Unit,
  onSignOutDemo: () -> Unit,
  onOpenHelpGuide: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val colors = TaskyarColors.current
  val settings = state.appSettings
  val profile = state.userProfile
  var activeFilter by remember { mutableStateOf(SettingsFilter.ALL) }
  var showResetDialog by remember { mutableStateOf(false) }
  var showSignOutDialog by remember { mutableStateOf(false) }

  fun show(cat: SettingsFilter): Boolean = activeFilter == SettingsFilter.ALL || activeFilter == cat

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    // 1. Tonal Sticky Header
    Column(modifier = Modifier.fillMaxWidth().background(colors.surfaceAlt), horizontalAlignment = Alignment.CenterHorizontally) {
      Row(
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier.size(48.dp).clip(CircleShape).clickable(onClick = onBack).testTag("settings_back_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "بازگشت", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
          Text("تنظیمات", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
          Text("اعمال آنی در حافظهٔ محلی دستگاه", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
        }
        Box(
          modifier = Modifier.size(48.dp).clip(CircleShape).clickable(onClick = onOpenHelpGuide).testTag("settings_open_help_guide"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = "راهنمای کامل", tint = colors.tealText, modifier = Modifier.size(20.dp))
        }
      }
      HorizontalDivider(color = colors.hairline)
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = TaskyarSpacing.md, vertical = TaskyarSpacing.md),
      verticalArrangement = Arrangement.spacedBy(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // 2. Compact Account & Role Banner
      item(key = "account_card") {
        Surface(
          shape = RoundedCornerShape(TaskyarRadius.lg),
          color = colors.surfaceAlt,
          border = BorderStroke(1.dp, colors.hairline),
          modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(colors.tealContainer),
                contentAlignment = Alignment.Center,
              ) {
                Text(profile.avatarInitial, style = MaterialTheme.typography.titleLarge, color = colors.tealText, fontWeight = FontWeight.Bold)
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(profile.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${profile.phoneMasked} • ${profile.email}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              PillTag("آزمایشی", MaterialTheme.colorScheme.surface, colors.mutedInk)
            }
            AccountModeSwitcher(activeMode = state.accountMode, onSelectMode = onSwitchAccountMode, compact = true)
          }
        }
      }

      // 3. Filter Rail
      item(key = "category_filter_rail") {
        Row(
          modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SettingsFilter.entries.forEach { cat ->
            TaskyarChip(label = cat.label, selected = activeFilter == cat, onClick = { activeFilter = cat })
          }
        }
      }

      // 4. Visual Appearance Section (Day/Night Preview Cards + Open Toggles)
      if (show(SettingsFilter.APPEARANCE)) {
        item(key = "section_appearance") {
          Column(
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text("ظاهر و زبان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("انتخاب پوسته و تراکم نمایش", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
              }
              TaskyarThemeSwitch(
                isDark = state.isDarkTheme,
                onToggle = onToggleTheme,
                modifier = Modifier.testTag("settings_theme_switch"),
              )
            }

            // Visual Day / Night Theme Preview Toggle Cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              ThemePreviewCard(
                label = "پوستهٔ روز",
                subtitle = "کاغذ خنک",
                selected = !state.isDarkTheme,
                canvasColor = TaskyarIvoryCanvas,
                surfaceColor = TaskyarPaperSurface,
                accentColor = colors.tealAccent,
                icon = Icons.Rounded.LightMode,
                onClick = { if (state.isDarkTheme) onToggleTheme() },
                modifier = Modifier.weight(1f),
              )
              ThemePreviewCard(
                label = "پوستهٔ شب",
                subtitle = "سرمه‌ای گرافیتی",
                selected = state.isDarkTheme,
                canvasColor = TaskyarObsidianCanvas,
                surfaceColor = TaskyarObsidianSurface,
                accentColor = colors.tealGlow,
                icon = Icons.Rounded.DarkMode,
                onClick = { if (!state.isDarkTheme) onToggleTheme() },
                modifier = Modifier.weight(1f),
              )
            }

            Column(modifier = Modifier.fillMaxWidth()) {
              HorizontalDivider(color = colors.hairline)
              SettingsOpenSwitchRow(
                title = "نمایش فشردهٔ کارت‌ها",
                subtitle = "فاصله کمتر در لیست‌های خانه و بازار کار",
                checked = settings.compactCards,
                onCheckedChange = { v -> onUpdateSettings { it.copy(compactCards = v) } },
                testTag = "settings_compact_cards",
              )
              HorizontalDivider(color = colors.hairline)
              SettingsOpenSwitchRow(
                title = "کاهش حرکت و انیمیشن",
                subtitle = "جابه‌جایی سریع‌تر و ملایم‌تر بین صفحه‌ها",
                checked = settings.reducedMotion,
                onCheckedChange = { v -> onUpdateSettings { it.copy(reducedMotion = v) } },
                testTag = "settings_reduced_motion",
              )
              HorizontalDivider(color = colors.hairline)
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text("زبان و قالب ارقام", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                  Text("فارسی (راست‌به‌چپ) • ارقام فارسی هم‌عرض", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                }
                Text("پیش‌فرض", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
              }
              HorizontalDivider(color = colors.hairline)
            }
          }
        }
      }

      // 5. Privacy Shield Status Meter + Open Switches
      if (show(SettingsFilter.PRIVACY)) {
        item(key = "section_privacy") {
          val activeP = settings.activePrivacyCount
          val ratio = (activeP / 3f).coerceIn(0f, 1f)
          Column(
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(TaskyarRadius.lg),
              color = colors.successContainer.copy(alpha = 0.6f),
              border = BorderStroke(1.dp, colors.successBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.successText, modifier = Modifier.size(20.dp))
                    Text("سپر حریم خصوصی", style = MaterialTheme.typography.titleSmall, color = colors.successText, fontWeight = FontWeight.Bold)
                  }
                  Text("${activeP.toPersianNumber()} از ۳ فعال", style = MaterialTheme.typography.labelMedium, color = colors.successText, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))) {
                  Box(modifier = Modifier.fillMaxWidth(ratio).fillMaxHeight().background(colors.successAccent))
                }
              }
            }
            Column(modifier = Modifier.fillMaxWidth()) {
              SettingsOpenSwitchRow(
                title = "مخفی‌کردن شماره پیش از توافق",
                subtitle = "اطلاعات تماس فقط پس از پذیرش دوطرفه نمایان شود",
                checked = settings.privacyHidePhoneBeforeDeal,
                onCheckedChange = { v -> onUpdateSettings { it.copy(privacyHidePhoneBeforeDeal = v) } },
              )
              HorizontalDivider(color = colors.hairline)
              SettingsOpenSwitchRow(
                title = "نمایش محدوده به‌جای نشانی دقیق",
                subtitle = "در کارهای حضوری فقط محله تا لحظهٔ شروع دیده می‌شود",
                checked = settings.privacyHideExactAddress,
                onCheckedChange = { v -> onUpdateSettings { it.copy(privacyHideExactAddress = v) } },
              )
              HorizontalDivider(color = colors.hairline)
              SettingsOpenSwitchRow(
                title = "محدودسازی پروفایل عمومی",
                subtitle = "پنهان‌کردن بیو و سوابق کامل پیش از ارسال پیشنهاد",
                checked = settings.privacyLimitPublicProfile,
                onCheckedChange = { v -> onUpdateSettings { it.copy(privacyLimitPublicProfile = v) } },
              )
              HorizontalDivider(color = colors.hairline)
            }
          }
        }
      }

      // 6. Open Notifications List
      if (show(SettingsFilter.NOTIFICATIONS)) {
        item(key = "section_notifications") {
          Column(
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("اعلان‌ها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              PillTag("${settings.activeNotificationCount.toPersianNumber()} از ۴ فعال", colors.blueContainer, colors.blueInfo)
            }
            HorizontalDivider(color = colors.hairline)
            SettingsOpenSwitchRow(
              title = "فرصت‌های مطابق مهارت",
              subtitle = "کار تازه با کف ساعتی و زمان آزاد تو",
              checked = settings.notifNewMatches,
              onCheckedChange = { v -> onUpdateSettings { it.copy(notifNewMatches = v) } },
            )
            HorizontalDivider(color = colors.hairline)
            SettingsOpenSwitchRow(
              title = "پیام‌ها و سؤال‌های پرونده",
              subtitle = "یادآوری پاسخ در گفت‌وگوی پرونده‌های فعال",
              checked = settings.notifMessages,
              onCheckedChange = { v -> onUpdateSettings { it.copy(notifMessages = v) } },
            )
            HorizontalDivider(color = colors.hairline)
            SettingsOpenSwitchRow(
              title = "وضعیت پرداخت و تسویه",
              subtitle = "تغییر وضعیت از قابل تسویه تا واریز تأییدشده",
              checked = settings.notifPaymentUpdates,
              onCheckedChange = { v -> onUpdateSettings { it.copy(notifPaymentUpdates = v) } },
            )
            HorizontalDivider(color = colors.hairline)
            SettingsOpenSwitchRow(
              title = "گزارش هفتگی پایلوت",
              subtitle = "خلاصهٔ شاخص‌های کیفیت، تکرار و زمان پاسخ",
              checked = settings.notifPilotTips,
              onCheckedChange = { v -> onUpdateSettings { it.copy(notifPilotTips = v) } },
            )
            HorizontalDivider(color = colors.hairline)
          }
        }
      }

      // 7. Sunken Workflow Defaults Band
      if (show(SettingsFilter.WORKFLOW)) {
        item(key = "section_workflow") {
          Column(
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Column {
              Text("پیش‌فرض‌های تسکی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text("تنظیم اولیه ثبت کار و فیلتر بازار", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
            }
            Surface(
              shape = RoundedCornerShape(TaskyarRadius.lg),
              color = colors.surfaceAlt,
              border = BorderStroke(1.dp, colors.hairline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text("روش اجرای پیش‌فرض در ثبت کار", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                  FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TaskMode.entries.forEach { mode ->
                      TaskyarChip(label = mode.label, selected = settings.defaultTaskMode == mode, onClick = { onUpdateSettings { it.copy(defaultTaskMode = mode) } })
                    }
                  }
                }
                HorizontalDivider(color = colors.hairline)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text("فضای کار پیش‌فرض پروفایل", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                  FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    WorkspaceKind.entries.filter { it != WorkspaceKind.ALL }.forEach { ws ->
                      TaskyarChip(label = ws.label, selected = profile.defaultWorkspace == ws, onClick = { onUpdateDefaultWorkspace(ws) })
                    }
                  }
                }
                HorizontalDivider(color = colors.hairline)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("کف دریافتی خالص ساعتی", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("${profile.hourlyFloorK.toPersianNumber()} هزار تومان", style = MaterialTheme.typography.labelMedium, color = colors.tealText, fontWeight = FontWeight.Bold)
                  }
                  TaskyarPrecisionSlider(
                    value = profile.hourlyFloorK.toFloat(),
                    onValueChange = { onUpdateHourlyFloor(it.toInt()) },
                    valueRange = 60f..400f,
                    steps = 16,
                  )
                }
              }
            }
            Column(modifier = Modifier.fillMaxWidth()) {
              SettingsOpenSwitchRow(
                title = "نمایش برچسب خالص ساعتی در بازار",
                subtitle = "مقایسهٔ فوری درآمد هر ساعت کار با کف شخصی شما",
                checked = settings.showHourlyNetHint,
                onCheckedChange = { v -> onUpdateSettings { it.copy(showHourlyNetHint = v) } },
              )
              HorizontalDivider(color = colors.hairline)
              SettingsOpenSwitchRow(
                title = "یادآوری بررسی نهایی پیش از انتشار",
                subtitle = "نمایش تأیید سه محدوده دید در گام آخر ثبت کار",
                checked = settings.confirmBeforePublish,
                onCheckedChange = { v -> onUpdateSettings { it.copy(confirmBeforePublish = v) } },
              )
              HorizontalDivider(color = colors.hairline)
            }
          }
        }
      }

      // 8. Support & Isolated Danger/Local Data Zone
      if (show(SettingsFilter.ACCOUNT)) {
        item(key = "section_support") {
          Column(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
            HorizontalDivider(color = colors.hairline)
            Row(
              modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenHelpGuide).padding(vertical = 14.dp, horizontal = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = colors.tealText, modifier = Modifier.size(20.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("راهنمای کامل تسکی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("آشنایی با بخش‌ها، حساب دونقشی و پرسش‌های رایج", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
              }
              Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(18.dp))
            }
            HorizontalDivider(color = colors.hairline)
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text("نسخهٔ برنامه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
              Text("نمایشی محلی • ۱.۰", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
            }
            HorizontalDivider(color = colors.hairline)
          }
        }

        item(key = "section_demo_session") {
          Surface(
            shape = RoundedCornerShape(TaskyarRadius.lg),
            color = colors.coralContainer.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, colors.coralBorder),
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.coralAccent, modifier = Modifier.size(19.dp))
                Text("مدیریت داده و نشست محلی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              }
              Text(
                "این نسخه بدون سرور ابری اجرا می‌شود. بازنشانی داده، پروفایل و تنظیمات را به حالت اولیه برمی‌گرداند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TaskyarSecondaryButton(
                  text = "بازنشانی داده‌ها",
                  onClick = { showResetDialog = true },
                  icon = Icons.Rounded.RestartAlt,
                  tint = colors.amberInk,
                  borderColor = colors.amberBorder,
                  modifier = Modifier.weight(1f).testTag("settings_reset_demo_button"),
                )
                TaskyarSecondaryButton(
                  text = "خروج از حساب",
                  onClick = { showSignOutDialog = true },
                  icon = Icons.AutoMirrored.Rounded.Logout,
                  tint = colors.coralAccent,
                  borderColor = colors.coralBorder,
                  modifier = Modifier.weight(1f).testTag("settings_signout_button"),
                )
              }
            }
          }
        }
      }
    }
  }

  if (showResetDialog) {
    TaskyarModalDialog(
      title = "بازنشانی داده‌های آزمایشی",
      onDismiss = { showResetDialog = false },
      icon = Icons.Rounded.RestartAlt,
      iconTint = colors.amberInk,
      iconBg = colors.amberContainer,
      content = {
        Text(
          "همهٔ تغییرات آزمایشی، پروفایل، پیشنهادهای ثبت‌شده و تنظیمات محلی به حالت اولیه بازمی‌گردند. پوستهٔ روز/شب حفظ می‌شود.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      actions = {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TaskyarSecondaryButton(text = "انصراف", onClick = { showResetDialog = false }, modifier = Modifier.weight(0.8f))
          TaskyarPrimaryButton(
            text = "تأیید بازنشانی",
            onClick = {
              showResetDialog = false
              onResetDemoData()
            },
            height = 48.dp,
            modifier = Modifier.weight(1.2f),
          )
        }
      },
    )
  }

  if (showSignOutDialog) {
    TaskyarModalDialog(
      title = "خروج از حساب آزمایشی",
      onDismiss = { showSignOutDialog = false },
      icon = Icons.AutoMirrored.Rounded.Logout,
      iconTint = colors.coralAccent,
      iconBg = colors.coralContainer,
      content = {
        Text(
          "در این نسخهٔ نمایشی محلی، نشست حساب بسته می‌شود اما اطلاعات ذخیره‌شده در حافظه باقی می‌مانند و با یک لمس دوباره می‌توانید وارد شوید.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      actions = {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TaskyarSecondaryButton(text = "انصراف", onClick = { showSignOutDialog = false }, modifier = Modifier.weight(0.8f))
          TaskyarPrimaryButton(
            text = "بله، خروج",
            onClick = {
              showSignOutDialog = false
              onSignOutDemo()
            },
            useDarkSpruce = true,
            height = 48.dp,
            modifier = Modifier.weight(1.2f),
          )
        }
      },
    )
  }
}

@Composable
private fun ThemePreviewCard(
  label: String,
  subtitle: String,
  selected: Boolean,
  canvasColor: Color,
  surfaceColor: Color,
  accentColor: Color,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(TaskyarRadius.md),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(if (selected) 1.8.dp else 1.dp, if (selected) colors.tealAccent else colors.hairline),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      // Mini swatch preview of canvas + surface + accent pill
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(TaskyarRadius.sm))
            .background(canvasColor)
            .padding(8.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(accentColor))
            Box(modifier = Modifier.fillMaxWidth(0.55f).height(6.dp).clip(CircleShape).background(surfaceColor))
          }
          Box(modifier = Modifier.fillMaxWidth().height(18.dp).clip(RoundedCornerShape(4.dp)).background(surfaceColor))
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
          Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
          Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
        }
        if (selected) {
          Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.tealText, modifier = Modifier.size(19.dp))
        } else {
          Icon(icon, contentDescription = null, tint = colors.mutedInk, modifier = Modifier.size(18.dp))
        }
      }
    }
  }
}

@Composable
private fun SettingsOpenSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String? = null,
) {
  val colors = TaskyarColors.current
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable { onCheckedChange(!checked) }
        .padding(horizontal = 2.dp, vertical = 12.dp)
        .let { if (testTag != null) it.testTag(testTag) else it },
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
    }
    TaskyarToggleSwitch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
