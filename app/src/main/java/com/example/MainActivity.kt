package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AccountMode
import com.example.ui.components.ActionConfirmationBanner
import com.example.ui.components.RoleSwitchToastOverlay
import com.example.ui.components.TaskyarLogoMark
import com.example.ui.components.pressScale
import com.example.ui.screens.CaseDetailScreen
import com.example.ui.screens.CreateTaskScreen
import com.example.ui.screens.HelpGuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.MyTasksScreen
import com.example.ui.screens.PilotLabScreen
import com.example.ui.screens.ProfileLedgerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarIvoryCanvas
import com.example.ui.theme.TaskyarObsidianCanvas
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.OverlayRoute
import com.example.viewmodel.TaskyarUiState
import com.example.viewmodel.TaskyarViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.auto(TaskyarIvoryCanvas.toArgb(), TaskyarObsidianCanvas.toArgb()),
      navigationBarStyle = SystemBarStyle.auto(TaskyarIvoryCanvas.toArgb(), TaskyarObsidianCanvas.toArgb()),
    )
    setContent {
      TaskyarRoot()
    }
  }
}

@Composable
fun TaskyarRoot(viewModel: TaskyarViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val view = LocalView.current
  SideEffect {
    val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
    val controller = WindowCompat.getInsetsController(window, view)
    controller.isAppearanceLightStatusBars = !state.isDarkTheme
    controller.isAppearanceLightNavigationBars = !state.isDarkTheme
  }
  TaskyarTheme(darkTheme = state.isDarkTheme) {
    TaskyarApp(state = state, viewModel = viewModel)
  }
}

