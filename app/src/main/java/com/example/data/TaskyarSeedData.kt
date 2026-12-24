package com.example.data

import com.example.model.AgreementClause
import com.example.model.AssignmentMethod
import com.example.model.CaseMessage
import com.example.model.ChangeRequest
import com.example.model.ComplexityLevel
import com.example.model.CopyableSnippet
import com.example.model.DeliverableSlot
import com.example.model.DisputeStatus
import com.example.model.DoerSkillLevel
import com.example.model.ExecutionStatus
import com.example.model.IncompleteInputNotice
import com.example.model.LedgerEntry
import com.example.model.PaymentStatus
import com.example.model.PilotMetric
import com.example.model.PilotWeekItem
import com.example.model.Proposal
import com.example.model.RequesterTier
import com.example.model.RequesterTrust
import com.example.model.RiskLevel
import com.example.model.SkillReputation
import com.example.model.TaskCase
import com.example.model.TaskMode
import com.example.model.TaskStage
import com.example.model.TaskTemplate
import com.example.model.UnitEconomicsRow
import com.example.model.UserRoleInCase
import com.example.model.WorkspaceKind

object TaskyarSeedData {

  val templates: List<TaskTemplate> =
    listOf(
      TaskTemplate(
        id = "tpl_sales_file",
        family = "داده و امور دفتری",
        title = "فایل فروش ۲۰ محصول",
        exampleRequest = "برای ۲۰ محصولم فایل فروش آمادهٔ بارگذاری طبق قالب نمونه می‌خواهم.",
        mode = TaskMode.ONLINE,
        commitmentType = com.example.model.CommitmentType.RESULT,
        complexity = ComplexityLevel.L1,
        risk = RiskLevel.GREEN,
        suggestedGrossToman = 350_000L,
        suggestedDurationMinutes = 90,
        paymentUnit = "فایل قابل ویرایش با شناسه‌های یکتا",
        defaultDeadlineHour = 20,
        defaultClauses =
          listOf(
            AgreementClause("نتیجه و مرز", "تبدیل ۲۰ ردیف محصول به قالب نمونه. تولید عکس و انتشار در پنل خارج از کار است."),
            AgreementClause("ورودی", "ارسال فایل خام و فهرست دسته‌های مجاز تا ۲ ساعت پیش از تحویل."),
            AgreementClause("تحویل و پذیرش", "شناسه تکراری صفر، تطابق قیمت با ورودی، باز شدن در قالب نمونه. مهلت بررسی ۲۴ ساعت."),
            AgreementClause("اصلاح", "یک نوبت بازخورد تجمیعی برای ایرادهای همین توافق."),
          ),
      ),
      TaskTemplate(
        id = "tpl_shop_photo",
        family = "فروشگاه",
        title = "عکس محصول در فروشگاه هماهنگ‌شده",
        exampleRequest = "در محل مجاز فروشگاه از ۱۰ محصول، هر کدام دو زاویه عکس با شناسه بگیر.",
        mode = TaskMode.IN_PERSON,
        commitmentType = com.example.model.CommitmentType.RESULT,
        complexity = ComplexityLevel.L1,
        risk = RiskLevel.YELLOW,
        suggestedGrossToman = 600_000L,
        suggestedDurationMinutes = 120,
        paymentUnit = "گالری نام‌گذاری‌شده با شناسهٔ هر کالا",
        defaultDeadlineHour = 19,
        requiresConsent = true,
        unsuccessfulVisitFeeToman = 80_000L,
        defaultClauses =
          listOf(
            AgreementClause("نتیجه و مرز", "۲۰ عکس واضح از ۱۰ کالا در پس‌زمینه ساده. ادیت حرفه‌ای و تولید بنر خارج از کار است."),
            AgreementClause("مجوز و رضایت محل", "هماهنگی قبلی با مسئول فروشگاه الزامی است. عکاسی از چهرهٔ مشتریان مجاز نیست."),
            AgreementClause("مراجعهٔ ناموفق", "اگر محل برخلاف هماهنگی بسته بود، ثبت تلاش تماس و تأیید پشتیبانی مشمول ۸۰ هزار تومان است."),
          ),
      ),
      TaskTemplate(
        id = "tpl_branch_stock",
        family = "بازدید محلی",
        title = "بررسی موجودی ۳ شعبه",
        exampleRequest = "قبل از رفتن من بررسی کن کدام‌یک از سه شعبه همکار این مدل کالا را دارند.",
        mode = TaskMode.IN_PERSON,
        commitmentType = com.example.model.CommitmentType.DOCUMENTED_EFFORT,
        complexity = ComplexityLevel.L3,
        risk = RiskLevel.YELLOW,
        suggestedGrossToman = 360_000L,
        suggestedDurationMinutes = 120,
        paymentUnit = "هر شعبه یک گزارش مستقل و قابل تسویه",
        defaultDeadlineHour = 18,
        requiresConsent = true,
        unsuccessfulVisitFeeToman = 50_000L,
        defaultClauses =
          listOf(
            AgreementClause("نوع تعهد", "تلاش مستند: پاسخ «ناموجود» هم مطابق قرارداد تحویل معتبر و قابل پرداخت است."),
            AgreementClause("مدرک تحویل", "کد مدل، ساعت و تأیید مسئول در فرم. عکس چهره مشتری و ضبط پنهانی ممنوع است."),
            AgreementClause("تفکیک پرداخت", "اختلاف روی یک شعبه، تسویه دو شعبهٔ دیگر را متوقف نمی‌کند."),
          ),
      ),
      TaskTemplate(
        id = "tpl_subtitle",
        family = "زبان و محتوا",
        title = "زیرنویس ویدئوی ۸ دقیقه‌ای",
        exampleRequest = "ویدئوی ۸ دقیقه‌ای خودم را زیرنویس فارسی دقیق و زمان‌بندی‌شده بزن.",
        mode = TaskMode.ONLINE,
        commitmentType = com.example.model.CommitmentType.RESULT,
        complexity = ComplexityLevel.L1,
        risk = RiskLevel.GREEN,
        suggestedGrossToman = 320_000L,
        suggestedDurationMinutes = 90,
        paymentUnit = "فایل زیرنویس SRT زمان‌بندی‌شده",
        defaultDeadlineHour = 22,
        defaultClauses =
          listOf(
            AgreementClause("نتیجه و مرز", "زیرنویس فارسی تا ۸ دقیقه با خطای املایی حداکثر ۱ مورد. ترجمهٔ زبان دوم خارج از کار است."),
            AgreementClause("حریم و حقوق", "فایل فقط برای همین تسک استفاده می‌شود و پس از تحویل حذف خواهد شد."),
          ),
      ),
      TaskTemplate(
        id = "tpl_hybrid_catalog",
        family = "ترکیبی (چندمرحله‌ای)",
        title = "از عکاسی تا فایل فروش ۱۰ محصول",
        exampleRequest = "محصول‌ها را برای فروش آنلاین آماده کنید؛ عکاسی، آماده‌سازی تصویر و فایل نهایی.",
        mode = TaskMode.HYBRID,
        commitmentType = com.example.model.CommitmentType.RESULT,
        complexity = ComplexityLevel.L3,
        risk = RiskLevel.YELLOW,
        suggestedGrossToman = 1_250_000L,
        suggestedDurationMinutes = 240,
        paymentUnit = "سه خروجی مستقل با دستمزد و تسویه جدا",
        defaultDeadlineHour = 21,
        requiresConsent = true,
        defaultClauses =
          listOf(
            AgreementClause("ساختار سه‌مرحله‌ای", "مرحله ۱ عکاسی (۶۰۰ هزار)، مرحله ۲ آماده‌سازی (۳۰۰ هزار)، مرحله ۳ فایل فروش (۳۵۰ هزار)."),
            AgreementClause("شرط شروع هر مرحله", "شروع مرحلهٔ بعد به تأیید خروجی مرحلهٔ قبل و رسیدن ورودی لازم وابسته است."),
            AgreementClause("تفکیک مسئولیت", "تأخیر خریدار در ارسال قیمت‌ها، مهلت مراحل تأییدشده را منقضی نمی‌کند."),
          ),
      ),
      TaskTemplate(
        id = "tpl_personal_mock_interview",
        family = "تسک آزاد و آموزش",
        title = "تمرین مصاحبهٔ شغلی",
        exampleRequest = "یک جلسهٔ ۶۰ دقیقه‌ای مصاحبهٔ شغلی با من تمرین کن و یادداشت بازخورد بده.",
        mode = TaskMode.ONLINE,
        commitmentType = com.example.model.CommitmentType.TIME_PRESENCE,
        complexity = ComplexityLevel.L1,
        risk = RiskLevel.GREEN,
        suggestedGrossToman = 260_000L,
        suggestedDurationMinutes = 60,
        paymentUnit = "جلسه ۶۰ دقیقه‌ای و یادداشت بازخورد",
        defaultDeadlineHour = 21,
        defaultClauses =
          listOf(
            AgreementClause("نوع تعهد", "زمان و حضور: هر دو طرف در بازهٔ توافقی حاضرند. نتیجهٔ استخدام تضمین نمی‌شود."),
            AgreementClause("تحویل", "انجام کامل جلسه و ارسال فهرست ۵ نکتهٔ اصلاحی تا ۲ ساعت پس از پایان."),
          ),
      ),
    )

