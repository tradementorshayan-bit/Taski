package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.AccountMode
import com.example.model.RiskLevel
import com.example.model.SkipReason
import com.example.model.TaskMode
import com.example.model.WorkspaceKind
import com.example.viewmodel.MyTasksSegment
import com.example.viewmodel.OverlayRoute
import com.example.viewmodel.TaskyarViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `taskyar core flows mutate state properly`() {
    val vm = TaskyarViewModel()

    // 1. Submit private bid & verify applied tracking + withdraw
    vm.submitProposal("mkt_excel_20", 340_000L, "امروز ساعت ۱۹:۳۰", "آماده انجام")
    val afterBid = vm.uiState.value.cases.first { it.id == "mkt_excel_20" }
    assertTrue(afterBid.hasUserSubmittedProposal)
    assertEquals(340_000L, afterBid.userProposalAmountToman)

    vm.withdrawProposal("mkt_excel_20")
    val afterWithdraw = vm.uiState.value.cases.first { it.id == "mkt_excel_20" }
    assertFalse(afterWithdraw.hasUserSubmittedProposal)

    // 2. Ask question adds visible messages
    vm.askQuestionOnCase("mkt_excel_20", "قالب فایل چیست؟")
    val afterQuestion = vm.uiState.value.cases.first { it.id == "mkt_excel_20" }
    assertTrue(afterQuestion.messages.size >= 2)

    // 3. Accept v2 change request updates version and gross amount
    vm.resolveChangeRequest("case_sales_file_20", accept = true)
    val afterV2 = vm.uiState.value.cases.first { it.id == "case_sales_file_20" }
    assertEquals(2, afterV2.agreementVersion)
    assertEquals(500_000L, afterV2.grossToman)

    // 4. Skip and restore works
    vm.skipCaseWithReason("mkt_subtitle_8m", SkipReason.LOW_PAY)
    assertEquals(SkipReason.LOW_PAY, vm.uiState.value.cases.first { it.id == "mkt_subtitle_8m" }.skippedReason)
    vm.restoreSkippedCase("mkt_subtitle_8m")
    assertEquals(null, vm.uiState.value.cases.first { it.id == "mkt_subtitle_8m" }.skippedReason)

    // 5. Risk classification blocks red-flag keyword
    vm.updateCreateDraft { it.copy(rawRequest = "درخواست ثبت نظر جعلی") }
    assertEquals(RiskLevel.RED, vm.classifyRisk(vm.uiState.value.createDraft))

    // 6. Theme toggle flips state
    assertFalse(vm.uiState.value.isDarkTheme)
    vm.toggleTheme()
    assertTrue(vm.uiState.value.isDarkTheme)
  }

  @Test
  fun `account mode switching profile and settings flows work`() {
    val vm = TaskyarViewModel()

    // 1. Account mode switching syncs MyTasksSegment
    assertEquals(AccountMode.EMPLOYER, vm.uiState.value.accountMode)
    assertEquals(MyTasksSegment.DELEGATED, vm.uiState.value.myTasksSegment)
    vm.switchAccountMode(AccountMode.EMPLOYEE)
    assertEquals(AccountMode.EMPLOYEE, vm.uiState.value.accountMode)
    assertEquals(MyTasksSegment.TAKEN, vm.uiState.value.myTasksSegment)
    vm.toggleAccountMode()
    assertEquals(AccountMode.EMPLOYER, vm.uiState.value.accountMode)
    assertEquals(MyTasksSegment.DELEGATED, vm.uiState.value.myTasksSegment)

    // 2. Profile editing & validation
    vm.updateUserProfile(
      displayName = "سارا کاظمی",
      roleTagline = "تدوینگر محتوا",
      cityZone = "شیراز • مرکز",
      email = "sara.demo@taskyar.ir",
      bio = "همکاری آنلاین",
      hourlyFloorK = 220,
      freeUntilHourDefault = 20,
      defaultWorkspace = WorkspaceKind.PERSONAL,
    )
    assertEquals("سارا کاظمی", vm.uiState.value.userProfile.displayName)
    assertEquals(220, vm.uiState.value.userProfile.hourlyFloorK)
    assertEquals(WorkspaceKind.PERSONAL, vm.uiState.value.userProfile.defaultWorkspace)

    // 3. Skills add & remove
    vm.addProfileSkill("تدوین ویدیو")
    assertTrue(vm.uiState.value.userProfile.skills.contains("تدوین ویدیو"))
    vm.removeProfileSkill("تدوین ویدیو")
    assertFalse(vm.uiState.value.userProfile.skills.contains("تدوین ویدیو"))

    // 4. Settings update propagates to blank CreateDraft default mode
    vm.updateAppSettings { it.copy(defaultTaskMode = TaskMode.IN_PERSON, compactCards = true, reducedMotion = true) }
    assertTrue(vm.uiState.value.appSettings.compactCards)
    assertTrue(vm.uiState.value.appSettings.reducedMotion)
    assertEquals(TaskMode.IN_PERSON, vm.uiState.value.createDraft.mode)

    // 5. Sign out & sign back in demo session
    vm.signOutDemo()
    assertTrue(vm.uiState.value.isSignedOutDemo)
    vm.signInDemo()
    assertFalse(vm.uiState.value.isSignedOutDemo)

    // 6. Reset demo data preserves theme while restoring defaults
    vm.toggleTheme()
    vm.resetDemoData()
    assertTrue(vm.uiState.value.isDarkTheme)
    assertFalse(vm.uiState.value.appSettings.compactCards)
    assertEquals("مریم رحیمی", vm.uiState.value.userProfile.displayName)

    // 7. Help Guide overlay opens and navigates back cleanly
    vm.openHelpGuide()
    assertEquals(OverlayRoute.HelpGuide, vm.uiState.value.overlayRoute)
    vm.navigateBack()
    assertEquals(null, vm.uiState.value.overlayRoute)
  }

  @Test
  fun `role switch redirects incompatible tabs and emits confirmations`() {
    val vm = TaskyarViewModel()

    // Switching from EMPLOYER on PILOT/CREATE redirects to HOME
    vm.selectTab(com.example.viewmodel.AppTab.PILOT)
    vm.switchAccountMode(AccountMode.EMPLOYEE)
    assertEquals(com.example.viewmodel.AppTab.HOME, vm.uiState.value.activeTab)
    assertTrue(vm.uiState.value.roleSwitchToken > 0)

    // Switching from EMPLOYEE on MARKET redirects to HOME
    vm.selectTab(com.example.viewmodel.AppTab.MARKET)
    vm.switchAccountMode(AccountMode.EMPLOYER)
    assertEquals(com.example.viewmodel.AppTab.HOME, vm.uiState.value.activeTab)

    // Proposal submission emits ActionConfirmation and clearing dismisses it
    vm.submitProposal("mkt_excel_20", 340_000L, "امروز ساعت ۱۹", "آماده")
    assertTrue(vm.uiState.value.actionConfirmation != null)
    vm.clearActionConfirmation()
    assertEquals(null, vm.uiState.value.actionConfirmation)
  }
}