@Composable
private fun TaskyarApp(
  state: TaskyarUiState,
  viewModel: TaskyarViewModel,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val colors = TaskyarColors.current
  var showRoleSwitchToast by remember { mutableStateOf(false) }

  LaunchedEffect(state.snackbarMessage) {
    val msg = state.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  LaunchedEffect(state.roleSwitchToken) {
    if (state.roleSwitchToken > 0) {
      showRoleSwitchToast = true
      delay(1400L)
      showRoleSwitchToast = false
    }
  }

  LaunchedEffect(state.actionConfirmation?.id) {
    if (state.actionConfirmation != null) {
      delay(2800L)
      viewModel.clearActionConfirmation()
    }
  }

  val overlay = state.overlayRoute

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    val isWideScreen = maxWidth >= TaskyarSize.wideBreakpoint

    Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
      when (overlay) {
        is OverlayRoute.CaseDetail -> {
          val taskCase = state.cases.find { it.id == overlay.caseId }
          if (taskCase != null) {
            CaseDetailScreen(
              taskCase = taskCase,
              accountMode = state.accountMode,
              onBack = viewModel::navigateBack,
              onResolveChangeRequest = { accept -> viewModel.resolveChangeRequest(taskCase.id, accept) },
              onResolveIncompleteInput = { choice -> viewModel.resolveIncompleteInput(taskCase.id, choice) },
              onToggleSlotVerify = { slotId -> viewModel.toggleBranchSlotVerification(taskCase.id, slotId) },
              onToggleSlotDispute = { slotId -> viewModel.toggleBranchSlotDispute(taskCase.id, slotId) },
              onAcceptProposal = { propId -> viewModel.acceptProposal(taskCase.id, propId) },
              onWithdrawMyProposal = { viewModel.withdrawProposal(taskCase.id) },
              onAcceptDelivery = { viewModel.acceptDelivery(taskCase.id) },
              onConfirmSettlement = { viewModel.confirmSettlement(taskCase.id) },
              onRequestRevision = { clause, note -> viewModel.requestStructuredRevision(taskCase.id, clause, note) },
              onSubmitDelivery = { note -> viewModel.submitDeliveryByDoer(taskCase.id, note) },
              onSendMessage = { text -> viewModel.sendCaseMessage(taskCase.id, text) },
              onAddAttachment = { name -> viewModel.addAttachmentToCase(taskCase.id, name) },
              onReportSafety = { reason -> viewModel.reportSafetyStop(taskCase.id, reason) },
              onCreateLinkedTask = viewModel::createLinkedTaskFromCase,
              onCopiedMessage = viewModel::showMessage,
              onOpenHelpGuide = viewModel::openHelpGuide,
              reducedMotion = state.appSettings.reducedMotion,
              modifier = Modifier.navigationBarsPadding(),
            )
          } else {
            LaunchedEffect(overlay.caseId) { viewModel.navigateBack() }
          }
        }

        OverlayRoute.PilotLab -> {
          PilotLabScreen(
            pilotWeeks = state.pilotWeeks,
            commissionPercent = state.simCommissionPercent,
            extraSupportMinutes = state.simExtraSupportMinutes,
            onUpdateSimulator = viewModel::updateSimulator,
            onToggleWeek = viewModel::togglePilotWeek,
            onCopied = viewModel::showMessage,
            onBack = viewModel::navigateBack,
            showBackButton = true,
            reducedMotion = state.appSettings.reducedMotion,
            modifier = Modifier.navigationBarsPadding(),
          )
        }

        OverlayRoute.Settings -> {
          SettingsScreen(
            state = state,
            onBack = viewModel::navigateBack,
            onToggleTheme = viewModel::toggleTheme,
            onSwitchAccountMode = viewModel::switchAccountMode,
            onUpdateSettings = viewModel::updateAppSettings,
            onUpdateHourlyFloor = { floorK ->
              val p = state.userProfile
              viewModel.updateUserProfile(p.displayName, p.roleTagline, p.cityZone, p.email, p.bio, floorK, p.freeUntilHourDefault, p.defaultWorkspace)
            },
            onUpdateDefaultWorkspace = { ws ->
              val p = state.userProfile
              viewModel.updateUserProfile(p.displayName, p.roleTagline, p.cityZone, p.email, p.bio, p.hourlyFloorK, p.freeUntilHourDefault, ws)
            },
            onOpenHelpGuide = viewModel::openHelpGuide,
            onResetDemoData = viewModel::resetDemoData,
            onSignOutDemo = viewModel::signOutDemo,
            modifier = Modifier.navigationBarsPadding(),
          )
        }

        OverlayRoute.HelpGuide -> {
          HelpGuideScreen(
            onBack = viewModel::navigateBack,
            onOpenSettings = viewModel::openSettings,
            onOpenProfile = { viewModel.selectTab(AppTab.PROFILE) },
            modifier = Modifier.navigationBarsPadding(),
          )
        }

        null -> {
          Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
              if (isWideScreen) {
                TaskyarSideRail(
                  activeTab = state.activeTab,
                  accountMode = state.accountMode,
                  onSelectTab = viewModel::selectTab,
                  onToggleAccountMode = viewModel::toggleAccountMode,
                  onOpenHelpGuide = viewModel::openHelpGuide,
                )
                VerticalDivider(color = colors.hairline)
              }
              Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Crossfade(
                  targetState = state.activeTab,
                  animationSpec = tween(durationMillis = if (state.appSettings.reducedMotion) 60 else 180),
                  label = "main_tab",
                ) { tab ->
                  when (tab) {
                    AppTab.HOME ->
                      HomeScreen(
                        state = state,
                        onDelegateClick = { viewModel.selectTab(AppTab.CREATE) },
                        onFindWorkClick = { mode ->
                          viewModel.setMarketModeFilter(mode)
                          viewModel.selectTab(AppTab.MARKET)
                        },
                        onSelectFreeUntilHour = viewModel::setMarketFreeUntilHour,
                        onOpenCase = viewModel::openCase,
                        onStartTemplate = viewModel::startCreateWithTemplate,
                        onSelectWorkspace = viewModel::setWorkspace,
                        onToggleTheme = viewModel::toggleTheme,
                        onToggleAccountMode = viewModel::toggleAccountMode,
                        onOpenProfile = { viewModel.selectTab(AppTab.PROFILE) },
                        onOpenPilotLab = {
                          if (state.accountMode == AccountMode.EMPLOYER) viewModel.selectTab(AppTab.PILOT)
                          else viewModel.openPilotLab()
                        },
                        onOpenHelpGuide = viewModel::openHelpGuide,
                        onOpenSettings = viewModel::openSettings,
                        onOpenMyTasks = { viewModel.selectTab(AppTab.MY_TASKS) },
                        hasFloatingDock = false,
                      )

                    AppTab.MARKET ->
                      MarketScreen(
                        state = state,
                        onModeChange = viewModel::setMarketModeFilter,
                        onFreeUntilChange = viewModel::setMarketFreeUntilHour,
                        onMinNetChange = viewModel::setMarketMinNet,
                        onQueryChange = viewModel::setMarketQuery,
                        onToggleShowSkipped = viewModel::toggleMarketShowSkipped,
                        onRestoreSkipped = viewModel::restoreSkippedCase,
                        onOpenCase = viewModel::openCase,
                        onSubmitProposal = viewModel::submitProposal,
                        onWithdrawProposal = viewModel::withdrawProposal,
                        onAskQuestion = viewModel::askQuestionOnCase,
                        onSkipWithReason = viewModel::skipCaseWithReason,
                        onSwitchToEmployee = { viewModel.switchAccountMode(AccountMode.EMPLOYEE) },
                        onOpenHelpGuide = viewModel::openHelpGuide,
                        hasFloatingDock = false,
                      )

                    AppTab.CREATE ->
                      CreateTaskScreen(
                        draft = state.createDraft,
                        riskLevel = viewModel.classifyRisk(state.createDraft),
                        complexityLevel = viewModel.classifyComplexity(state.createDraft),
                        onUpdateDraft = viewModel::updateCreateDraft,
                        onSelectTemplate = viewModel::startCreateWithTemplate,
                        onPublish = viewModel::publishDraft,
                        onOpenHelpGuide = viewModel::openHelpGuide,
                        reducedMotion = state.appSettings.reducedMotion,
                        hasFloatingDock = false,
                      )

                    AppTab.MY_TASKS ->
                      MyTasksScreen(
                        state = state,
                        onSegmentChange = viewModel::setMyTasksSegment,
                        onWorkspaceChange = viewModel::setWorkspace,
                        onOpenCase = viewModel::openCase,
                        onGoCreate = { viewModel.selectTab(AppTab.CREATE) },
                        onGoMarket = { viewModel.selectTab(AppTab.MARKET) },
                        onToggleAccountMode = viewModel::toggleAccountMode,
                        onOpenHelpGuide = viewModel::openHelpGuide,
                        hasFloatingDock = false,
                      )

                    AppTab.PILOT ->
                      PilotLabScreen(
                        pilotWeeks = state.pilotWeeks,
                        commissionPercent = state.simCommissionPercent,
                        extraSupportMinutes = state.simExtraSupportMinutes,
                        onUpdateSimulator = viewModel::updateSimulator,
                        onToggleWeek = viewModel::togglePilotWeek,
                        onCopied = viewModel::showMessage,
                        onBack = { viewModel.selectTab(AppTab.HOME) },
                        showBackButton = false,
                        reducedMotion = state.appSettings.reducedMotion,
                      )

                    AppTab.PROFILE ->
                      ProfileLedgerScreen(
                        state = state,
                        onToggleTheme = viewModel::toggleTheme,
                        onSwitchAccountMode = viewModel::switchAccountMode,
                        onOpenSettings = viewModel::openSettings,
                        onOpenHelpGuide = viewModel::openHelpGuide,
                        onOpenPilotLab = viewModel::openPilotLab,
                        onOpenCase = viewModel::openCase,
                        onGoCreate = { viewModel.selectTab(AppTab.CREATE) },
                        onGoMarket = { viewModel.selectTab(AppTab.MARKET) },
                        onUpdateProfile = viewModel::updateUserProfile,
                        onAddSkill = viewModel::addProfileSkill,
                        onRemoveSkill = viewModel::removeProfileSkill,
                        onUpdateCalc = viewModel::updateCalculator,
                        onSignInDemo = viewModel::signInDemo,
                        hasFloatingDock = false,
                      )
                  }
                }
              }
            }

            if (!isWideScreen) {
              TaskiBottomBar(
                activeTab = state.activeTab,
                accountMode = state.accountMode,
                onSelectTab = viewModel::selectTab,
              )
            }
          }
        }
      }

      // Animated Role Switch Transition Indicator
      RoleSwitchToastOverlay(
        visible = showRoleSwitchToast,
        mode = state.accountMode,
        modifier =
          Modifier.align(Alignment.TopCenter)
            .padding(top = 66.dp),
      )

      // Animated Milestone Confirmation Banner (publish / bid / accept / settle)
      val conf = state.actionConfirmation
      ActionConfirmationBanner(
        visible = conf != null,
        title = conf?.title.orEmpty(),
        subtitle = conf?.subtitle.orEmpty(),
        reducedMotion = state.appSettings.reducedMotion,
        onDismiss = viewModel::clearActionConfirmation,
        modifier =
          Modifier.align(Alignment.TopCenter)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth(),
      )

      // Clean Toast Snackbar
      SnackbarHost(
        hostState = snackbarHostState,
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(
              start = 16.dp,
              end = 16.dp,
              bottom = if (overlay == null && !isWideScreen) 76.dp else 16.dp,
            ),
      ) { data ->
        Surface(
          shape = RoundedCornerShape(TaskyarRadius.md),
          color = if (colors.isDark) colors.surfaceElevated else colors.navyHero,
          border = BorderStroke(1.dp, if (colors.isDark) colors.cardBorder else Color.Transparent),
          shadowElevation = 2.dp,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = if (colors.isDark) colors.tealAccent else colors.tealGlow, modifier = Modifier.size(18.dp))
            Text(
              text = data.visuals.message,
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
              fontWeight = FontWeight.Medium,
            )
          }
        }
      }
    }
  }
}