  val initialCases: List<TaskCase> =
    listOf(
      // Case Study 1 from PDF Page 10: Online Result with pending v2 Change Request & Incomplete Input!
      TaskCase(
        id = "case_sales_file_20",
        title = "آماده‌سازی فایل فروش ۲۰ محصول",
        categoryFamily = "داده و امور دفتری",
        summaryPublic = "۲۰ ردیف محصول با شناسه، نام، قیمت و دسته طبق فایل نمونه. داده‌های نامعلوم حدس زده نمی‌شود.",
        mode = TaskMode.ONLINE,
        commitmentType = com.example.model.CommitmentType.RESULT,
        assignmentMethod = AssignmentMethod.FIXED_PRICE,
        complexity = ComplexityLevel.L1,
        risk = RiskLevel.GREEN,
        workspace = WorkspaceKind.SHOP_MARYAM,
        roleInCase = UserRoleInCase.REQUESTER,
        locationZonePublic = "دورکاری (بدون نیاز به نشانی)",
        durationMinutes = 90,
        deadlineHour = 20,
        deadlineLabel = "امروز ساعت ۲۰:۰۰",
        grossToman = 350_000L,
        commissionPercent = 12,
        executionStatus = ExecutionStatus.DELIVERED,
        paymentStatus = PaymentStatus.FUNDED,
        disputeStatus = DisputeStatus.NONE,
        nextActionLabel = "درخواست تغییر نسخهٔ ۲ را بررسی کن",
        agreementVersion = 1,
        assignedDoerName = "سینا رضایی",
        doerEstimatedPersonalCostToman = 8_000L,
        doerEstimatedHours = 2.0,
        revisionCountAllowed = 1,
        revisionCountUsed = 0,
        deliveryNote = "فایل xlsx با ۲۰ شناسه یکتا و دسته‌بندی مجاز آپلود شد. دو ردیف (کد ۱۲ و ۱۷) قیمت نداشتند و علامت‌گذاری شدند تا حدس زده نشوند.",
        attachments = listOf("لیست_محصولات_نهایی.xlsx", "قالب_نمونه_فروشگاه.csv"),
        messages =
          listOf(
            CaseMessage(
              id = "m1",
              senderName = "سینا رضایی",
              isFromMe = false,
              text = "سلام، فایل نمونه دریافت شد. دو ردیف (کد ۱۲ و ۱۷) قیمت نداشتند؛ حدس نزدم و با رنگ زرد علامت زدم.",
              timeLabel = "ساعت ۱۷:۴۲",
            ),
            CaseMessage(
              id = "m2",
              senderName = "شما",
              isFromMe = true,
              text = "ممنون سینا، عالیه! یک درخواست تغییر نسخهٔ ۲ هم فرستادم تا اگر وقت داری توضیح کوتاه اضافه شود.",
              timeLabel = "ساعت ۱۸:۱۰",
            ),
          ),
        versionHistory =
          listOf(
            "نسخهٔ ۱ — تأییدشده در ساعت ۱۶:۰۵ • مبلغ ۳۵۰٬۰۰۰ تومان • تحویل تا ساعت ۲۰:۰۰ • بدون نوشتن توضیح محصول"
          ),
        pendingChangeRequest =
          ChangeRequest(
            id = "cr_v2",
            versionTarget = 2,
            summary = "افزودن یک خط توضیح کوتاه فارسی برای هر ۲۰ محصول",
            addedAmountToman = 150_000L,
            addedHours = 2,
            requestedAtLabel = "ساعت ۱۸:۱۰",
            status = "pending",
          ),
        incompleteInput =
          IncompleteInputNotice(
            id = "inc_price_2",
            description = "قیمت ۲ محصول (ردیف ۱۲ و ۱۷) در فایل ورودی خالی بوده است.",
            resolvedChoice = null,
          ),
        agreementClauses =
          listOf(
            AgreementClause("موضوع", "۲۰ محصول با شناسه، نام، قیمت و دسته طبق فایل نمونه. مبالغ به تومان."),
            AgreementClause("ورودی و مرز", "فروشنده تا ساعت ۱۶ فایل و دسته‌های مجاز را می‌دهد. نوشتن توضیح، عکس و انتشار خارج از کارند."),
            AgreementClause("تحویل", "تا ساعت ۲۰ یک فایل قابل ویرایش با ۲۰ شناسه یکتا و فهرست ابهام. داده نامعلوم حدس زده نمی‌شود."),
            AgreementClause("پذیرش", "شناسه تکراری صفر، دسته‌ها مجاز، تطابق قیمت و باز شدن در قالب نمونه. مهلت بررسی ۲۴ ساعت."),
            AgreementClause("اصلاح", "یک نوبت بازخورد تجمیعی برای ایرادهای همین توافق."),
            AgreementClause("هزینه و سهم‌ها", "۳۵۰ هزار تومان (کارمزد ۱۲٪ برابر ۴۲ هزار تومان • دریافتی سینا ۳۰۸ هزار تومان)."),
          ),
        requesterTrust =
          RequesterTrust(
            displayName = "فروشگاه مریم",
            tier = RequesterTier.RELIABLE,
            decisionMakerLabel = "تصمیم‌گیر: مریم (مدیر فروشگاه)",
            recentSummary = "در ۸ تحویل اخیر، معمولاً ظرف ۵ ساعت پاسخ داده و ۷ مورد را به‌موقع تسویه کرده است.",
            avgResponseHours = 5,
            onTimeSettlements = 7,
            totalReviews = 8,
          ),
      ),

      // Case Study 2 from PDF Page 11: Documented Effort — 3 independent branch slots!
      TaskCase(
        id = "case_branch_stock_3",
        title = "بررسی موجودی در سه شعبه همکار",
        categoryFamily = "بازدید محلی",
        summaryPublic = "ثبت وضعیت موجودی یک مدل کالا در سه شعبه از قبل هماهنگ‌شده. پاسخ «ناموجود» تحویل معتبر است.",
        mode = TaskMode.IN_PERSON,
        commitmentType = com.example.model.CommitmentType.DOCUMENTED_EFFORT,
        assignmentMethod = AssignmentMethod.FIXED_PRICE,
        complexity = ComplexityLevel.L3,
        risk = RiskLevel.YELLOW,
        workspace = WorkspaceKind.SHOP_MARYAM,
        roleInCase = UserRoleInCase.DOER,
        locationZonePublic = "سه محدودهٔ هماهنگ‌شده مرکز شهر",
        durationMinutes = 120,
        deadlineHour = 19,
        deadlineLabel = "امروز ساعت ۱۹:۰۰",
        grossToman = 360_000L,
        commissionPercent = 12,
        unsuccessfulVisitFeeToman = 50_000L,
        executionStatus = ExecutionStatus.DELIVERED,
        paymentStatus = PaymentStatus.PAYABLE,
        disputeStatus = DisputeStatus.NONE,
        nextActionLabel = "تسویه دو شعبهٔ تأییدشده را پیگیری کن",
        agreementVersion = 1,
        assignedDoerName = "شما",
        doerEstimatedPersonalCostToman = 55_200L,
        doerEstimatedHours = 2.0,
        hasSafetyNote = "عکس چهره مشتریان، ضبط پنهانی و ثبت مسیر کامل روزانه لازم نیست و نباید درخواست شود.",
        versionHistory =
          listOf("نسخهٔ ۱ — سقف ۳۶۰٬۰۰۰ تومان (۳ شعبه مستقل × ۱۲۰٬۰۰۰ تومان؛ مراجعهٔ ناموفق ۵۰٬۰۰۰ تومان)"),
        slots =
          listOf(
            DeliverableSlot(
              id = "slot_b1",
              title = "شعبهٔ اول (مرکزی)",
              evidenceLabel = "کد مدل ثبت شد • ساعت ۱۵:۲۰ • تأیید مسئول شعبه",
              amountToman = 120_000L,
              unsuccessfulFeeToman = 50_000L,
              outcome = "found",
              isVerified = true,
            ),
            DeliverableSlot(
              id = "slot_b2",
              title = "شعبهٔ دوم (ونک)",
              evidenceLabel = "گزینهٔ «ناموجود» • ساعت ۱۶:۰۵ • تأیید مسئول شعبه",
              amountToman = 120_000L,
              unsuccessfulFeeToman = 50_000L,
              outcome = "not_found",
              isVerified = true,
            ),
            DeliverableSlot(
              id = "slot_b3",
              title = "شعبهٔ سوم (شرق)",
              evidenceLabel = "برخلاف هماهنگی تعطیل بود • تلاش تماس ثبت و تأیید شد",
              amountToman = 50_000L,
              unsuccessfulFeeToman = 50_000L,
              outcome = "closed",
              isVerified = false,
            ),
          ),
        agreementClauses =
          listOf(
            AgreementClause("تعهد تلاش مستند", "سفارش‌دهنده وضعیت موجودی همان لحظه را می‌خرد. خرید، حمل و تضمین موجودی فردا خارج از کارند."),
            AgreementClause("شعبهٔ دارای کالا یا ناموجود", "هر دو حالت با فرم تأیید مسئول شعبه ۱۲۰٬۰۰۰ تومان تسویه می‌شوند."),
            AgreementClause("شعبهٔ تعطیل برخلاف هماهنگی", "با ثبت تلاش تماس و تأیید پشتیبانی ۵۰٬۰۰۰ تومان پرداخت می‌شود."),
            AgreementClause("تفکیک اختلاف", "اختلاف بر سر یک شعبه، پرداخت اجرت دو شعبهٔ دیگر را معطل نمی‌کند."),
          ),
        requesterTrust =
          RequesterTrust(
            displayName = "فروشگاه مریم",
            tier = RequesterTier.RELIABLE,
            decisionMakerLabel = "تصمیم‌گیر: مدیر فروش",
            recentSummary = "در ۸ تحویل اخیر، معمولاً ظرف ۵ ساعت پاسخ داده و ۷ مورد را به‌موقع تسویه کرده است.",
            avgResponseHours = 5,
            onTimeSettlements = 7,
            totalReviews = 8,
          ),
      ),

      // Case Study 3 from PDF Page 12: Hybrid 3 people, 3 payouts!
      TaskCase(
        id = "case_hybrid_3_stages",
        title = "آماده‌سازی کامل ۱۰ محصول برای فروش آنلاین",
        categoryFamily = "ترکیبی",
        summaryPublic = "زنجیرهٔ سه‌مرحله‌ای از عکاسی در فروشگاه تا آماده‌سازی تصویر و فایل نهایی فروش با دستمزد جدا برای هر نفر.",
        mode = TaskMode.HYBRID,
        commitmentType = com.example.model.CommitmentType.RESULT,
        assignmentMethod = AssignmentMethod.PRIVATE_BID,
        complexity = ComplexityLevel.L3,
        risk = RiskLevel.YELLOW,
        workspace = WorkspaceKind.SHOP_MARYAM,
        roleInCase = UserRoleInCase.REQUESTER,
        locationZonePublic = "فروشگاه مرکزی + دورکاری",
        durationMinutes = 240,
        deadlineHour = 21,
        deadlineLabel = "فردا ساعت ۲۱:۰۰",
        grossToman = 1_250_000L,
        commissionPercent = 12,
        executionStatus = ExecutionStatus.IN_PROGRESS,
        paymentStatus = PaymentStatus.FUNDED,
        disputeStatus = DisputeStatus.NONE,
        nextActionLabel = "با خروجی عکس‌ها، کار مرحلهٔ بعد را بساز",
        agreementVersion = 1,
        hasSafetyNote = "پیام‌ها، شماره و بودجهٔ نفر قبلی در انتقال خروجی به مرحلهٔ بعدی خصوصی می‌مانند.",
        versionHistory = listOf("نسخهٔ ۱ — ۳ مرحله مستقل • جمع ۱٬۲۵۰٬۰۰۰ تومان • کارمزد کل ۱۵۰٬۰۰۰ تومان"),
        stages =
          listOf(
            TaskStage(
              stepNumber = 1,
              title = "عکاسی ۱۰ کالا",
              assigneeName = "نرگس موسوی",
              startCondition = "پس از رضایت فروشگاه و آماده بودن کالاها",
              acceptanceCriteria = "۲۰ عکس از ۱۰ کالا از دو زاویه همراه شناسه",
              grossToman = 600_000L,
              executionStatus = ExecutionStatus.ACCEPTED,
              paymentStatus = PaymentStatus.CONFIRMED,
              outputPreview = "۲۰ عکس نام‌گذاری‌شده با کد کالا تحویل و تأیید شد",
            ),
            TaskStage(
              stepNumber = 2,
              title = "آماده‌سازی تصویر مربعی",
              assigneeName = "امیر کریمی",
              startCondition = "پس از تأیید عکس‌ها",
              acceptanceCriteria = "۲۰ فایل مربعی با اندازه، حجم و نام توافقی",
              grossToman = 300_000L,
              executionStatus = ExecutionStatus.IN_PROGRESS,
              paymentStatus = PaymentStatus.FUNDED,
              outputPreview = "۱۲ از ۲۰ تصویر برش‌خورده آماده است",
            ),
            TaskStage(
              stepNumber = 3,
              title = "تولید فایل فروش",
              assigneeName = "سینا رضایی",
              startCondition = "پس از دریافت فهرست قیمت و خروجی مرحلهٔ دوم",
              acceptanceCriteria = "۱۰ ردیف با ارجاع صحیح به عکس‌ها و آزمون ورود فایل",
              grossToman = 350_000L,
              executionStatus = ExecutionStatus.READY,
              paymentStatus = PaymentStatus.AWAITING_PAYMENT,
              outputPreview = "منتظر ارسال فهرست قیمت از سوی خریدار",
            ),
          ),
        agreementClauses =
          listOf(
            AgreementClause("یک پاسخگو، سه خروجی", "هر نفر فقط بابت خروجی پذیرفته‌شدهٔ خودش دستمزد مستقل می‌گیرد."),
            AgreementClause("تأخیر ورودی", "اگر فروشنده قیمت‌ها را دیر بفرستد، ساعت مرحلهٔ ۳ هنوز شروع نشده و عکاس و ویرایشگر منتظر نمی‌مانند."),
            AgreementClause("حریم خصوصی بین مراحل", "فقط فایل‌های انتخابی و استاندارد نام‌گذاری به مرحلهٔ بعدی منتقل می‌شوند."),
          ),
        requesterTrust =
          RequesterTrust(
            displayName = "فروشگاه مریم",
            tier = RequesterTier.RELIABLE,
            decisionMakerLabel = "تصمیم‌گیر: مریم (مدیر فروشگاه)",
            recentSummary = "در ۸ تحویل اخیر، معمولاً ظرف ۵ ساعت پاسخ داده و ۷ مورد را به‌موقع تسویه کرده است.",
            avgResponseHours = 5,
            onTimeSettlements = 7,
            totalReviews = 8,
          ),
      ),

      // Open Marketplace Tasks (for "می‌خوام کار بگیرم" & Sina's journey!)
      TaskCase(
        id = "mkt_excel_20",
        title = "تبدیل لیست ۲۰ محصول به قالب فروشگاه",
        categoryFamily = "داده و امور دفتری",
        summaryPublic = "۲۰ ردیف محصول • قالب نمونه آماده است. فقط مرتب‌سازی نام، شناسه و قیمت به تومان. فایل اصلی پس از توافق در دسترس قرار می‌گیرد.",
        mode = TaskMode.ONLINE,
        commitmentType = com.example.model.CommitmentType.RESULT,
        assignmentMethod = AssignmentMethod.PRIVATE_BID,
        complexity = ComplexityLevel.L1,
        risk = RiskLevel.GREEN,
        workspace = WorkspaceKind.SHOP_MARYAM,
        roleInCase = UserRoleInCase.MARKET_OPEN,
        locationZonePublic = "دورکاری",
        durationMinutes = 90,
        deadlineHour = 20,
        deadlineLabel = "تا ساعت ۲۰:۰۰ امروز",
        grossToman = 350_000L,
        commissionPercent = 12,
        executionStatus = ExecutionStatus.OPEN,
        paymentStatus = PaymentStatus.AWAITING_PAYMENT,
        nextActionLabel = "پیشنهاد می‌دم",
        doerEstimatedPersonalCostToman = 0L,
        doerEstimatedHours = 1.5,
        agreementClauses =
          listOf(
            AgreementClause("نتیجه", "۲۰ ردیف محصول مطابق فایل نمونه بدون شناسه تکراری."),
            AgreementClause("خارج از تعهد", "عکاسی، نوشتن توضیح و ورود به پنل سایت."),
          ),
        proposals =
          listOf(
            Proposal(
              id = "p1",
              doerName = "سینا رضایی",
              skillTitle = "آماده‌سازی فایل فروش",
              skillLevel = DoerSkillLevel.EXPERIENCED,
              recentOnTimeText = "۹ تحویل به‌موقع از ۱۰ تعهد اخیر",
              bidToman = 350_000L,
              deliveryEta = "امروز ساعت ۱۹:۳۰",
              note = "با قالب اکسل و CSV فروشگاهی کار کرده‌ام؛ اگر قیمت نامعلوم باشد علامت می‌زنم.",
            ),
            Proposal(
              id = "p2",
              doerName = "الهام جعفری",
              skillTitle = "داده و امور دفتری",
              skillLevel = DoerSkillLevel.INDEPENDENT,
              recentOnTimeText = "۴ تحویل به‌موقع از ۴ تعهد اخیر",
              bidToman = 330_000L,
              deliveryEta = "امروز ساعت ۲۰:۰۰",
              note = "قبل از تحویل آزمون شناسه یکتا و جمع ردیف‌ها را می‌گیرم.",
            ),
            Proposal(
              id = "p3",
              doerName = "پویا نادری",
              skillTitle = "داده و امور دفتری",
              skillLevel = DoerSkillLevel.START,
              recentOnTimeText = "سابقه محدود • ۱ تمرین تأییدشده",
              bidToman = 310_000L,
              deliveryEta = "امروز ساعت ۱۹:۴۵",
              note = "امروز تا ساعت ۲۱ آزادم و روی فایل فروشگاهی نمونه تمرین کرده‌ام.",
              isNewcomerSlot = true,
            ),
          ),
        requesterTrust =
          RequesterTrust(
            displayName = "فروشگاه مریم",
            tier = RequesterTier.RELIABLE,
            decisionMakerLabel = "تصمیم‌گیر: مدیر فروش",
            recentSummary = "در ۸ تحویل اخیر، معمولاً ظرف ۵ ساعت پاسخ داده. ۷ مورد در مهلت تسویه شده.",
            avgResponseHours = 5,
            onTimeSettlements = 7,
            totalReviews = 8,
          ),
      ),

      TaskCase(
        id = "mkt_photo_shop",
        title = "عکاسی ساده از ۱۰ کالای نمایشگاهی",
        categoryFamily = "فروشگاه",
        summaryPublic = "هماهنگی با فروشگاه انجام شده است. ۲۰ عکس از ۱۰ محصول (دو زاویه) در پس‌زمینه ساده با کدگذاری شناسه کالا.",
        mode = TaskMode.IN_PERSON,
        commitmentType = com.example.model.CommitmentType.RESULT,
        assignmentMethod = AssignmentMethod.FIXED_PRICE,
        complexity = ComplexityLevel.L1,
        risk = RiskLevel.YELLOW,
        workspace = WorkspaceKind.SHOP_MARYAM,
        roleInCase = UserRoleInCase.MARKET_OPEN,
        locationZonePublic = "محدودهٔ ولیعصر (نشانی دقیق پس از توافق)",
        durationMinutes = 120,
        deadlineHour = 19,
        deadlineLabel = "تا ساعت ۱۹:۰۰ امروز",
        grossToman = 600_000L,
        commissionPercent = 12,
        passThroughExpenseToman = 200_000L,
        passThroughExpenseLabel = "چاپ برچسب کد کالا با رسید",
        unsuccessfulVisitFeeToman = 80_000L,
        executionStatus = ExecutionStatus.OPEN,
        paymentStatus = PaymentStatus.AWAITING_PAYMENT,
        nextActionLabel = "قبول با قیمت ثابت",
        doerEstimatedPersonalCostToman = 45_000L,
        doerEstimatedHours = 2.5,
        hasSafetyNote = "رضایت کتبی فروشگاه پیش از شروع ثبت می‌شود. عکاسی از چهره افراد ممنوع است.",
        agreementClauses =
          listOf(
            AgreementClause("مخارج عبوری", "هزینه چاپ تا ۲۰۰ هزار تومان با رسید جداگانه بازپرداخت و مشمول کارمزد نمی‌شود."),
            AgreementClause("مراجعهٔ ناموفق", "اگر محل بسته بود ۸۰ هزار تومان پس از تأیید پشتیبانی پرداخت می‌شود."),
          ),
        requesterTrust =
          RequesterTrust(
            displayName = "فروشگاه راد",
            tier = RequesterTier.FREQUENT,
            decisionMakerLabel = "تصمیم‌گیر: صاحب فروشگاه",
            recentSummary = "در ۱۲ تحویل اخیر، معمولاً ظرف ۳ ساعت پاسخ داده. ۱۲ تسویه به‌موقع.",
            avgResponseHours = 3,
            onTimeSettlements = 12,
            totalReviews = 12,
          ),
      ),

      TaskCase(
        id = "mkt_subtitle_8m",
        title = "زیرنویس فارسی ویدئوی آموزشی ۸ دقیقه‌ای",
        categoryFamily = "زبان و محتوا",
        summaryPublic = "فایل ویدئو و واژه‌نامه تخصصی آماده است. تحویل فایل SRT زمان‌بندی‌شده با بازبینی املایی.",
        mode = TaskMode.ONLINE,
        commitmentType = com.example.model.CommitmentType.RESULT,
        assignmentMethod = AssignmentMethod.PRIVATE_BID,
        complexity = ComplexityLevel.L1,
        risk = RiskLevel.GREEN,
        workspace = WorkspaceKind.PERSONAL,
        roleInCase = UserRoleInCase.MARKET_OPEN,
        locationZonePublic = "دورکاری",
        durationMinutes = 75,
        deadlineHour = 22,
        deadlineLabel = "تا ساعت ۲۲:۰۰ امروز",
        grossToman = 320_000L,
        commissionPercent = 12,
        executionStatus = ExecutionStatus.OPEN,
        paymentStatus = PaymentStatus.AWAITING_PAYMENT,
        nextActionLabel = "پیشنهاد می‌دم",
        doerEstimatedHours = 1.25,
        agreementClauses =
          listOf(
            AgreementClause("تحویل", "فایل SRT هماهنگ با صدا، خطای املایی حداکثر ۱ مورد."),
            AgreementClause("حقوق فایل", "انتشار نمونه‌کار تنها با اجازه کتبی خریدار مجاز است."),
          ),
        requesterTrust =
          RequesterTrust(
            displayName = "آرش (تولیدکننده محتوا)",
            tier = RequesterTier.RELIABLE,
            decisionMakerLabel = "تصمیم‌گیر: آرش",
            recentSummary = "در ۵ تحویل اخیر، معمولاً ظرف ۲ ساعت پاسخ داده. ۵ تسویه به‌موقع.",
            avgResponseHours = 2,
            onTimeSettlements = 5,
            totalReviews = 5,
          ),
      ),

      TaskCase(
        id = "mkt_duplicates_100",
        title = "پیدا کردن ردیف‌های تکراری در فایل ۱۰۰ عددی",
        categoryFamily = "داده و امور دفتری",
        summaryPublic = "ریزکار سریع: مشخص کردن موارد تکراری در جدول مشتریان (بدون شماره تلفن واقعی؛ صرفاً کد بی‌نام) و گزارش ردیف‌های مشکوک.",
        mode = TaskMode.ONLINE,
        commitmentType = com.example.model.CommitmentType.RESULT,
        assignmentMethod = AssignmentMethod.FIXED_PRICE,
        complexity = ComplexityLevel.L0,
        risk = RiskLevel.GREEN,
        workspace = WorkspaceKind.PERSONAL,
        roleInCase = UserRoleInCase.MARKET_OPEN,
        locationZonePublic = "دورکاری",
        durationMinutes = 30,
        deadlineHour = 19,
        deadlineLabel = "تا ساعت ۱۹:۰۰ امروز",
        grossToman = 140_000L,
        commissionPercent = 12,
        executionStatus = ExecutionStatus.OPEN,
        paymentStatus = PaymentStatus.AWAITING_PAYMENT,
        nextActionLabel = "قبول با قیمت ثابت",
        doerEstimatedHours = 0.5,
        agreementClauses =
          listOf(
            AgreementClause("معیار تحویل", "فایل اصلی همراه ستون وضعیت و گزارش موارد مشکوک."),
          ),
        requesterTrust =
          RequesterTrust(
            displayName = "مهتاب کریمی",
            tier = RequesterTier.FIRST_ORDER,
            decisionMakerLabel = "تصمیم‌گیر: مهتاب",
            recentSummary = "اولین سفارش • راه تماس تأیید شده و روش پرداخت مشخص است.",
            avgResponseHours = 0,
            onTimeSettlements = 0,
            totalReviews = 0,
          ),
      ),

      TaskCase(
        id = "mkt_mock_interview",
        title = "تمرین ۶۰ دقیقه‌ای مصاحبهٔ شغلی",
        categoryFamily = "آموزش",
        summaryPublic = "تمرین آنلاین برای مصاحبهٔ مدیر محصول. شامل پرسش‌گرفتن بر اساس رزومه و یادداشت ۵ نکتهٔ قابل بهبود.",
        mode = TaskMode.ONLINE,
        commitmentType = com.example.model.CommitmentType.TIME_PRESENCE,
        assignmentMethod = AssignmentMethod.DIRECT_INVITE,
        complexity = ComplexityLevel.L1,
        risk = RiskLevel.GREEN,
        workspace = WorkspaceKind.PERSONAL,
        roleInCase = UserRoleInCase.MARKET_OPEN,
        locationZonePublic = "جلسه آنلاین",
        durationMinutes = 60,
        deadlineHour = 21,
        deadlineLabel = "تا ساعت ۲۱:۰۰ امشب",
        grossToman = 280_000L,
        commissionPercent = 12,
        executionStatus = ExecutionStatus.OPEN,
        paymentStatus = PaymentStatus.AWAITING_PAYMENT,
        nextActionLabel = "پیشنهاد می‌دم",
        doerEstimatedHours = 1.0,
        agreementClauses =
          listOf(
            AgreementClause("زمان و حضور", "حضور طرفین در ساعت توافقی و تحویل یادداشت بازخورد."),
          ),
        requesterTrust =
          RequesterTrust(
            displayName = "سهیل راد",
            tier = RequesterTier.RELIABLE,
            decisionMakerLabel = "تصمیم‌گیر: سهیل",
            recentSummary = "در ۴ تحویل اخیر، معمولاً ظرف ۴ ساعت پاسخ داده. ۴ تسویه به‌موقع.",
            avgResponseHours = 4,
            onTimeSettlements = 4,
            totalReviews = 4,
          ),
      ),

      TaskCase(
        id = "mkt_hybrid_branch_check",
        title = "بررسی تابلوی ۲ شعبه + گزارش مقایسه‌ای",
        categoryFamily = "ترکیبی",
        summaryPublic = "بازدید از تابلوی بیرونی دو شعبهٔ تجاری از محدوده عمومی + جمع‌بندی وضعیت روشنایی و تمیزی در یک جدول مقایسه‌ای.",
        mode = TaskMode.HYBRID,
        commitmentType = com.example.model.CommitmentType.DOCUMENTED_EFFORT,
        assignmentMethod = AssignmentMethod.MULTI_SLOT,
        complexity = ComplexityLevel.L2,
        risk = RiskLevel.GREEN,
        workspace = WorkspaceKind.SHOP_MARYAM,
        roleInCase = UserRoleInCase.MARKET_OPEN,
        locationZonePublic = "دو شعبه در شمال و مرکز شهر",
        durationMinutes = 90,
        deadlineHour = 20,
        deadlineLabel = "تا ساعت ۲۰:۰۰ فردا",
        grossToman = 420_000L,
        commissionPercent = 12,
        unsuccessfulVisitFeeToman = 60_000L,
        executionStatus = ExecutionStatus.OPEN,
        paymentStatus = PaymentStatus.AWAITING_PAYMENT,
        nextActionLabel = "انتخاب جایگاه",
        doerEstimatedPersonalCostToman = 40_000L,
        doerEstimatedHours = 1.8,
        agreementClauses =
          listOf(
            AgreementClause("جایگاه مستقل", "هر شعبه یک گزارش و پرداخت مستقل دارد (۲۱۰ هزار تومان به ازای هر شعبه)."),
          ),
        requesterTrust =
          RequesterTrust(
            displayName = "گروه فروشگاهی البرز",
            tier = RequesterTier.ORG,
            decisionMakerLabel = "تصمیم‌گیر: مدیر عملیات",
            recentSummary = "حساب سازمانی تأییدشده • بودجه و تسویه در مهلت تعریف‌شده.",
            avgResponseHours = 6,
            onTimeSettlements = 18,
            totalReviews = 19,
          ),
      ),

      TaskCase(
        id = "mkt_discovery_messy_file",
        title = "بررسی فایل به‌هم‌ریخته و برآورد اصلاح (مرحلهٔ شناخت)",
        categoryFamily = "داده و امور دفتری",
        summaryPublic = "فایل انبارداری چند ساله با قالب‌های متفاوت. در این مرحله فقط فهرست ایرادها، یک نمونهٔ کوچک و برآورد هزینه اصلاح می‌خواهیم.",
        mode = TaskMode.ONLINE,
        commitmentType = com.example.model.CommitmentType.DISCOVERY,
        assignmentMethod = AssignmentMethod.PAID_DISCOVERY,
        complexity = ComplexityLevel.L2,
        risk = RiskLevel.YELLOW,
        workspace = WorkspaceKind.PERSONAL,
        roleInCase = UserRoleInCase.MARKET_OPEN,
        locationZonePublic = "دورکاری",
        durationMinutes = 60,
        deadlineHour = 23,
        deadlineLabel = "تا ساعت ۲۳:۰۰ فردا",
        grossToman = 200_000L,
        commissionPercent = 12,
        executionStatus = ExecutionStatus.OPEN,
        paymentStatus = PaymentStatus.AWAITING_PAYMENT,
        nextActionLabel = "پیشنهاد می‌دم",
        doerEstimatedHours = 1.0,
        agreementClauses =
          listOf(
            AgreementClause("خروجی مستقل", "فهرست ایرادها، نمونه اصلاح‌شده ۱۰ ردیف و برآورد ادامه کار. ادامه همکاری اختیاری است."),
          ),
        requesterTrust =
          RequesterTrust(
            displayName = "مهدی نادری",
            tier = RequesterTier.RELIABLE,
            decisionMakerLabel = "تصمیم‌گیر: مهدی",
            recentSummary = "در ۶ تحویل اخیر، معمولاً ظرف ۳ ساعت پاسخ داده. ۶ تسویه به‌موقع.",
            avgResponseHours = 3,
            onTimeSettlements = 6,
            totalReviews = 6,
          ),
      ),
    )

