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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccountMode
import com.example.model.TaskCase
import com.example.model.TaskMode
import com.example.model.TaskTemplate
import com.example.model.UserRoleInCase
import com.example.model.WorkspaceKind
import com.example.ui.components.TaskyarCard
import com.example.ui.components.TaskyarLogoMark
import com.example.ui.components.ThreeStatusStrip
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.formatShortToman
import com.example.viewmodel.TaskyarUiState

/**
 * Role-aware Home dispatcher routing to genuinely distinct workspaces:
 * - EMPLOYER -> EmployerHomeScreen (Command Center)
 * - EMPLOYEE -> EmployeeHomeScreen (Daily Focus + Interactive Availability Dial)
 */
@Composable
fun HomeScreen(
  state: TaskyarUiState,
  onDelegateClick: () -> Unit,
  onFindWorkClick: (TaskMode?) -> Unit,
  onSelectFreeUntilHour: (Int) -> Unit = {},
  onOpenCase: (String) -> Unit,
  onStartTemplate: (TaskTemplate) -> Unit,
  onSelectWorkspace: (WorkspaceKind) -> Unit,
  onToggleTheme: () -> Unit,
  onToggleAccountMode: () -> Unit,
  onOpenProfile: () -> Unit,
  onOpenPilotLab: () -> Unit,
  onOpenMyTasks: () -> Unit,
  onOpenHelpGuide: () -> Unit = {},
  onOpenSettings: () -> Unit = {},
  hasFloatingDock: Boolean = false,
  modifier: Modifier = Modifier,
) {
  AnimatedContent(
    targetState = state.accountMode,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "home_role_workspace",
    modifier = modifier,
  ) { mode ->
    if (mode == AccountMode.EMPLOYER) {
      EmployerHomeScreen(
        state = state,
        onDelegateClick = onDelegateClick,
        onOpenCase = onOpenCase,
        onStartTemplate = onStartTemplate,
        onSelectWorkspace = onSelectWorkspace,
        onToggleTheme = onToggleTheme,
        onToggleAccountMode = onToggleAccountMode,
        onOpenProfile = onOpenProfile,
        onOpenPilotLab = onOpenPilotLab,
        onOpenMyTasks = onOpenMyTasks,
        onOpenHelpGuide = onOpenHelpGuide,
        onOpenSettings = onOpenSettings,
      )
    } else {
      EmployeeHomeScreen(
        state = state,
        onFindWorkClick = onFindWorkClick,
        onSelectFreeUntilHour = onSelectFreeUntilHour,
        onOpenCase = onOpenCase,
        onToggleTheme = onToggleTheme,
        onToggleAccountMode = onToggleAccountMode,
        onOpenProfile = onOpenProfile,
        onOpenPilotLab = onOpenPilotLab,
        onOpenMyTasks = onOpenMyTasks,
        onOpenHelpGuide = onOpenHelpGuide,
        onOpenSettings = onOpenSettings,
      )
    }
  }
}

