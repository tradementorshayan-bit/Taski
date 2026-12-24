package com.example.model

import androidx.compose.runtime.Immutable

enum class TaskMode(val label: String, val badge: String) {
  ONLINE("آنلاین", "دورکاری"),
  IN_PERSON("حضوری", "در محل"),
  HYBRID("ترکیبی", "چندمرحله‌ای"),
}

enum class CommitmentType(val label: String, val shortHint: String) {
  RESULT("نتیجه", "تحویل فایل یا خروجی مطابق نمونه"),
  TIME_PRESENCE("زمان و حضور", "حضور در بازه و انجام برنامه توافق‌شده"),
  DOCUMENTED_EFFORT("تلاش مستند", "ثبت پاسخ یا مراجعهٔ مستند حتی در صورت نبود نتیجه"),
  DISCOVERY("مرحلهٔ شناخت", "بررسی اولیه و برآورد اصلاح با مبلغ مستقل"),
}

enum class AssignmentMethod(val label: String) {
  FIXED_PRICE("قیمت مشخص و پذیرش قطعی"),
  PRIVATE_BID("پیشنهاد خصوصی"),
  DIRECT_INVITE("دعوت مستقیم"),
  PAID_DISCOVERY("مرحلهٔ شناخت پولی"),
  MULTI_SLOT("چند ظرفیت همسان"),
}

enum class ComplexityLevel(val code: Int, val label: String) {
  L0(0, "ریزکار"),
  L1(1, "مستقل"),
  L2(2, "چندمرحله‌ای"),
  L3(3, "چندنفره"),
  L4(4, "وابسته و تکراری"),
}

enum class RiskLevel(val label: String, val policy: String) {
  GREEN("سبز", "کنترل پایه و معیار تحویل روشن"),
  YELLOW("زرد", "رضایت محل، حداقل دسترسی و امکان توقف"),
  ORANGE("نارنجی", "نیازمند بررسی انسانی و مجوز ویژه پیش از انتشار"),
  RED("قرمز", "مسدود — درخواست مغایر با قواعد ایمنی تسکی"),
}

// Page 17: Three independent statuses for every case
enum class ExecutionStatus(val label: String) {
  DRAFT("پیش‌نویس و بررسی"),
  OPEN("انتشار و انتخاب"),
  READY("آمادهٔ شروع"),
  IN_PROGRESS("در حال اجرا"),
  DELIVERED("تحویل و بررسی"),
  ACCEPTED("پذیرفته‌شده"),
  CLOSED("بسته"),
}

enum class PaymentStatus(val label: String) {
  AWAITING_PAYMENT("در انتظار پرداخت"),
  FUNDED("تأمین وجه شده"),
  PAYABLE("قابل تسویه"),
  SENT_FOR_SETTLEMENT("ارسال برای تسویه"),
  CONFIRMED("واریز تأییدشده"),
  FAILED("ناموفق"),
  REFUNDED("بازگشت وجه"),
  DISPUTED("مورد اختلاف"),
}

enum class DisputeStatus(val label: String) {
  NONE("عادی"),
  REVISION_REQUESTED("اصلاح مستدل"),
  HUMAN_REVIEW("در حال بررسی انسانی"),
  SAFETY_STOP("توقف ایمنی"),
}

enum class DoerSkillLevel(val code: Int, val label: String) {
  START(0, "شروع"),
  INDEPENDENT(1, "مستقل"),
  EXPERIENCED(2, "باتجربه"),
  LEAD(3, "راهبر"),
  EVALUATOR(4, "ارزیاب"),
}

enum class RequesterTier(val label: String) {
  FIRST_ORDER("اولین سفارش"),
  RELIABLE("خوش‌حساب"),
  FREQUENT("پرتکرار"),
  ORG("سازمانی"),
}

enum class UserRoleInCase {
  REQUESTER,
  DOER,
  MARKET_OPEN,
}

enum class WorkspaceKind(val label: String) {
  ALL("همه فضاها"),
  PERSONAL("شخصی"),
  SHOP_MARYAM("فروشگاه مریم"),
}

enum class SkipReason(val label: String) {
  LOW_PAY("اجرت کم"),
  UNCLEAR_SCOPE("شرح مبهم"),
  ROUTE("مسیر یا محدوده"),
  TIMING("بازه زمانی نامناسب"),
}

@Immutable
data class AgreementClause(
  val title: String,
  val detail: String,
)

data class ChangeRequest(
  val id: String,
  val versionTarget: Int,
  val summary: String,
  val addedAmountToman: Long,
  val addedHours: Int,
  val requestedAtLabel: String,
  val status: String, // "pending", "accepted", "rejected"
)

data class IncompleteInputNotice(
  val id: String,
  val description: String,
  val resolvedChoice: String?, // "completed", "marked_accept", null
)

@Immutable
data class DeliverableSlot(
  val id: String,
  val title: String,
  val evidenceLabel: String,
  val amountToman: Long,
  val unsuccessfulFeeToman: Long = 0L,
  val outcome: String, // "found", "not_found", "closed", "pending", "disputed"
  val isVerified: Boolean = false,
  val isDisputed: Boolean = false,
  val assigneeName: String? = null,
)