  val skillReputations: List<SkillReputation> =
    listOf(
      SkillReputation(
        id = "sk_file",
        skillName = "آماده‌سازی فایل فروش",
        level = DoerSkillLevel.EXPERIENCED,
        acceptedFromClients = "۹ تحویل پذیرفته‌شده از ۵ سفارش‌دهنده",
        recentOnTime = "۹ از ۱۰ تعهد اخیر به‌موقع",
        repeatClients = 2,
        lastActivity = "۱۲ روز پیش",
      ),
      SkillReputation(
        id = "sk_photo",
        skillName = "عکاسی محصول در محل",
        level = DoerSkillLevel.INDEPENDENT,
        acceptedFromClients = "۳ تحویل پذیرفته‌شده از ۲ سفارش‌دهنده",
        recentOnTime = "۳ از ۳ تعهد اخیر به‌موقع",
        repeatClients = 1,
        lastActivity = "۵ روز پیش",
        isLimitedHistory = true,
      ),
      SkillReputation(
        id = "sk_field",
        skillName = "بررسی میدانی و تلاش مستند",
        level = DoerSkillLevel.START,
        acceptedFromClients = "۱ تحویل در حال بررسی",
        recentOnTime = "سابقه محدود • بدون افت اعتبار",
        repeatClients = 0,
        lastActivity = "امروز",
        isLimitedHistory = true,
      ),
    )

