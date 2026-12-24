package com.example.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.example.data.TaskyarSeedData
import com.example.model.AccountMode
import com.example.model.AgreementClause
import com.example.model.AppSettings
import com.example.model.AssignmentMethod
import com.example.model.CaseMessage
import com.example.model.CommitmentType
import com.example.model.ComplexityLevel
import com.example.model.DisputeStatus
import com.example.model.DoerSkillLevel
import com.example.model.ExecutionStatus
import com.example.model.LedgerEntry
import com.example.model.PaymentStatus
import com.example.model.PilotWeekItem
import com.example.model.Proposal
import com.example.model.RiskLevel
import com.example.model.SkipReason
import com.example.model.TaskCase
import com.example.model.TaskMode
import com.example.model.TaskTemplate
import com.example.model.UserProfile
import com.example.model.UserRoleInCase
import com.example.model.WorkspaceKind
import com.example.ui.util.calculateCommission
import com.example.ui.util.formatToman
import com.example.ui.util.toPersianNumber
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTab(val label: String) {
  HOME("خانه"),
  MARKET("بازار کار"),
  CREATE("سپردن کار"),
  MY_TASKS("کارهای من"),
  PILOT("اقتصاد"),
  PROFILE("درآمد و حساب"),
}

@Immutable
data class ActionConfirmation(
  val id: Int,
  val title: String,
  val subtitle: String,
)

enum class MyTasksSegment(val label: String) {
  DELEGATED("سپرده‌ام"),
  TAKEN("گرفته‌ام"),
  APPLIED("پیشنهادهایم"),
}

sealed interface OverlayRoute {
  data class CaseDetail(val caseId: String) : OverlayRoute
  data object PilotLab : OverlayRoute
  data object Settings : OverlayRoute
  data object HelpGuide : OverlayRoute
}

@Immutable
data class CreateDraft(
  val rawRequest: String = "",
  val selectedTemplateId: String? = null,
  val title: String = "",
  val mode: TaskMode = TaskMode.ONLINE,
  val commitmentType: CommitmentType = CommitmentType.RESULT,
  val assignmentMethod: AssignmentMethod = AssignmentMethod.PRIVATE_BID,
  val deadlineHour: Int = 20,
  val durationMinutes: Int = 90,
  val grossToman: Long = 350_000L,
  val passThroughToman: Long = 0L,
  val passThroughLabel: String = "",
  val unsuccessfulFeeToman: Long = 50_000L,
  val locationZone: String = "دورکاری (بدون نیاز به نشانی)",
  val hasVenueConsent: Boolean = false,
  val workspace: WorkspaceKind = WorkspaceKind.PERSONAL,
  val clauses: List<AgreementClause> = emptyList(),
  val attachments: List<String> = emptyList(),
  val linkedFromTaskId: String? = null,
  val step: Int = 0,
)

@Immutable
data class TaskyarUiState(
  val activeTab: AppTab = AppTab.HOME,
  val overlayRoute: OverlayRoute? = null,
  val isDarkTheme: Boolean = false,
  val accountMode: AccountMode = AccountMode.EMPLOYER,
  val userProfile: UserProfile = UserProfile(),
  val appSettings: AppSettings = AppSettings(),
  val isSignedOutDemo: Boolean = false,
  val currentWorkspace: WorkspaceKind = WorkspaceKind.ALL,
  val cases: List<TaskCase> = TaskyarSeedData.initialCases,
  val ledger: List<LedgerEntry> = TaskyarSeedData.initialLedger,
  val pilotWeeks: List<PilotWeekItem> = TaskyarSeedData.pilotWeeks,
  // Marketplace filters
  val marketModeFilter: TaskMode? = null,
  val marketFreeUntilHour: Int = 23,
  val marketMinNetToman: Long = 0L,
  val marketSearchQuery: String = "",
  val marketShowSkipped: Boolean = false,
  // My Tasks filter
  val myTasksSegment: MyTasksSegment = MyTasksSegment.DELEGATED,
  // Create Task draft
  val createDraft: CreateDraft = CreateDraft(),
  // Ephemeral feedback
  val snackbarMessage: String? = null,
  val actionConfirmation: ActionConfirmation? = null,
  val roleSwitchToken: Int = 0,
  // Live Doer Hourly Net Calculator (Page 20)
  val calcWageK: Float = 350f,
  val calcHours: Float = 2f,
  val calcPersonalCostK: Float = 8f,
  val calcExtraRevisionHours: Float = 0f,
  // Live Unit Economics Simulator (Pilot Lab)
  val simCommissionPercent: Int = 12,
  val simExtraSupportMinutes: Int = 0,
)