/** Clean role-specific docked bottom navigation bar with top hairline divider. */
@Composable
private fun TaskiBottomBar(
  activeTab: AppTab,
  accountMode: AccountMode,
  onSelectTab: (AppTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val isEmployee = accountMode == AccountMode.EMPLOYEE
  val actionTargetTab = if (isEmployee) AppTab.MARKET else AppTab.CREATE
  val actionSelected = activeTab == actionTargetTab

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 0.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
      HorizontalDivider(color = colors.hairline, thickness = 1.dp)
      Row(
        modifier = Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (isEmployee) {
          // EMPLOYEE NAVIGATION: امروز | بازار کار | [کشف] | کارهای من | درآمد
          BottomNavSlot(
            label = "امروز",
            icon = if (activeTab == AppTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
            selected = activeTab == AppTab.HOME,
            onClick = { onSelectTab(AppTab.HOME) },
            testTag = "nav_home",
            modifier = Modifier.weight(1f),
          )
          BottomNavSlot(
            label = "بازار کار",
            icon = if (activeTab == AppTab.MARKET) Icons.Rounded.Explore else Icons.Outlined.Explore,
            selected = activeTab == AppTab.MARKET,
            onClick = { onSelectTab(AppTab.MARKET) },
            testTag = "nav_market",
            modifier = Modifier.weight(1f),
          )
          CenterNavActionSlot(
            isEmployee = true,
            selected = actionSelected,
            onClick = { onSelectTab(actionTargetTab) },
            modifier = Modifier.weight(1f),
          )
          BottomNavSlot(
            label = "کارهای من",
            icon = if (activeTab == AppTab.MY_TASKS) Icons.Rounded.Assignment else Icons.Outlined.Assignment,
            selected = activeTab == AppTab.MY_TASKS,
            onClick = { onSelectTab(AppTab.MY_TASKS) },
            testTag = "nav_my_tasks",
            modifier = Modifier.weight(1f),
          )
          BottomNavSlot(
            label = "درآمد",
            icon = if (activeTab == AppTab.PROFILE) Icons.Rounded.Person else Icons.Outlined.Person,
            selected = activeTab == AppTab.PROFILE,
            onClick = { onSelectTab(AppTab.PROFILE) },
            testTag = "nav_profile",
            modifier = Modifier.weight(1f),
          )
        } else {
          // EMPLOYER NAVIGATION: میز کار | سفارش‌ها | [ثبت کار] | اقتصاد | حساب
          BottomNavSlot(
            label = "میز کار",
            icon = if (activeTab == AppTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
            selected = activeTab == AppTab.HOME,
            onClick = { onSelectTab(AppTab.HOME) },
            testTag = "nav_home",
            modifier = Modifier.weight(1f),
          )
          BottomNavSlot(
            label = "سفارش‌ها",
            icon = if (activeTab == AppTab.MY_TASKS) Icons.Rounded.Assignment else Icons.Outlined.Assignment,
            selected = activeTab == AppTab.MY_TASKS,
            onClick = { onSelectTab(AppTab.MY_TASKS) },
            testTag = "nav_my_tasks",
            modifier = Modifier.weight(1f),
          )
          CenterNavActionSlot(
            isEmployee = false,
            selected = actionSelected,
            onClick = { onSelectTab(actionTargetTab) },
            modifier = Modifier.weight(1f),
          )
          BottomNavSlot(
            label = "اقتصاد",
            icon = if (activeTab == AppTab.PILOT) Icons.Rounded.Analytics else Icons.Outlined.Analytics,
            selected = activeTab == AppTab.PILOT,
            onClick = { onSelectTab(AppTab.PILOT) },
            testTag = "nav_pilot",
            modifier = Modifier.weight(1f),
          )
          BottomNavSlot(
            label = "حساب",
            icon = if (activeTab == AppTab.PROFILE) Icons.Rounded.Person else Icons.Outlined.Person,
            selected = activeTab == AppTab.PROFILE,
            onClick = { onSelectTab(AppTab.PROFILE) },
            testTag = "nav_profile",
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun CenterNavActionSlot(
  isEmployee: Boolean,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val actionInteraction = remember { MutableInteractionSource() }
  Box(
    modifier =
      modifier
        .height(52.dp)
        .pressScale(actionInteraction, 0.94f)
        .testTag("nav_create")
        .clickable(
          interactionSource = actionInteraction,
          indication = null,
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    val bg by animateColorAsState(
      targetValue = if (selected) colors.tealAccent else colors.tealContainer,
      animationSpec = spring(),
      label = "bottom_action_bg",
    )
    val border by animateColorAsState(
      targetValue = if (selected) colors.tealAccent else colors.tealBorder,
      animationSpec = spring(),
      label = "bottom_action_border",
    )
    val fg =
      if (selected) (if (colors.isDark) colors.navyHeroDeep else Color.White)
      else colors.tealText
    Surface(
      shape = RoundedCornerShape(TaskyarRadius.pill),
      color = bg,
      border = BorderStroke(1.dp, border),
      modifier = Modifier.size(width = 48.dp, height = 34.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = if (isEmployee) Icons.Rounded.Search else Icons.Rounded.Add,
          contentDescription = if (isEmployee) "کشف کار جدید" else AppTab.CREATE.label,
          tint = fg,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun BottomNavSlot(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val tint by animateColorAsState(
    targetValue = if (selected) colors.tealText else colors.mutedInk,
    animationSpec = spring(),
    label = "nav_slot_tint",
  )
  val interaction = remember { MutableInteractionSource() }
  Column(
    modifier =
      modifier
        .height(52.dp)
        .pressScale(interaction, 0.94f)
        .testTag(testTag)
        .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(22.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

/** Adaptive RTL-aware NavigationRail for tablets and unfolded foldables (>= 700.dp). */
@Composable
private fun TaskyarSideRail(
  activeTab: AppTab,
  accountMode: AccountMode,
  onSelectTab: (AppTab) -> Unit,
  onToggleAccountMode: () -> Unit,
  onOpenHelpGuide: () -> Unit,
) {
  val colors = TaskyarColors.current
  val isEmployee = accountMode == AccountMode.EMPLOYEE
  NavigationRail(
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = colors.tealText,
    header = {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 14.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        TaskyarLogoMark(size = 36.dp, darkVariant = colors.isDark)
        val fabTargetTab = if (isEmployee) AppTab.MARKET else AppTab.CREATE
        val fabSelected = activeTab == fabTargetTab
        Surface(
          onClick = onToggleAccountMode,
          shape = RoundedCornerShape(TaskyarRadius.sm),
          color = colors.surfaceAlt,
          border = BorderStroke(1.dp, colors.hairline),
          modifier = Modifier.size(48.dp).testTag("rail_account_mode_toggle"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (isEmployee) Icons.Rounded.WorkOutline else Icons.Rounded.BusinessCenter,
              contentDescription = "تغییر نقش حساب (${accountMode.label})",
              tint = if (isEmployee) colors.tealText else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Surface(
          onClick = { onSelectTab(fabTargetTab) },
          shape = RoundedCornerShape(TaskyarRadius.sm),
          color = if (fabSelected) colors.tealAccent else colors.navyHero,
          modifier = Modifier.size(48.dp).testTag("nav_create"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              if (isEmployee) Icons.Rounded.Search else Icons.Rounded.Add,
              contentDescription = if (isEmployee) "کشف کار" else AppTab.CREATE.label,
              tint = if (fabSelected && colors.isDark) colors.navyHeroDeep else Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
        }
        Surface(
          onClick = onOpenHelpGuide,
          shape = RoundedCornerShape(TaskyarRadius.sm),
          color = Color.Transparent,
          modifier = Modifier.size(48.dp).testTag("rail_help_guide"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              Icons.AutoMirrored.Rounded.HelpOutline,
              contentDescription = "راهنمای تسکی",
              tint = colors.mutedInk,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    },
  ) {
    Column(
      modifier = Modifier.verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(Modifier.height(8.dp))
      val railTabs =
        if (isEmployee) listOf(AppTab.HOME, AppTab.MARKET, AppTab.MY_TASKS, AppTab.PROFILE)
        else listOf(AppTab.HOME, AppTab.MY_TASKS, AppTab.PILOT, AppTab.PROFILE)
      railTabs.forEach { tab ->
        val selected = activeTab == tab
        val icon =
          when (tab) {
            AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
            AppTab.MARKET -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
            AppTab.MY_TASKS -> if (selected) Icons.Rounded.Assignment else Icons.Outlined.Assignment
            AppTab.PILOT -> if (selected) Icons.Rounded.Analytics else Icons.Outlined.Analytics
            AppTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
            AppTab.CREATE -> Icons.Rounded.Add
          }
        val tabShortLabel =
          when (tab) {
            AppTab.HOME -> if (isEmployee) "امروز" else "میز کار"
            AppTab.MY_TASKS -> if (isEmployee) "کارهای من" else "سفارش‌ها"
            AppTab.PROFILE -> if (isEmployee) "درآمد" else "حساب"
            else -> tab.label
          }
        NavigationRailItem(
          selected = selected,
          onClick = { onSelectTab(tab) },
          modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
          icon = { Icon(icon, contentDescription = tabShortLabel) },
          label = {
            Text(
              text = tabShortLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
            )
          },
          colors =
            NavigationRailItemDefaults.colors(
              selectedIconColor = colors.tealText,
              selectedTextColor = colors.tealText,
              indicatorColor = colors.tealContainer,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
      }
      Spacer(Modifier.height(12.dp))
    }
  }
}