  val myRequesterTrust =
    RequesterTrust(
      displayName = "فروشگاه مریم (حساب شما)",
      tier = RequesterTier.RELIABLE,
      decisionMakerLabel = "تصمیم‌گیر: مریم — دسترسی مالی جداگانه قابل تعریف",
      recentSummary = "در ۸ تحویل اخیر، معمولاً ظرف ۵ ساعت پاسخ داده‌اید و ۷ مورد در مهلت تسویه شده است.",
      avgResponseHours = 5,
      onTimeSettlements = 7,
      totalReviews = 8,
    )

  val initialLedger: List<LedgerEntry> =
    listOf(
      LedgerEntry(
        id = "led_1",
        caseId = "case_hybrid_3_stages",
        title = "مرحلهٔ ۱ عکاسی ۱۰ کالا (نرگس)",
        dateLabel = "دیروز • ساعت ۱۷:۴۰",
        grossToman = 600_000L,
        commissionToman = 72_000L,
        paymentStatus = PaymentStatus.CONFIRMED,
        isIncoming = false,
      ),
      LedgerEntry(
        id = "led_2",
        caseId = "case_branch_stock_3",
        title = "بررسی موجودی ۳ شعبه (۲ شعبه تأییدشده + ۱ مراجعهٔ ناموفق)",
        dateLabel = "امروز • ساعت ۱۶:۳۰",
        grossToman = 290_000L,
        commissionToman = 34_800L,
        paymentStatus = PaymentStatus.PAYABLE,
        isIncoming = true,
      ),
      LedgerEntry(
        id = "led_3",
        caseId = "case_sales_file_20",
        title = "فایل فروش ۲۰ محصول (نسخهٔ ۱)",
        dateLabel = "امروز • ساعت ۱۵:۵۰",
        grossToman = 350_000L,
        commissionToman = 42_000L,
        paymentStatus = PaymentStatus.FUNDED,
        isIncoming = false,
      ),
      LedgerEntry(
        id = "led_4",
        caseId = "mkt_photo_shop",
        title = "عکاسی + چاپ برچسب کد (مخارج عبوری)",
        dateLabel = "۳ روز پیش",
        grossToman = 600_000L,
        commissionToman = 72_000L,
        passThroughToman = 200_000L,
        paymentStatus = PaymentStatus.CONFIRMED,
        isIncoming = true,
      ),
    )