/** Shared calm top bar across both Employer and Employee homes. */
@Composable
internal fun HomeTopBar(
  state: TaskyarUiState,
  onToggleTheme: () -> Unit,
  onToggleAccountMode: () -> Unit,
  onOpenProfile: () -> Unit,
  onOpenPilotLab: () -> Unit,
  onOpenHelpGuide: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val colors = TaskyarColors.current
  val isEmployer = state.accountMode == AccountMode.EMPLOYER
  var showQuickMenu by remember { mutableStateOf(false) }

  Column(
    modifier =
      Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
        .fillMaxWidth()
        .padding(horizontal = TaskyarSpacing.md),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
      ) {
        TaskyarLogoMark(size = 30.dp, darkVariant = colors.isDark)
        Text(
          "تسکی",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Surface(
          onClick = onToggleAccountMode,
          shape = RoundedCornerShape(TaskyarRadius.sm),
          color = colors.surfaceAlt,
          border = BorderStroke(1.dp, colors.hairline),
          modifier = Modifier.height(48.dp).testTag("home_role_pill"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = if (isEmployer) Icons.Rounded.BusinessCenter else Icons.Rounded.WorkOutline,
              contentDescription = "تغییر سریع نقش کارفرما و مجری",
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

        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .clickable(onClick = onOpenProfile)
              .testTag("home_profile_avatar"),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            shape = CircleShape,
            color = colors.tealContainer,
            modifier = Modifier.size(34.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = state.userProfile.avatarInitial,
                style = MaterialTheme.typography.labelLarge,
                color = colors.tealText,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        Box {
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .clickable { showQuickMenu = true }
                .testTag("home_more_menu_button"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.MoreVert,
              contentDescription = "منوی سریع",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }

          DropdownMenu(
            expanded = showQuickMenu,
            onDismissRequest = { showQuickMenu = false },
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            DropdownMenuItem(
              text = {
                Text(
                  "پوسته: ${if (state.isDarkTheme) "تغییر به روز" else "تغییر به شب"}",
                  style = MaterialTheme.typography.bodyMedium,
                )
              },
              leadingIcon = {
                Icon(
                  if (state.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              },
              onClick = {
                showQuickMenu = false
                onToggleTheme()
              },
              modifier = Modifier.testTag("theme_toggle_button"),
            )
            DropdownMenuItem(
              text = {
                Text(
                  "تغییر به نقش «${if (isEmployer) "انجام‌دهنده" else "کارفرما"}»",
                  style = MaterialTheme.typography.bodyMedium,
                )
              },
              leadingIcon = {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = colors.tealText)
              },
              onClick = {
                showQuickMenu = false
                onToggleAccountMode()
              },
            )
            DropdownMenuItem(
              text = { Text("آزمایشگاه اقتصاد و پایلوت", style = MaterialTheme.typography.bodyMedium) },
              leadingIcon = {
                Icon(Icons.Outlined.Analytics, contentDescription = null, tint = colors.mutedInk)
              },
              onClick = {
                showQuickMenu = false
                onOpenPilotLab()
              },
            )
            HorizontalDivider(color = colors.hairline)
            DropdownMenuItem(
              text = { Text("راهنمای تسکی", style = MaterialTheme.typography.bodyMedium) },
              leadingIcon = {
                Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = colors.tealText)
              },
              onClick = {
                showQuickMenu = false
                onOpenHelpGuide()
              },
            )
            DropdownMenuItem(
              text = { Text("تنظیمات برنامه", style = MaterialTheme.typography.bodyMedium) },
              leadingIcon = {
                Icon(Icons.Outlined.Settings, contentDescription = null, tint = colors.mutedInk)
              },
              onClick = {
                showQuickMenu = false
                onOpenSettings()
              },
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun TemplateListRow(
  number: String,
  template: TaskTemplate,
  onClick: () -> Unit,
) {
  val colors = TaskyarColors.current
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 2.dp, vertical = 13.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = number,
      style = MaterialTheme.typography.labelMedium,
      color = colors.mutedInk,
      fontWeight = FontWeight.Medium,
    )
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        template.title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        "${template.mode.label} • ${template.paymentUnit}",
        style = MaterialTheme.typography.labelSmall,
        color = colors.mutedInk,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      template.suggestedGrossToman.formatShortToman(),
      style = MaterialTheme.typography.labelLarge,
      color = colors.tealText,
      fontWeight = FontWeight.SemiBold,
    )
    Icon(
      Icons.AutoMirrored.Rounded.ArrowBack,
      contentDescription = null,
      tint = colors.mutedInk,
      modifier = Modifier.size(16.dp),
    )
  }
}

@Composable
internal fun UtilityNavigationRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  val colors = TaskyarColors.current
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 2.dp, vertical = 13.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
      Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    Icon(
      Icons.AutoMirrored.Rounded.ArrowBack,
      contentDescription = "ورود",
      tint = colors.mutedInk,
      modifier = Modifier.size(16.dp),
    )
  }
}

/** Clean hairline ledger row shared across Employer/Employee Homes & MyTasksScreen. */
@Composable
fun ActiveCaseLedgerRow(
  taskCase: TaskCase,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
  showStartAccentBar: Boolean = false,
  horizontalPadding: androidx.compose.ui.unit.Dp = 14.dp,
) {
  val colors = TaskyarColors.current
  val isPendingAction = taskCase.pendingChangeRequest?.status == "pending" || taskCase.hasUserSubmittedProposal
  val statusColor =
    when {
      isPendingAction -> colors.amberAccent
      taskCase.roleInCase == UserRoleInCase.REQUESTER -> if (colors.isDark) colors.blueInfo else colors.navyHero
      else -> colors.tealAccent
    }
  val roleLabel =
    when {
      taskCase.hasUserSubmittedProposal -> "پیشنهاد داده‌ام"
      taskCase.roleInCase == UserRoleInCase.REQUESTER -> "سپرده‌ام"
      else -> "گرفته‌ام"
    }

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
        .clickable(onClick = onClick)
        .testTag("active_case_${taskCase.id}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (showStartAccentBar) {
      Box(
        modifier =
          Modifier.padding(vertical = 10.dp)
            .width(3.dp)
            .fillMaxHeight()
            .background(statusColor)
      )
      Spacer(Modifier.width(10.dp))
    }
    Column(
      modifier =
        Modifier.weight(1f)
          .padding(
            start = if (showStartAccentBar) 0.dp else horizontalPadding,
            end = horizontalPadding,
            top = if (compact) 10.dp else 13.dp,
            bottom = if (compact) 10.dp else 13.dp,
          ),
      verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          taskCase.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(10.dp))
        Text(
          taskCase.grossToman.formatShortToman(),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.SemiBold,
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(statusColor))
          Text(
            "$roleLabel • ${taskCase.mode.label} • ${taskCase.nextActionLabel}",
            style = MaterialTheme.typography.labelSmall,
            color = if (isPendingAction) colors.amberInk else colors.mutedInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Icon(
          Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "مشاهده پرونده",
          tint = colors.mutedInk,
          modifier = Modifier.size(15.dp),
        )
      }
    }
  }
}

@Composable
fun ActiveCaseCard(
  taskCase: TaskCase,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  TaskyarCard(modifier = modifier.fillMaxWidth(), cornerRadius = TaskyarRadius.md) {
    Column {
      ActiveCaseLedgerRow(taskCase = taskCase, onClick = onClick)
      Box(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp)) {
        ThreeStatusStrip(
          execution = taskCase.executionStatus,
          payment = taskCase.paymentStatus,
          dispute = taskCase.disputeStatus,
        )
      }
    }
  }
}