@Immutable
data class TaskStage(
  val stepNumber: Int,
  val title: String,
  val assigneeName: String,
  val startCondition: String,
  val acceptanceCriteria: String,
  val grossToman: Long,
  val executionStatus: ExecutionStatus,
  val paymentStatus: PaymentStatus,
  val outputPreview: String,
)

@Immutable
data class Proposal(
  val id: String,
  val doerName: String,
  val skillTitle: String,
  val skillLevel: DoerSkillLevel,
  val recentOnTimeText: String,
  val bidToman: Long,
  val deliveryEta: String,
  val note: String,
  val isNewcomerSlot: Boolean = false,
  val isAccepted: Boolean = false,
)

data class RequesterTrust(
  val displayName: String,
  val tier: RequesterTier,
  val decisionMakerLabel: String,
  val recentSummary: String,
  val avgResponseHours: Int,
  val onTimeSettlements: Int,
  val totalReviews: Int,
)

data class SkillReputation(
  val id: String,
  val skillName: String,
  val level: DoerSkillLevel,
  val acceptedFromClients: String,
  val recentOnTime: String,
  val repeatClients: Int,
  val lastActivity: String,
  val isLimitedHistory: Boolean = false,
)

data class TaskTemplate(
  val id: String,
  val family: String,
  val title: String,
  val exampleRequest: String,
  val mode: TaskMode,
  val commitmentType: CommitmentType,
  val complexity: ComplexityLevel,
  val risk: RiskLevel,
  val suggestedGrossToman: Long,
  val suggestedDurationMinutes: Int,
  val paymentUnit: String,
  val defaultDeadlineHour: Int,
  val defaultClauses: List<AgreementClause>,
  val requiresConsent: Boolean = false,
  val unsuccessfulVisitFeeToman: Long = 0L,
)

@Immutable
data class CaseMessage(
  val id: String,
  val senderName: String,
  val isFromMe: Boolean,
  val text: String,
  val timeLabel: String,
)

@Immutable
data class TaskCase(
  val id: String,
  val title: String,
  val categoryFamily: String,
  val summaryPublic: String,
  val mode: TaskMode,
  val commitmentType: CommitmentType,
  val assignmentMethod: AssignmentMethod,
  val complexity: ComplexityLevel,
  val risk: RiskLevel,
  val workspace: WorkspaceKind,
  val roleInCase: UserRoleInCase,
  val locationZonePublic: String,
  val durationMinutes: Int,
  val deadlineHour: Int,
  val deadlineLabel: String,
  val grossToman: Long,
  val commissionPercent: Int = 12,
  val passThroughExpenseToman: Long = 0L,
  val passThroughExpenseLabel: String? = null,
  val unsuccessfulVisitFeeToman: Long = 0L,
  val executionStatus: ExecutionStatus,
  val paymentStatus: PaymentStatus,
  val disputeStatus: DisputeStatus = DisputeStatus.NONE,
  val nextActionLabel: String,
  val agreementVersion: Int = 1,
  val agreementClauses: List<AgreementClause>,
  val requesterTrust: RequesterTrust,
  val assignedDoerName: String? = null,
  val proposals: List<Proposal> = emptyList(),
  val slots: List<DeliverableSlot> = emptyList(),
  val stages: List<TaskStage> = emptyList(),
  val pendingChangeRequest: ChangeRequest? = null,
  val incompleteInput: IncompleteInputNotice? = null,
  val hasSafetyNote: String? = null,
  val revisionCountAllowed: Int = 1,
  val revisionCountUsed: Int = 0,
  val linkedFromTaskId: String? = null,
  val doerEstimatedPersonalCostToman: Long = 0L,
  val doerEstimatedHours: Double = 1.5,
  val versionHistory: List<String> = emptyList(),
  val deliveryNote: String? = null,
  val skippedReason: SkipReason? = null,
  val questionsAsked: List<String> = emptyList(),
  val messages: List<CaseMessage> = emptyList(),
  val attachments: List<String> = emptyList(),
  val hasUserSubmittedProposal: Boolean = false,
  val userProposalAmountToman: Long? = null,
)

@Immutable
data class LedgerEntry(
  val id: String,
  val caseId: String,
  val title: String,
  val dateLabel: String,
  val grossToman: Long,
  val commissionToman: Long,
  val passThroughToman: Long = 0L,
  val paymentStatus: PaymentStatus,
  val isIncoming: Boolean,
)

data class UnitEconomicsRow(
  val typeName: String,
  val wageK: Double,
  val commissionK: Double,
  val paymentCostK: Double,
  val supportCostK: Double,
  val lossAllowanceK: Double,
  val acquisitionK: Double,
) {
  val marginK: Double
    get() = commissionK - (paymentCostK + supportCostK + lossAllowanceK + acquisitionK)
}

data class PilotMetric(
  val question: String,
  val formula: String,
  val thresholdLabel: String,
  val currentValueLabel: String,
  val rawCountLabel: String,
  val status: String, // "pass", "watch", "pending"
)

data class PilotWeekItem(
  val weekNumber: Int,
  val focus: String,
  val ownerAndOutput: String,
  val isCompleted: Boolean,
)

data class CopyableSnippet(
  val title: String,
  val subtitle: String,
  val body: String,
)