  // Page 20 Unit Economics Table (all values in thousand Toman at 12% pilot rate)
  val unitEconomicsRows: List<UnitEconomicsRow> =
    listOf(
      UnitEconomicsRow(
        typeName = "یک ریزکار",
        wageK = 80.0,
        commissionK = 9.6,
        paymentCostK = 2.0,
        supportCostK = 8.0,
        lossAllowanceK = 2.0,
        acquisitionK = 6.0,
      ),
      UnitEconomicsRow(
        typeName = "بستهٔ ۵ ریزکار",
        wageK = 400.0,
        commissionK = 48.0,
        paymentCostK = 5.0,
        supportCostK = 14.0,
        lossAllowanceK = 4.0,
        acquisitionK = 10.0,
      ),
      UnitEconomicsRow(
        typeName = "فایل فروش",
        wageK = 350.0,
        commissionK = 42.0,
        paymentCostK = 4.0,
        supportCostK = 8.0,
        lossAllowanceK = 3.0,
        acquisitionK = 12.0,
      ),
      UnitEconomicsRow(
        typeName = "عکس فروشگاه",
        wageK = 600.0,
        commissionK = 72.0,
        paymentCostK = 7.0,
        supportCostK = 18.0,
        lossAllowanceK = 8.0,
        acquisitionK = 16.0,
      ),
    )

