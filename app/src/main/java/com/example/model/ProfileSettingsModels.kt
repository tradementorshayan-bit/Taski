package com.example.model

import androidx.compose.runtime.Immutable

/** Active perspective inside Taskyar's dual-role single account. */
enum class AccountMode(
  val label: String,
  val shortLabel: String,
  val subtitle: String,
  val heroHeadline: String,
) {
  EMPLOYER(
    label = "کارفرما",
    shortLabel = "کارفرما",
    subtitle = "سپردن کار، انتخاب مجری و پیگیری تحویل",
    heroHeadline = "کار را با معیار روشن بسپار\nو پیشرفت هر خروجی را مستقل ببین.",
  ),
  EMPLOYEE(
    label = "انجام‌دهنده",
    shortLabel = "مجری",
    subtitle = "کشف فرصت‌ها، ارسال پیشنهاد و کسب درآمد خالص",
    heroHeadline = "فرصت‌های سازگار با مهارتت را ببین\nو پیش از قبول، دریافتی خالص را بسنج.",
  ),
}

@Immutable
data class UserProfile(
  val displayName: String = "مریم رحیمی",
  val roleTagline: String = "مدیر فروشگاه و متخصص سامان‌دهی داده",
  val cityZone: String = "تهران • محدودهٔ مرکز",
  val phoneMasked: String = "۰۹۱۲ ••• ۴۸۱۲",
  val email: String = "maryam.demo@taski.ir",
  val bio: String = "در تسکی هم کارهای فروشگاهم را با معیار شفاف می‌سپارم و هم عصرها در پروژه‌های داده و فایل فروش همکاری می‌کنم.",
  val skills: List<String> = listOf("اکسل و پاک‌سازی داده", "آماده‌سازی فایل فروش", "هماهنگی عکاسی محصول"),
  val hourlyFloorK: Int = 150,
  val freeUntilHourDefault: Int = 21,
  val defaultWorkspace: WorkspaceKind = WorkspaceKind.SHOP_MARYAM,
  val memberSinceLabel: String = "عضویت از مهر ۱۴۰۳",
  val completedDealsCount: Int = 14,
  val verifiedIdentityBadge: Boolean = true,
) {
  val avatarInitial: String
    get() = displayName.trim().firstOrNull()?.toString() ?: "م"
}

@Immutable
data class AppSettings(
  // Notifications
  val notifNewMatches: Boolean = true,
  val notifMessages: Boolean = true,
  val notifPaymentUpdates: Boolean = true,
  val notifPilotTips: Boolean = false,
  // Privacy & safety
  val privacyHidePhoneBeforeDeal: Boolean = true,
  val privacyHideExactAddress: Boolean = true,
  val privacyLimitPublicProfile: Boolean = false,
  // Taskyar defaults & behavior
  val defaultTaskMode: TaskMode = TaskMode.ONLINE,
  val confirmBeforePublish: Boolean = true,
  val showHourlyNetHint: Boolean = true,
  // Display preferences
  val compactCards: Boolean = false,
  val reducedMotion: Boolean = false,
) {
  val activeNotificationCount: Int
    get() = listOf(notifNewMatches, notifMessages, notifPaymentUpdates, notifPilotTips).count { it }

  val activePrivacyCount: Int
    get() = listOf(privacyHidePhoneBeforeDeal, privacyHideExactAddress, privacyLimitPublicProfile).count { it }
}
