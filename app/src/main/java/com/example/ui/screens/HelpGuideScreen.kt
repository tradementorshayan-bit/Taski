package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ExpandableHelpBanner
import com.example.ui.components.PillTag
import com.example.ui.components.StrategyCallout
import com.example.ui.components.TaskyarChip
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.toPersianNumber

private enum class GuideTopic(val label: String, val icon: ImageVector) {
  ALL("همه موضوعات", Icons.AutoMirrored.Rounded.MenuBook),
  QUICK_START("شروع سریع", Icons.AutoMirrored.Rounded.MenuBook),
  ROLES("کارفرما و مجری", Icons.Rounded.BusinessCenter),
  CREATE("سپردن کار", Icons.Rounded.AddTask),
  MARKET("بازار و پیشنهاد", Icons.Rounded.Explore),
  CASES_MONEY("پرونده و مالی", Icons.Rounded.AccountBalanceWallet),
  SETTINGS_PILOT("تنظیمات و پایلوت", Icons.Rounded.Settings),
}

private data class GuideCardModel(
  val id: String,
  val topic: GuideTopic,
  val title: String,
  val subtitle: String,
  val steps: List<String>,
  val highlightTag: String? = null,
)

private val TaskyarGuideCards =
  listOf(
    GuideCardModel(
      id = "guide_overview",
      topic = GuideTopic.QUICK_START,
      title = "آشنایی با ساختار تسکی",
      subtitle = "۵ بخش اصلی در نوار پایین (یا منوی کناری در تبلت)",
      highlightTag = "شروع",
      steps =
        listOf(
          "«خانه»: خلاصهٔ پرونده‌های باز، میانبر سپردن کار یا یافتن کار، مسیرهای آنلاین/حضوری/ترکیبی و قالب‌های آماده.",
          "«بازار کار»: مرور فرصت‌های باز با فیلتر ساعت آزاد، دریافتی خالص و جستجو.",
          "«سپردن کار»: فرم هوشمند ۵ گامی برای تبدیل درخواست ساده به یک توافق روشن.",
          "«کارهای من»: تفکیک واضح بین کارهایی که سپرده‌اید، گرفته‌اید یا روی آن‌ها پیشنهاد داده‌اید.",
          "«پروفایل»: تغییر نقش کارفرما/مجری، تب حساب و مهارت‌ها، تب مالی و صورت‌حساب تفکیکی، تب اعتبار و دسترسی سریع به تنظیمات.",
        ),
    ),
    GuideCardModel(
      id = "guide_roles",
      topic = GuideTopic.ROLES,
      title = "یک حساب، دو نقش: کارفرما و انجام‌دهنده",
      subtitle = "تفاوت دقیق دو حالت بدون نیاز به ساخت حساب دوم",
      highlightTag = "کلیدی",
      steps =
        listOf(
          "در حالت «کارفرما»، صفحهٔ خانه CTA «کاری بسپارم» را برجسته می‌کند، پرونده‌های سپرده‌شده در بالا قرار می‌گیرند و دکمهٔ اصلی نوار پایین به «سپردن کار» می‌رود.",
          "در حالت «انجام‌دهنده»، خانه CTA «کار بگیرم» را برجسته می‌کند، کارهای گرفته‌شده اولویت دارند و دکمهٔ اصلی نوار پایین به «بازار کار» هدایت می‌شود.",
          "در تب «مالی» داخل پروفایل، صورت‌حساب و نمودار ۴ هفته‌ای نیز بر اساس نقش فعال بین «هزینهٔ سفارش‌ها» و «درآمد خالص» جابه‌جا می‌شوند.",
          "برای تغییر سریع، از دکمهٔ نقش بالای صفحهٔ خانه، سوئیچر دوحالتهٔ داخل پروفایل یا تنظیمات استفاده کنید.",
        ),
    ),
    GuideCardModel(
      id = "guide_create_steps",
      topic = GuideTopic.CREATE,
      title = "سپردن کار در ۵ گام ساده",
      subtitle = "هر مرحله فقط ابهام مؤثر بر پول، تحویل یا ایمنی را می‌پرسد",
      steps =
        listOf(
          "گام ۱ (درخواست و قالب): توضیح ساده بنویسید یا یکی از قالب‌های آماده را انتخاب کنید تا بندهای پذیرش خودکار پر شوند.",
          "گام ۲ (روش اجرا و تعهد): بین آنلاین، حضوری یا ترکیبی و نوع تعهد (نتیجه، زمان و حضور، تلاش مستند یا شناخت پولی) انتخاب کنید.",
          "گام ۳ (مبلغ و مهلت): اجرت کل، ساعت تحویل و در صورت نیاز هزینهٔ عبوری یا مبلغ مراجعهٔ ناموفق را تنظیم کنید. سهم ۱۲٪ کارمزد و خالص مجری همان لحظه نمایش داده می‌شود.",
          "گام ۴ (ریسک و پیچیدگی): سیستم بر اساس متن و نوع اجرا سطح ریسک (سبز، زرد، نارنجی یا قرمز) را مشخص می‌کند. درخواست‌های قرمز مسدود می‌شوند.",
          "گام ۵ (مرور نهایی و سه محدوده دید): پیش از انتشار بررسی کنید که کدام اطلاعات عمومی، کدام فقط برای مجری منتخب و کدام محرمانه می‌مانند.",
        ),
    ),
    GuideCardModel(
      id = "guide_market",
      topic = GuideTopic.MARKET,
      title = "یافتن کار مناسب و ثبت پیشنهاد",
      subtitle = "پیش از قبول کار، دریافتی واقعی و خوش‌حسابی را بسنجید",
      steps =
        listOf(
          "با نوار «تا چه ساعتی وقت داری؟» فقط کارهایی را ببینید که با بازهٔ آزاد امروز شما سازگارند.",
          "مقدار «ساعتی ...» روی کارت، دریافتی خالص هر ساعت را با «کف ساعتی شخصی» در پروفایل شما مقایسه می‌کند.",
          "در کارهای با «قیمت ثابت» می‌توانید قبول قطعی بزنید؛ در کارهای با «پیشنهاد خصوصی»، مبلغ و زمان پیشنهادی خود را بفرستید.",
          "اگر سؤالی دربارهٔ ورودی یا معیار تحویل دارید، از دکمهٔ «سؤال» استفاده کنید تا در گفت‌وگوی پرونده ثبت شود.",
          "با زدن × و ثبت دلیل («اجرت کم»، «شرح مبهم»، «مسیر» یا «بازهٔ زمانی»)، کار پنهان می‌شود و از فیلتر «ردشده‌ها» قابل بازگردانی است.",
        ),
    ),
    GuideCardModel(
      id = "guide_three_status",
      topic = GuideTopic.CASES_MONEY,
      title = "سه وضعیت مستقل هر پرونده",
      subtitle = "چرا اجرای کار، وضعیت پول و رسیدگی یکی نیستند؟",
      highlightTag = "قاعده اصلی",
      steps =
        listOf(
          "«وضعیت اجرا»: نشان می‌دهد کار در پیش‌نویس، انتشار، آمادهٔ شروع، در حال اجرا، تحویل‌شده، پذیرفته‌شده یا بسته است.",
          "«وضعیت پول»: به‌صورت جداگانه مراحل در انتظار پرداخت، تأمین وجه، قابل تسویه، واریز تأییدشده یا مورد اختلاف را نشان می‌دهد.",
          "«وضعیت رسیدگی»: در صورت ثبت اصلاح مستدل، بررسی انسانی یا توقف ایمنی به‌صورت مستقل فعال می‌شود.",
          "تحویل فایل به تنهایی به معنی «واریز شد» نیست؛ پس از پذیرش کارفرما، وضعیت پول به «قابل تسویه» تغییر می‌کند.",
        ),
    ),
    GuideCardModel(
      id = "guide_case_actions",
      topic = GuideTopic.CASES_MONEY,
      title = "ابزارهای پیشرفته داخل پرونده",
      subtitle = "درخواست تغییر نسخه‌دار، چندشعبه و توقف ایمنی",
      steps =
        listOf(
          "تغییر نسخه‌دار: اگر وسط کار حجم یا مبلغ عوض شود، درخواست تغییر به‌عنوان نسخهٔ جدید ثبت می‌شود و سابقهٔ نسخهٔ قبل محفوظ می‌ماند.",
          "ورودی ناقص: اگر داده‌ای نامعلوم باشد، فقط بخش وابسته متوقف می‌شود تا دادهٔ حدسی وارد خروجی نشود.",
          "کارهای چندشعبه: هر شعبه تأیید و اختلاف مستقل دارد؛ اختلاف روی یک شعبه پرداخت شعبه‌های دیگر را متوقف نمی‌کند.",
          "توقف ایمنی: آیکون سپر در بالای هر پرونده امکان ثبت گزارش محرمانه و توقف فوری ارتباط را فراهم می‌کند.",
          "ماشین‌حساب خالص ساعتی: در صفحهٔ پروفایل با لغزنده‌ها ببینید کارمزد ۱۲٪، هزینهٔ شخصی و اصلاح اضافه چه اثری روی خالص ساعتی دارند.",
        ),
    ),
    GuideCardModel(
      id = "guide_settings",
      topic = GuideTopic.SETTINGS_PILOT,
      title = "شخصی‌سازی، حریم خصوصی و پایلوت",
      subtitle = "کنترل کامل ظاهر، رفتار برنامه و داده‌های آزمایشی",
      steps =
        listOf(
          "در «تنظیمات» می‌توانید پوستهٔ روز/شب، نمایش فشردهٔ کارت‌ها، کاهش حرکت انیمیشن و نمایش خالص ساعتی را تغییر دهید.",
          "گزینه‌های حریم خصوصی (مخفی‌کردن شماره پیش از توافق، نمایش محدوده به‌جای نشانی دقیق و محدودسازی پروفایل عمومی) به‌صورت آنی اعمال می‌شوند.",
          "«آزمایشگاه پایلوت و اقتصاد» ابزار تحلیل استراتژی شامل شبیه‌ساز کارمزد و تقویم اجرایی ۶ هفته‌ای است.",
          "این نسخه کاملاً فرانت‌اند و آزمایشی است؛ با دکمهٔ «بازنشانی داده‌ها» در تنظیمات می‌توانید همهٔ تغییرات محلی را به حالت اولیه برگردانید.",
        ),
    ),
  )