  // Page 30 Decision Metrics
  val pilotMetrics: List<PilotMetric> =
    listOf(
      PilotMetric(
        question = "واگذاری ممکن است؟",
        formula = "درخواست دارای توافق قطعی تقسیم بر کل معتبر",
        thresholdLabel = "حداقل ۷۰٪ (۲۰ درخواست)",
        currentValueLabel = "۷۰٪",
        rawCountLabel = "۱۴ از ۲۰",
        status = "pass",
      ),
      PilotMetric(
        question = "قولمان را نگه می‌داریم؟",
        formula = "موفق مطابق معیار و تسویه‌شده تقسیم بر کل توافق‌ها",
        thresholdLabel = "حداقل ۸۰٪ پس از موعد",
        currentValueLabel = "۸۵٫۷٪",
        rawCountLabel = "۱۲ از ۱۴",
        status = "pass",
      ),
      PilotMetric(
        question = "تقاضا برمی‌گردد؟",
        formula = "مشتریان مستقل با تسویه دوم طی ۳۰ روز",
        thresholdLabel = "حداقل ۳۰٪ (۱۰ مشتری واجد)",
        currentValueLabel = "شواهد ناکافی",
        rawCountLabel = "۶ مشتری واجد",
        status = "watch",
      ),
      PilotMetric(
        question = "آیا کار برای مجری می‌صرفد؟",
        formula = "خالص ساعتی واقعی در برابر کف اعلام‌شده",
        thresholdLabel = "حداقل ۸۰٪ موارد سنجیده",
        currentValueLabel = "۸۳٪",
        rawCountLabel = "۱۰ از ۱۲",
        status = "pass",
      ),
    )