class TaskyarViewModel : ViewModel() {

  private val idSequence = AtomicInteger(1000)
  private fun nextId(prefix: String): String = "${prefix}_${idSequence.incrementAndGet()}"
  private fun confirmation(title: String, subtitle: String) =
    ActionConfirmation(id = idSequence.incrementAndGet(), title = title, subtitle = subtitle)

  private val _uiState = MutableStateFlow(TaskyarUiState())
  val uiState: StateFlow<TaskyarUiState> = _uiState.asStateFlow()

  fun toggleTheme() {
    _uiState.update {
      val next = !it.isDarkTheme
      it.copy(
        isDarkTheme = next,
        snackbarMessage = if (next) "پوستهٔ شب (سرمه‌ای گرافیتی) فعال شد" else "پوستهٔ روز فعال شد",
      )
    }
  }

  fun switchAccountMode(mode: AccountMode) {
    _uiState.update { state ->
      if (state.accountMode == mode) return@update state
      val nextSegment =
        if (mode == AccountMode.EMPLOYER) MyTasksSegment.DELEGATED
        else MyTasksSegment.TAKEN
      val nextTab =
        when {
          mode == AccountMode.EMPLOYER && state.activeTab == AppTab.MARKET -> AppTab.HOME
          mode == AccountMode.EMPLOYEE && (state.activeTab == AppTab.CREATE || state.activeTab == AppTab.PILOT) -> AppTab.HOME
          else -> state.activeTab
        }
      state.copy(
        accountMode = mode,
        myTasksSegment = nextSegment,
        activeTab = nextTab,
        roleSwitchToken = state.roleSwitchToken + 1,
      )
    }
  }

  fun clearActionConfirmation() {
    _uiState.update { it.copy(actionConfirmation = null) }
  }

  fun toggleAccountMode() {
    val next = if (_uiState.value.accountMode == AccountMode.EMPLOYER) AccountMode.EMPLOYEE else AccountMode.EMPLOYER
    switchAccountMode(next)
  }

  fun updateUserProfile(
    displayName: String,
    roleTagline: String,
    cityZone: String,
    email: String,
    bio: String,
    hourlyFloorK: Int,
    freeUntilHourDefault: Int,
    defaultWorkspace: WorkspaceKind,
  ) {
    val cleanName = displayName.trim().ifBlank { "مریم رحیمی" }
    _uiState.update { state ->
      state.copy(
        userProfile =
          state.userProfile.copy(
            displayName = cleanName,
            roleTagline = roleTagline.trim().ifBlank { state.userProfile.roleTagline },
            cityZone = cityZone.trim().ifBlank { state.userProfile.cityZone },
            email = email.trim().ifBlank { state.userProfile.email },
            bio = bio.trim(),
            hourlyFloorK = hourlyFloorK.coerceIn(60, 800),
            freeUntilHourDefault = freeUntilHourDefault.coerceIn(17, 23),
            defaultWorkspace = defaultWorkspace,
          ),
        snackbarMessage = "تغییرات پروفایل به‌صورت محلی ذخیره شد.",
      )
    }
  }

  fun addProfileSkill(skill: String) {
    val clean = skill.trim()
    if (clean.isEmpty()) return
    _uiState.update { state ->
      if (state.userProfile.skills.any { it.equals(clean, ignoreCase = true) }) return@update state
      state.copy(
        userProfile = state.userProfile.copy(skills = state.userProfile.skills + clean),
        snackbarMessage = "مهارت «$clean» به پروفایل اضافه شد.",
      )
    }
  }

  fun removeProfileSkill(skill: String) {
    _uiState.update { state ->
      state.copy(
        userProfile = state.userProfile.copy(skills = state.userProfile.skills.filterNot { it == skill }),
        snackbarMessage = "مهارت «$skill» حذف شد.",
      )
    }
  }

  fun updateAppSettings(transform: (AppSettings) -> AppSettings) {
    _uiState.update { state ->
      val next = transform(state.appSettings)
      val updatedDraft =
        if (state.createDraft.rawRequest.isBlank() && state.createDraft.selectedTemplateId == null) {
          state.createDraft.copy(
            mode = next.defaultTaskMode,
            locationZone =
              if (next.defaultTaskMode == TaskMode.ONLINE) "دورکاری (بدون نیاز به نشانی)"
              else "محدودهٔ هماهنگ‌شده (نشانی دقیق پس از توافق)",
          )
        } else state.createDraft
      state.copy(appSettings = next, createDraft = updatedDraft)
    }
  }