private val GuideFaqs =
  listOf(
    Triple(
      "آیا داده‌ها به سرور ارسال می‌شوند؟",
      "خیر — نسخهٔ آزمایشی محلی",
      listOf("این برنامه فعلاً کاملاً فرانت‌اند است و هیچ پرداخت واقعی یا حساب ابری در آن فعال نیست. همهٔ تغییرات در حافظهٔ جلسه نگهداری می‌شوند."),
    ),
    Triple(
      "چرا در بعضی کارت‌های بازار، رنگ متن ساعتی کهربایی است؟",
      "مقایسه با کف ساعتی شخصی",
      listOf("اگر دریافتی خالص تخمینی هر ساعت کمتر از کف ساعتی تعیین‌شده در پروفایل شما باشد، رنگ متن کهربایی می‌شود تا قبل از ارسال پیشنهاد متوجه شوید."),
    ),
    Triple(
      "اگر در یک پرونده توافق هنوز نهایی نشده باشد، نشانی دقیق نمایش داده می‌شود؟",
      "حفاظت از سه محدوده دید",
      listOf("خیر؛ عمومی فقط شرح پالایش‌شده و محدودهٔ تقریبی را می‌بیند. نشانی دقیق و فایل‌های خصوصی تنها پس از توافق دوطرفه و مطابق تنظیمات حریم خصوصی باز می‌شوند."),
    ),
  )