  // Page 29 6-Week Pilot Calendar
  val pilotWeeks: List<PilotWeekItem> =
    listOf(
      PilotWeekItem(1, "مصاحبه، جمع‌آوری نمونهٔ واقعی، تعیین توان پشتیبانی و مسیر پرداخت", "مسئول محصول • دو نمونه توافق و فهرست شرایط رد", true),
      PilotWeekItem(2, "پیشنهاد دستی اولین درخواست‌ها به افراد آزاد و ثبت علت شکست", "مسئول عملیات • شرح، پیشنهاد، زمان و دلیل رد", true),
      PilotWeekItem(3, "سنجش جداگانه آنلاین و حضوری؛ مقایسه فرم کوتاه و کامل", "مسئول محصول • اثر بر تکمیل ثبت و بازگشت ابهام", false),
      PilotWeekItem(4, "پیشنهاد فایل فروش به خریدار عکس با حفظ سفارش مستقل", "مسئول فروش • نرخ خرید مرحله دوم و هزینه هماهنگی", false),
      PilotWeekItem(5, "امکان تکرار با قیمت واقعی برای مشتریان قبلی", "مسئول عملیات • دقیقه پشتیبانی و خالص ساعتی", false),
      PilotWeekItem(6, "پیگیری پرونده‌های باز، تطبیق رسیدها و تصمیم درباره هر مسیر", "تیم • ادامه، تغییر یا توقف جداگانه هر مسیر", false),
    )