  fun resetDemoData() {
    _uiState.update {
      TaskyarUiState(
        isDarkTheme = it.isDarkTheme,
        activeTab = AppTab.PROFILE,
        snackbarMessage = "داده‌های نسخهٔ آزمایشی محلی به حالت اولیه بازنشانی شدند.",
      )
    }
  }

  fun signOutDemo() {
    _uiState.update {
      it.copy(
        isSignedOutDemo = true,
        overlayRoute = null,
        activeTab = AppTab.PROFILE,
        snackbarMessage = "نشست آزمایشی بسته شد. هر زمان می‌توانید دوباره وارد شوید.",
      )
    }
  }

  fun signInDemo() {
    _uiState.update {
      it.copy(
        isSignedOutDemo = false,
        snackbarMessage = "دوباره به حساب آزمایشی ${it.userProfile.displayName} وارد شدید.",
      )
    }
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(activeTab = tab, overlayRoute = null) }
  }

  fun openCase(caseId: String) {
    _uiState.update { it.copy(overlayRoute = OverlayRoute.CaseDetail(caseId)) }
  }

  fun openPilotLab() {
    _uiState.update { it.copy(overlayRoute = OverlayRoute.PilotLab) }
  }

  fun openSettings() {
    _uiState.update { it.copy(overlayRoute = OverlayRoute.Settings) }
  }

  fun openHelpGuide() {
    _uiState.update { it.copy(overlayRoute = OverlayRoute.HelpGuide) }
  }

  fun navigateBack() {
    _uiState.update { it.copy(overlayRoute = null) }
  }

  fun setWorkspace(workspace: WorkspaceKind) {
    _uiState.update { it.copy(currentWorkspace = workspace) }
  }

  fun setMyTasksSegment(segment: MyTasksSegment) {
    _uiState.update { it.copy(myTasksSegment = segment) }
  }

  fun clearSnackbar() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  fun showMessage(msg: String) {
    _uiState.update { it.copy(snackbarMessage = msg) }
  }

  // Marketplace Filters
  fun setMarketModeFilter(mode: TaskMode?) {
    _uiState.update { it.copy(marketModeFilter = mode) }
  }

  fun setMarketFreeUntilHour(hour: Int) {
    _uiState.update { it.copy(marketFreeUntilHour = hour) }
  }

  fun setMarketMinNet(minNet: Long) {
    _uiState.update { it.copy(marketMinNetToman = minNet) }
  }

  fun setMarketQuery(query: String) {
    _uiState.update { it.copy(marketSearchQuery = query) }
  }

  fun toggleMarketShowSkipped() {
    _uiState.update { it.copy(marketShowSkipped = !it.marketShowSkipped) }
  }

  fun restoreSkippedCase(caseId: String) {
    _uiState.update { state ->
      state.copy(
        cases = state.cases.map { if (it.id == caseId) it.copy(skippedReason = null) else it },
        snackbarMessage = "این کار دوباره به بازار کار بازگردانده شد.",
      )
    }
  }

  // Doer Actions on Open Market Tasks
  fun submitProposal(caseId: String, bidToman: Long, etaText: String, note: String) {
    val newProposal =
      Proposal(
        id = nextId("prop"),
        doerName = "شما",
        skillTitle = "پروفایل شما",
        skillLevel = DoerSkillLevel.EXPERIENCED,
        recentOnTimeText = "۹ تحویل به‌موقع از ۱۰ تعهد اخیر",
        bidToman = bidToman,
        deliveryEta = etaText.ifBlank { "امروز طبق موعد" },
        note = note.ifBlank { "شرایط توافق و معیار تحویل را مطالعه کرده‌ام و آماده‌ام." },
      )
    _uiState.update { state ->
      val target = state.cases.find { it.id == caseId }
      val isFixed = target?.assignmentMethod == AssignmentMethod.FIXED_PRICE
      val updated =
        state.cases.map { c ->
          if (c.id == caseId) {
            val cleanedProps = c.proposals.filterNot { it.doerName == "شما" }
            c.copy(
              proposals = listOf(newProposal) + cleanedProps,
              hasUserSubmittedProposal = !isFixed,
              userProposalAmountToman = if (isFixed) null else bidToman,
              roleInCase = if (isFixed) UserRoleInCase.DOER else c.roleInCase,
              executionStatus = if (isFixed) ExecutionStatus.IN_PROGRESS else c.executionStatus,
              assignedDoerName = if (isFixed) "شما" else c.assignedDoerName,
              nextActionLabel =
                if (isFixed) "خروجی را تحویل بده"
                else "پیشنهاد تو (${bidToman.formatToman()}) در انتظار تأیید است",
              versionHistory =
                c.versionHistory +
                  (if (isFixed) "قبول قطعی توسط شما با مبلغ ${bidToman.formatToman()}"
                  else "پیشنهاد شما با مبلغ ${bidToman.formatToman()} ثبت شد"),
            )
          } else c
        }
      val msg =
        if (isFixed) "کار با قیمت قطعی به تو واگذار شد و به «کارهای من ← گرفته‌ام» رفت."
        else "پیشنهادت ثبت شد! وضعیت آن در «کارهای من ← پیشنهادهایم» قابل پیگیری است."
      state.copy(
        cases = updated,
        actionConfirmation =
          confirmation(
            title = if (isFixed) "کار به شما واگذار شد" else "پیشنهاد شما ثبت شد",
            subtitle = if (isFixed) "از بخش کارهای من می‌توانید خروجی را تحویل دهید." else "مبلغ ${bidToman.formatToman()} در صف بررسی کارفرما قرار گرفت.",
          ),
        snackbarMessage = msg,
      )
    }
  }

  fun withdrawProposal(caseId: String) {
    _uiState.update { state ->
      state.copy(
        cases =
          state.cases.map { c ->
            if (c.id == caseId) {
              c.copy(
                proposals = c.proposals.filterNot { it.doerName == "شما" },
                hasUserSubmittedProposal = false,
                userProposalAmountToman = null,
                nextActionLabel = "پیشنهاد می‌دم",
              )
            } else c
          },
        snackbarMessage = "پیشنهاد تو پس گرفته شد.",
      )
    }
  }

  fun askQuestionOnCase(caseId: String, question: String) {
    val clean = question.trim()
    if (clean.isEmpty()) return
    val userMsg =
      CaseMessage(
        id = nextId("msg"),
        senderName = "شما",
        isFromMe = true,
        text = clean,
        timeLabel = "همین الان",
      )
    val autoReply =
      CaseMessage(
        id = nextId("msg_reply"),
        senderName = "پاسخ خودکار سفارش‌دهنده",
        isFromMe = false,
        text = "پیامت دریافت شد. همه ورودی‌های اصلی مطابق نمونه آماده است؛ جزئیات فایل پس از تأیید توافق باز می‌شود.",
        timeLabel = "همین الان",
      )
    _uiState.update { state ->
      state.copy(
        cases =
          state.cases.map { c ->
            if (c.id == caseId) {
              c.copy(
                questionsAsked = c.questionsAsked + clean,
                messages = c.messages + userMsg + autoReply,
              )
            } else c
          },
        snackbarMessage = "پیام در گفت‌وگوی پرونده ثبت شد و پاسخ نمایش داده می‌شود.",
      )
    }
  }

  fun sendCaseMessage(caseId: String, text: String) {
    askQuestionOnCase(caseId, text)
  }

  fun addAttachmentToCase(caseId: String, fileName: String) {
    _uiState.update { state ->
      state.copy(
        cases =
          state.cases.map { c ->
            if (c.id == caseId && !c.attachments.contains(fileName)) {
              c.copy(attachments = c.attachments + fileName)
            } else c
          },
        snackbarMessage = "پیوست «$fileName» به پرونده اضافه شد.",
      )
    }
  }

  fun skipCaseWithReason(caseId: String, reason: SkipReason) {
    _uiState.update { state ->
      state.copy(
        cases = state.cases.map { c -> if (c.id == caseId) c.copy(skippedReason = reason) else c },
        snackbarMessage = "ثبت شد (${reason.label}). از بخش «کنارگذاشته‌شده‌ها» قابل بازگردانی است.",
      )
    }
  }

  // Case Workspace Actions
  fun resolveChangeRequest(caseId: String, accept: Boolean) {
    _uiState.update { state ->
      var message = ""
      val updated =
        state.cases.map { c ->
          val cr = c.pendingChangeRequest ?: return@map c
          if (c.id != caseId) return@map c
          if (accept) {
            val newGross = c.grossToman + cr.addedAmountToman
            val newDeadlineHour = (c.deadlineHour + cr.addedHours).coerceAtMost(24)
            val newHistory =
              c.versionHistory +
                "نسخهٔ ${cr.versionTarget.toPersianNumber()} — تأیید دوطرفه • مبلغ ${newGross.formatToman()} • تحویل تا ساعت ${newDeadlineHour.toPersianNumber()}:۰۰ • ${cr.summary}"
            message = "نسخهٔ ${cr.versionTarget.toPersianNumber()} تأیید شد. سابقهٔ نسخهٔ قبل محفوظ است."
            c.copy(
              agreementVersion = cr.versionTarget,
              grossToman = newGross,
              deadlineHour = newDeadlineHour,
              deadlineLabel = "امروز ساعت ${newDeadlineHour.toPersianNumber()}:۰۰",
              pendingChangeRequest = cr.copy(status = "accepted"),
              versionHistory = newHistory,
              nextActionLabel = "نسخهٔ ${cr.versionTarget.toPersianNumber()} فعال است — تحویل را بررسی کن",
            )
          } else {
            message = "درخواست تغییر رد شد و توافق نسخهٔ ${c.agreementVersion.toPersianNumber()} همچنان معتبر است."
            c.copy(
              pendingChangeRequest = cr.copy(status = "rejected"),
              versionHistory =
                c.versionHistory + "درخواست تغییر به نسخهٔ ${cr.versionTarget.toPersianNumber()} رد شد (نسخهٔ قبل پابرجاست)",
            )
          }
        }
      state.copy(cases = updated, snackbarMessage = message)
    }
  }

  fun resolveIncompleteInput(caseId: String, choice: String) {
    _uiState.update { state ->
      val updated =
        state.cases.map { c ->
          if (c.id == caseId && c.incompleteInput != null) {
            c.copy(incompleteInput = c.incompleteInput.copy(resolvedChoice = choice))
          } else c
        }
      val msg =
        if (choice == "completed") "ورودی ناقص تکمیل می‌شود و فقط بخش وابسته از توقف خارج شد."
        else "پذیرش ردیف‌های علامت‌خورده بدون حدس‌زدن داده ثبت شد."
      state.copy(cases = updated, snackbarMessage = msg)
    }
  }

  fun toggleBranchSlotVerification(caseId: String, slotId: String) {
    _uiState.update { state ->
      val updated =
        state.cases.map { c ->
          if (c.id != caseId) return@map c
          val newSlots =
            c.slots.map { slot ->
              if (slot.id == slotId) slot.copy(isVerified = !slot.isVerified, isDisputed = false)
              else slot
            }
          c.copy(slots = newSlots)
        }
      state.copy(cases = updated, snackbarMessage = "وضعیت تأیید این شعبه به‌صورت مستقل به‌روزرسانی شد.")
    }
  }

  fun toggleBranchSlotDispute(caseId: String, slotId: String) {
    _uiState.update { state ->
      val updated =
        state.cases.map { c ->
          if (c.id != caseId) return@map c
          val newSlots =
            c.slots.map { slot ->
              if (slot.id == slotId) slot.copy(isDisputed = !slot.isDisputed, isVerified = false)
              else slot
            }
          val anyDisputed = newSlots.any { it.isDisputed }
          c.copy(
            slots = newSlots,
            disputeStatus = if (anyDisputed) DisputeStatus.HUMAN_REVIEW else DisputeStatus.NONE,
          )
        }
      state.copy(
        cases = updated,
        snackbarMessage = "اختلاف روی این شعبه جدا نگه داشته شد؛ پرداخت دو شعبهٔ دیگر متوقف نمی‌شود.",
      )
    }
  }

  fun acceptProposal(caseId: String, proposalId: String) {
    _uiState.update { state ->
      var chosenName = ""
      val updated =
        state.cases.map { c ->
          if (c.id != caseId) return@map c
          val props = c.proposals.map { it.copy(isAccepted = it.id == proposalId) }
          val winner = props.find { it.id == proposalId }
          chosenName = winner?.doerName ?: ""
          c.copy(
            proposals = props,
            assignedDoerName = winner?.doerName,
            grossToman = winner?.bidToman ?: c.grossToman,
            executionStatus = ExecutionStatus.READY,
            roleInCase = UserRoleInCase.REQUESTER,
            nextActionLabel = "تأمین وجه و شروع کار",
            versionHistory =
              c.versionHistory + "انتخاب ${winner?.doerName} با مبلغ ${(winner?.bidToman ?: c.grossToman).formatToman()}",
          )
        }
      state.copy(cases = updated, snackbarMessage = "$chosenName انتخاب شد. توافق آمادهٔ شروع است.")
    }
  }

  fun acceptDelivery(caseId: String) {
    _uiState.update { state ->
      val target = state.cases.find { it.id == caseId }
      val updated =
        state.cases.map { c ->
          if (c.id == caseId) {
            c.copy(
              executionStatus = ExecutionStatus.ACCEPTED,
              paymentStatus = PaymentStatus.PAYABLE,
              nextActionLabel = "تأیید واریز و بستن پرونده",
            )
          } else c
        }
      val newLedger =
        if (target != null && state.ledger.none { it.caseId == target.id && it.paymentStatus == PaymentStatus.PAYABLE }) {
          listOf(
            LedgerEntry(
              id = nextId("led"),
              caseId = target.id,
              title = "${target.title} (پذیرفته‌شده)",
              dateLabel = "همین الان",
              grossToman = target.grossToman,
              commissionToman = calculateCommission(target.grossToman, target.commissionPercent),
              passThroughToman = target.passThroughExpenseToman,
              paymentStatus = PaymentStatus.PAYABLE,
              isIncoming = target.roleInCase == UserRoleInCase.DOER,
            )
          ) + state.ledger
        } else state.ledger
      state.copy(
        cases = updated,
        ledger = newLedger,
        actionConfirmation =
          confirmation(
            title = "تحویل پذیرفته شد",
            subtitle = "اجرا «پذیرفته‌شده» و مبلغ در صورت‌حساب «قابل تسویه» ثبت شد.",
          ),
        snackbarMessage = "تحویل پذیرفته شد! اجرا «پذیرفته‌شده» و پول «قابل تسویه» ثبت شد.",
      )
    }
  }

  fun confirmSettlement(caseId: String) {
    _uiState.update { state ->
      val updated =
        state.cases.map { c ->
          if (c.id == caseId) {
            c.copy(
              executionStatus = ExecutionStatus.CLOSED,
              paymentStatus = PaymentStatus.CONFIRMED,
              nextActionLabel = "پرونده بسته شد • ثبت دوباره",
            )
          } else c
        }
      val updatedLedger =
        state.ledger.map { l ->
          if (l.caseId == caseId && l.paymentStatus == PaymentStatus.PAYABLE) {
            l.copy(paymentStatus = PaymentStatus.CONFIRMED, dateLabel = "تسویه‌شده همین الان")
          } else l
        }
      state.copy(
        cases = updated,
        ledger = updatedLedger,
        actionConfirmation =
          confirmation(
            title = "واریز تأیید و پرونده بسته شد",
            subtitle = "رسید تفکیکی در صورت‌حساب شما ثبت شد.",
          ),
        snackbarMessage = "واریز تأیید شد و رسید تفکیکی در صورت‌حساب ثبت گردید.",
      )
    }
  }

  fun requestStructuredRevision(caseId: String, clauseName: String, note: String) {
    _uiState.update { state ->
      val updated =
        state.cases.map { c ->
          if (c.id == caseId) {
            c.copy(
              executionStatus = ExecutionStatus.IN_PROGRESS,
              disputeStatus = DisputeStatus.REVISION_REQUESTED,
              revisionCountUsed = c.revisionCountUsed + 1,
              nextActionLabel = "منتظر نسخهٔ اصلاح‌شده",
              versionHistory = c.versionHistory + "اصلاح مستدل روی بند «$clauseName»: $note",
            )
          } else c
        }
      state.copy(
        cases = updated,
        snackbarMessage = "درخواست اصلاح با ارجاع به بند «$clauseName» ثبت شد.",
      )
    }
  }

  fun submitDeliveryByDoer(caseId: String, note: String) {
    _uiState.update { state ->
      val updated =
        state.cases.map { c ->
          if (c.id == caseId) {
            c.copy(
              executionStatus = ExecutionStatus.DELIVERED,
              deliveryNote = note.ifBlank { "خروجی مطابق معیارهای پذیرش آماده و بارگذاری شد." },
              nextActionLabel = "در انتظار بررسی سفارش‌دهنده",
            )
          } else c
        }
      state.copy(
        cases = updated,
        snackbarMessage = "خروجی ثبت شد! وضعیت پول تا پذیرش خریدار جداگانه پیگیری می‌شود.",
      )
    }
  }

  fun reportSafetyStop(caseId: String, reason: String) {
    _uiState.update { state ->
      val updated =
        state.cases.map { c ->
          if (c.id == caseId) {
            c.copy(
              disputeStatus = DisputeStatus.SAFETY_STOP,
              nextActionLabel = "توقف ایمنی فعال — در اولویت بررسی انسانی",
              versionHistory = c.versionHistory + "توقف ایمنی محرمانه ثبت شد (قطع ارتباط مستقیم): $reason",
            )
          } else c
        }
      state.copy(
        cases = updated,
        snackbarMessage = "توقف ایمنی محرمانه ثبت شد و پرونده در اولویت بررسی قرار گرفت.",
      )
    }
  }

  fun createLinkedTaskFromCase(sourceCase: TaskCase) {
    val draft =
      CreateDraft(
        rawRequest = "ادامهٔ خروجی «${sourceCase.title}» — صرفاً فایل‌های انتخابی و استاندارد نام‌گذاری منتقل می‌شوند.",
        title = "تکمیل مرحلهٔ بعد: ${sourceCase.title}",
        mode = TaskMode.ONLINE,
        commitmentType = CommitmentType.RESULT,
        assignmentMethod = AssignmentMethod.PRIVATE_BID,
        deadlineHour = 21,
        durationMinutes = 90,
        grossToman = 350_000L,
        locationZone = "دورکاری (بدون نیاز به نشانی)",
        workspace = sourceCase.workspace,
        attachments = listOf("فایل‌های تأییدشده مرحلهٔ قبل"),
        clauses =
          listOf(
            AgreementClause("ورودی امن", "فقط فایل‌های تأییدشده منتقل شدند؛ پیام‌ها، شماره و بودجهٔ نفر قبلی خصوصی می‌مانند."),
            AgreementClause("پذیرش", "مطابقت شناسه‌ها با فایل‌های انتخابی و بدون دادهٔ حدسی."),
          ),
        linkedFromTaskId = sourceCase.id,
        step = 1,
      )
    _uiState.update {
      it.copy(
        createDraft = draft,
        activeTab = AppTab.CREATE,
        overlayRoute = null,
        snackbarMessage = "پیش‌نویس کار بعدی با انتقال امن خروجی ساخته شد.",
      )
    }
  }

  // Create Task 5-Step Wizard
  fun startCreateWithTemplate(template: TaskTemplate) {
    _uiState.update {
      it.copy(
        createDraft =
          CreateDraft(
            rawRequest = template.exampleRequest,
            selectedTemplateId = template.id,
            title = template.title,
            mode = template.mode,
            commitmentType = template.commitmentType,
            assignmentMethod =
              if (template.mode == TaskMode.ONLINE && template.suggestedGrossToman <= 350_000L)
                AssignmentMethod.PRIVATE_BID
              else AssignmentMethod.FIXED_PRICE,
            deadlineHour = template.defaultDeadlineHour,
            durationMinutes = template.suggestedDurationMinutes,
            grossToman = template.suggestedGrossToman,
            unsuccessfulFeeToman = template.unsuccessfulVisitFeeToman,
            locationZone =
              if (template.mode == TaskMode.ONLINE) "دورکاری (بدون نیاز به نشانی)"
              else "محدودهٔ هماهنگ‌شده (نشانی دقیق پس از توافق)",
            clauses = template.defaultClauses,
            workspace =
              if (template.family.contains("فروشگاه") || template.family.contains("بازدید"))
                WorkspaceKind.SHOP_MARYAM
              else WorkspaceKind.PERSONAL,
            step = 1,
          ),
        activeTab = AppTab.CREATE,
        overlayRoute = null,
      )
    }
  }

  fun updateCreateDraft(transform: (CreateDraft) -> CreateDraft) {
    _uiState.update { state ->
      val next = transform(state.createDraft)
      val autoZone =
        if (next.mode != state.createDraft.mode) {
          if (next.mode == TaskMode.ONLINE) "دورکاری (بدون نیاز به نشانی)"
          else "محدودهٔ هماهنگ‌شده (نشانی دقیق پس از توافق)"
        } else next.locationZone
      val autoTitle =
        if (next.step == 1 && next.title.isBlank() && next.rawRequest.isNotBlank()) {
          next.rawRequest.take(42)
        } else next.title
      state.copy(createDraft = next.copy(locationZone = autoZone, title = autoTitle))
    }
  }

  fun classifyRisk(draft: CreateDraft): RiskLevel {
    val combined = "${draft.rawRequest} ${draft.title}"
    if (TaskyarSeedData.blockedSafetyKeywords.any { combined.contains(it) }) return RiskLevel.RED
    if (TaskyarSeedData.orangeReviewKeywords.any { combined.contains(it) }) return RiskLevel.ORANGE
    if (draft.mode != TaskMode.ONLINE) return RiskLevel.YELLOW
    return RiskLevel.GREEN
  }

  fun classifyComplexity(draft: CreateDraft): ComplexityLevel =
    when {
      draft.mode == TaskMode.HYBRID -> ComplexityLevel.L3
      draft.commitmentType == CommitmentType.DISCOVERY -> ComplexityLevel.L2
      draft.grossToman <= 160_000L && draft.durationMinutes <= 45 -> ComplexityLevel.L0
      else -> ComplexityLevel.L1
    }

  fun publishDraft() {
    val draft = _uiState.value.createDraft
    val risk = classifyRisk(draft)
    if (risk == RiskLevel.RED) {
      showMessage("این درخواست به دلیل مغایرت با قواعد ایمنی تسکی قابل انتشار نیست.")
      return
    }
    val complexity = classifyComplexity(draft)
    val finalTitle = draft.title.ifBlank { draft.rawRequest.take(40).ifBlank { "تسک جدید تسکی" } }
    val newCase =
      TaskCase(
        id = nextId("case_user"),
        title = finalTitle,
        categoryFamily = if (draft.mode == TaskMode.ONLINE) "آنلاین و دیجیتال" else "میدانی / ترکیبی",
        summaryPublic = draft.rawRequest.ifBlank { finalTitle },
        mode = draft.mode,
        commitmentType = draft.commitmentType,
        assignmentMethod = draft.assignmentMethod,
        complexity = complexity,
        risk = risk,
        workspace = draft.workspace,
        roleInCase = UserRoleInCase.REQUESTER,
        locationZonePublic = draft.locationZone,
        durationMinutes = draft.durationMinutes,
        deadlineHour = draft.deadlineHour,
        deadlineLabel = "امروز تا ساعت ${draft.deadlineHour.toPersianNumber()}:۰۰",
        grossToman = draft.grossToman,
        commissionPercent = 12,
        passThroughExpenseToman = draft.passThroughToman,
        passThroughExpenseLabel = draft.passThroughLabel.ifBlank { null },
        unsuccessfulVisitFeeToman = if (draft.mode == TaskMode.ONLINE) 0L else draft.unsuccessfulFeeToman,
        executionStatus = if (risk == RiskLevel.ORANGE) ExecutionStatus.DRAFT else ExecutionStatus.OPEN,
        paymentStatus = PaymentStatus.AWAITING_PAYMENT,
        nextActionLabel =
          if (risk == RiskLevel.ORANGE) "در صف بررسی انسانی پیش از انتشار"
          else "منتظر پیشنهادهای قابل مقایسه",
        linkedFromTaskId = draft.linkedFromTaskId,
        attachments = draft.attachments,
        agreementClauses =
          draft.clauses.ifEmpty {
            listOf(
              AgreementClause("نتیجه و مرز", draft.rawRequest.ifBlank { finalTitle }),
              AgreementClause("پرداخت و کارمزد", "مبلغ ${draft.grossToman.formatToman()} با نرخ آزمایشی ۱۲٪."),
            )
          },
        requesterTrust = TaskyarSeedData.myRequesterTrust,
        versionHistory = listOf("نسخهٔ ۱ — ثبت‌شده توسط شما"),
      )
    _uiState.update {
      it.copy(
        cases = listOf(newCase) + it.cases,
        createDraft = CreateDraft(),
        activeTab = AppTab.MY_TASKS,
        myTasksSegment = MyTasksSegment.DELEGATED,
        overlayRoute = OverlayRoute.CaseDetail(newCase.id),
        actionConfirmation =
          confirmation(
            title = if (risk == RiskLevel.ORANGE) "ارسال شد برای بررسی انسانی" else "سفارش با موفقیت منتشر شد",
            subtitle =
              if (risk == RiskLevel.ORANGE) "پس از بازبینی ایمنی در بازار نمایش داده می‌شود."
              else "پرونده «$finalTitle» آماده دریافت پیشنهاد است.",
          ),
        snackbarMessage = null,
      )
    }
  }

  // Pilot Lab & Calculators
  fun togglePilotWeek(weekNumber: Int) {
    _uiState.update { state ->
      state.copy(
        pilotWeeks =
          state.pilotWeeks.map {
            if (it.weekNumber == weekNumber) it.copy(isCompleted = !it.isCompleted) else it
          }
      )
    }
  }

  fun updateCalculator(
    wageK: Float? = null,
    hours: Float? = null,
    personalCostK: Float? = null,
    extraRevHours: Float? = null,
  ) {
    _uiState.update {
      it.copy(
        calcWageK = wageK ?: it.calcWageK,
        calcHours = hours ?: it.calcHours,
        calcPersonalCostK = personalCostK ?: it.calcPersonalCostK,
        calcExtraRevisionHours = extraRevHours ?: it.calcExtraRevisionHours,
      )
    }
  }

  fun updateSimulator(commissionPercent: Int? = null, extraSupportMin: Int? = null) {
    _uiState.update {
      it.copy(
        simCommissionPercent = commissionPercent ?: it.simCommissionPercent,
        simExtraSupportMinutes = extraSupportMin ?: it.simExtraSupportMinutes,
      )
    }
  }
}