/**
 * Editorial Knowledge Hub:
 * Tonal search masthead -> 2-column Role Quick-Reference Split ->
 * Collapsible Numbered Chapter Reader (keeps long guides scannable) -> Accordion FAQ.
 */
@Composable
fun HelpGuideScreen(
  onBack: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val colors = TaskyarColors.current
  var selectedTopic by remember { mutableStateOf(GuideTopic.ALL) }
  var searchQuery by remember { mutableStateOf("") }
  var expandedChapterId by remember { mutableStateOf<String?>("guide_overview") }

  val filteredCards =
    remember(selectedTopic, searchQuery) {
      val q = searchQuery.trim()
      TaskyarGuideCards.filter { card ->
        (selectedTopic == GuideTopic.ALL || card.topic == selectedTopic) &&
          (q.isEmpty() ||
            card.title.contains(q, ignoreCase = true) ||
            card.subtitle.contains(q, ignoreCase = true) ||
            card.steps.any { it.contains(q, ignoreCase = true) })
      }
    }
  val forceExpandAll = searchQuery.isNotBlank() || selectedTopic != GuideTopic.ALL

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    // 1. Tonal Knowledge Hub Masthead
    Column(modifier = Modifier.fillMaxWidth().background(colors.surfaceAlt), horizontalAlignment = Alignment.CenterHorizontally) {
      Column(
        modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth().padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(onClick = onBack, shape = CircleShape, color = Color.Transparent, modifier = Modifier.size(48.dp).testTag("help_back_button")) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "بازگشت", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text("راهنمای تسکی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text("${TaskyarGuideCards.size.toPersianNumber()} فصل آموزشی و پرسش‌های پرتکرار", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
          }
        }
        Box(modifier = Modifier.padding(start = 8.dp)) {
          TaskyarTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "جستجو: کارمزد، ریسک، تغییر نسخه...",
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.mutedInk) },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                }
              }
            },
            cornerRadius = TaskyarRadius.md,
            modifier = Modifier.testTag("help_search_input"),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 8.dp).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          GuideTopic.entries.forEach { topic ->
            TaskyarChip(
              label = topic.label,
              leadingIcon = topic.icon,
              selected = selectedTopic == topic,
              onClick = { selectedTopic = topic },
            )
          }
        }
      }
      HorizontalDivider(color = colors.hairline)
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = TaskyarSpacing.md, vertical = TaskyarSpacing.md),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // 2. 2-Column Role Quick-Reference Split
      item(key = "role_quick_ref") {
        Row(
          modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          RoleQuickRefCard(
            icon = Icons.Rounded.BusinessCenter,
            title = "نقش کارفرما",
            body = "ثبت کار ۵ گامی، مقایسه پیشنهادها و تأیید تحویل",
            containerColor = colors.surfaceAlt,
            accentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          RoleQuickRefCard(
            icon = Icons.Rounded.WorkOutline,
            title = "نقش انجام‌دهنده",
            body = "تطبیق ساعت آزاد، خالص ساعتی و ارسال پیشنهاد",
            containerColor = colors.tealContainer.copy(alpha = 0.65f),
            accentColor = colors.tealText,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // 3. Collapsible Numbered Chapter Reader
      if (filteredCards.isEmpty()) {
        item(key = "help_empty") {
          Box(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
            StrategyCallout(
              title = "نتیجه‌ای برای این جستجو پیدا نشد",
              body = "عبارت جستجو را کوتاه‌تر کنید یا فیلتر موضوع را روی «همه موضوعات» بگذارید.",
              isAmber = true,
            )
          }
        }
      } else {
        item(key = "chapters_header") {
          Text(
            "فصل‌های راهنما (برای بازکردن هر فصل لمس کن)",
            style = MaterialTheme.typography.labelLarge,
            color = colors.mutedInk,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
          )
        }
        itemsIndexed(filteredCards, key = { _, card -> card.id }) { idx, card ->
          val expanded = forceExpandAll || expandedChapterId == card.id
          Column(
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
          ) {
            if (idx == 0) HorizontalDivider(color = colors.hairline)
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable {
                    expandedChapterId = if (expandedChapterId == card.id) null else card.id
                  }
                  .padding(vertical = 14.dp, horizontal = 2.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                (idx + 1).toPersianNumber().padStart(2, '۰'),
                style = MaterialTheme.typography.headlineSmall,
                color = if (expanded) colors.tealText else colors.mutedInk,
                fontWeight = FontWeight.Bold,
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(card.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                  if (card.highlightTag != null) {
                    PillTag(card.highlightTag, colors.tealContainer, colors.tealText)
                  }
                }
                Text(card.subtitle, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
              }
              Icon(
                if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "بستن فصل" else "بازکردن فصل",
                tint = colors.mutedInk,
                modifier = Modifier.padding(top = 4.dp).size(20.dp),
              )
            }

            AnimatedVisibility(visible = expanded) {
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .padding(start = 38.dp, bottom = 14.dp)
                    .clip(RoundedCornerShape(TaskyarRadius.md))
                    .background(colors.surfaceAlt)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
              ) {
                card.steps.forEachIndexed { sIdx, step ->
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Text(
                      "${(sIdx + 1).toPersianNumber()}.",
                      style = MaterialTheme.typography.labelMedium,
                      color = colors.tealText,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(step, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                  }
                }
              }
            }
            HorizontalDivider(color = colors.hairline)
          }
        }
      }

      // 4. Accordion FAQ
      item(key = "help_faq") {
        Column(
          modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth().padding(top = 6.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text("پرسش‌های پرتکرار", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          GuideFaqs.forEachIndexed { idx, (q, sum, answers) ->
            ExpandableHelpBanner(
              title = q,
              summary = sum,
              steps = answers,
              initiallyExpanded = idx == 0,
            )
          }
        }
      }

      // 5. Footer Jump Links
      item(key = "help_footer") {
        Row(
          modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth().padding(bottom = 18.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          TaskyarSecondaryButton(text = "پروفایل و نقش", onClick = onOpenProfile, modifier = Modifier.weight(1f))
          TaskyarSecondaryButton(text = "تنظیمات", onClick = onOpenSettings, modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun RoleQuickRefCard(
  icon: ImageVector,
  title: String,
  body: String,
  containerColor: Color,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  Surface(
    shape = RoundedCornerShape(TaskyarRadius.lg),
    color = containerColor,
    border = BorderStroke(1.dp, colors.hairline),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
      Text(title, style = MaterialTheme.typography.titleSmall, color = accentColor, fontWeight = FontWeight.Bold)
      Text(body, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