  // Page 31 Copyable Plain-Text Agreement Snippets
  val copyableSnippets: List<CopyableSnippet> =
    listOf(
      CopyableSnippet(
        title = "متن درخواست",
        subtitle = "قابل ارسال پیش از شروع کار",
        body = "تا [زمان و تاریخ] در [آنلاین یا محدودهٔ مجاز]، [خروجی یا تلاش مشخص] را می‌خواهم. [ورودی و اجازه‌ها] را تا [زمان] آماده می‌کنم. [موارد بیرون از تعهد] جدا هستند.",
      ),
      CopyableSnippet(
        title = "شرط پذیرش و استثنا",
        subtitle = "جلوگیری از «از طرح خوشم نیامد»",
        body = "[مسئول] تا [مهلت] با [معیار، نمونه و مدرک] بررسی می‌کند. [تعداد] نوبت اصلاح در همین محدوده است. برای سکوت، تأخیر ورودی و لغو، [رویه و مبلغ] را می‌پذیریم.",
      ),
      CopyableSnippet(
        title = "پول، مخارج و دسترسی",
        subtitle = "شفافیت کامل پیش از قبول",
        body = "اجرت [مبلغ]، مخارج مجاز تا [سقف]، کارمزد [مبلغ] و دریافتی مورد انتظار [مبلغ] است. روش و موعد پرداخت [شرح] است. دسترسی، حق استفاده، انتشار و زمان حذف [شرایط] دارد. تغییر فقط با تأیید طرفین اعمال می‌شود.",
      ),
    )

  // Red-flag safety keywords from Page 14 & 19
  val blockedSafetyKeywords =
    listOf("نظر جعلی", "اجاره حساب", "رمز یکبارمصرف", "رمز یک‌بارمصرف", "تقلب امتحانی", "تعقیب")

  val orangeReviewKeywords =
    listOf("سند هویتی", "محرمانه", "فضای خصوصی", "دارایی باارزش", "کارت ملی", "بیمار")
}
