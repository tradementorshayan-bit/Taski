package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.model.AssignmentMethod
import com.example.model.CommitmentType
import com.example.model.ComplexityLevel
import com.example.model.RiskLevel
import com.example.model.TaskMode
import com.example.model.TaskTemplate
import com.example.model.WorkspaceKind
import com.example.ui.components.ContextualInfoButton
import com.example.ui.components.InlineHintStrip
import com.example.ui.components.InteractiveRiskComplexityMatrix
import com.example.ui.components.MoneySplitBar
import com.example.ui.components.PillTag
import com.example.ui.components.RiskBadge
import com.example.ui.components.StrategyCallout
import com.example.ui.components.TaskyarCheckCircle
import com.example.ui.components.TaskyarChip
import com.example.ui.components.TaskyarPrecisionSlider
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.calculateNetTakeHome
import com.example.ui.util.formatShortToman
import com.example.ui.util.formatToman
import com.example.ui.util.toPersianNumber
import com.example.viewmodel.CreateDraft

private val StudioStepTitles =
  listOf(
    "چه نتیجه‌ای می‌خواهی؟",
    "روش اجرا و تعهد",
    "مبلغ، مهلت و سقف",
    "ارزیابی ریسک و پیچیدگی",
    "مرور نهایی و سه محدوده دید",
  )

private val StudioStepShortLabels =
  listOf("شرح", "اجرا", "مبلغ", "ریسک", "انتشار")

private val StudioStepHelpTips =
  listOf(
    "شرح ساده و قابل فهم بنویس یا یکی از قالب‌های آماده را لمس کن." to
      listOf("در این مرحله نیازی به انتخاب دسته یا نوشتن نشانی نیست.", "عدد و خروجی مورد انتظار (مثلاً ۲۰ ردیف فایل) را دقیق بنویس."),
    "حالت اجرا و نوع تعهد، نحوهٔ تحویل و بررسی نهایی را تعیین می‌کنند." to
      listOf("آنلاین: بدون نشانی و با فایل قابل بررسی.", "حضوری: فقط محدودهٔ تقریبی نمایش داده می‌شود.", "تلاش مستند یعنی نتیجهٔ ناموجود با مدرک هم معتبر است."),
    "اجرت کل، کارمزد ۱۲٪ و دریافتی خالص مجری به‌صورت شفاف تفکیک می‌شوند." to
      listOf("مخارج عبوری با رسید (مثل چاپ) شامل کارمزد نمی‌شوند.", "ریزکارهای زیر ۱۰۰ هزار تومان هشدار اقتصادی می‌گیرند."),
    "پیچیدگی اجرا و ریسک دسترسی به‌صورت مستقل سنجیده می‌شوند." to
      listOf("قرمز: درخواست مغایر قواعد ایمنی است و مسدود می‌شود.", "نارنجی: پیش از انتشار در صف بررسی انسانی قرار می‌گیرد."),
    "پیش از انتشار ببین چه کسی در هر مرحله به اطلاعات کار دسترسی دارد." to
      listOf("عموم فقط خلاصه و محدودهٔ تقریبی را می‌بینند.", "فایل‌ها و نشانی دقیق تنها پس از توافق در اختیار مجری منتخب قرار می‌گیرد."),
  )

/**
 * Architectural 5-Step Task Creation Studio:
 * Clickable numbered stepped progress rail -> distinct spatial layout per step:
 * 0 Prompt + numbered templates | 1 Visual mode cards + commitment choices |
 * 2 Dark Receipt Pricing Hero + sunken sliders | 3 Interactive Risk×Complexity Studio |
 * 4 Stepped 3-Scope Visibility Map.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateTaskScreen(
  draft: CreateDraft,
  riskLevel: RiskLevel,
  complexityLevel: ComplexityLevel,
  onUpdateDraft: ((CreateDraft) -> CreateDraft) -> Unit,
  onSelectTemplate: (TaskTemplate) -> Unit,
  onPublish: () -> Unit,
  onOpenHelpGuide: () -> Unit = {},
  reducedMotion: Boolean = false,
  hasFloatingDock: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  val netToman = calculateNetTakeHome(draft.grossToman, 12)
  val commToman = draft.grossToman - netToman

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    // 1. Numbered Stepped Progress Rail Header (Tonal Surface Band)
    Column(
      modifier = Modifier.fillMaxWidth().background(colors.surfaceAlt),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier =
          Modifier.widthIn(max = TaskyarSize.maxReadableWidth)
            .fillMaxWidth()
            .padding(start = TaskyarSpacing.md, end = TaskyarSpacing.md, top = TaskyarSpacing.md, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Clickable numbered step rail
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StudioStepShortLabels.forEachIndexed { idx, shortLbl ->
            val isCompleted = idx < draft.step
            val isCurrent = idx == draft.step
            val nodeBg by animateColorAsState(
              when {
                isCurrent -> colors.tealAccent
                isCompleted -> colors.tealContainer
                else -> MaterialTheme.colorScheme.surface
              },
              spring(),
              label = "step_node_bg_$idx",
            )
            val nodeBorder by animateColorAsState(
              when {
                isCurrent || isCompleted -> colors.tealAccent
                else -> colors.hairline
              },
              spring(),
              label = "step_node_bd_$idx",
            )
            val clickable = idx <= draft.step
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
              modifier =
                Modifier.clip(RoundedCornerShape(TaskyarRadius.xs))
                  .clickable(enabled = clickable) { onUpdateDraft { it.copy(step = idx) } }
                  .padding(horizontal = 2.dp, vertical = 2.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(28.dp)
                    .clip(CircleShape)
                    .background(nodeBg)
                    .let { m ->
                      if (!isCurrent) m else m
                    },
                contentAlignment = Alignment.Center,
              ) {
                Surface(
                  shape = CircleShape,
                  color = nodeBg,
                  border = BorderStroke(1.2.dp, nodeBorder),
                  modifier = Modifier.size(28.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                      Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.tealText, modifier = Modifier.size(15.dp))
                    } else {
                      Text(
                        (idx + 1).toPersianNumber(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrent) (if (colors.isDark) colors.navyHeroDeep else Color.White) else colors.mutedInk,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                  }
                }
              }
              Text(
                shortLbl,
                style = MaterialTheme.typography.labelSmall,
                color = if (isCurrent) colors.tealText else colors.mutedInk,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
              )
            }
            if (idx < StudioStepShortLabels.lastIndex) {
              Box(
                modifier =
                  Modifier.weight(1f)
                    .padding(bottom = 18.dp, start = 2.dp, end = 2.dp)
                    .height(2.dp)
                    .background(if (idx < draft.step) colors.tealAccent else colors.hairline)
              )
            }
          }
        }

        // Current Step Title + Context Pill
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              if (draft.linkedFromTaskId != null) "کار متصل به پروندهٔ قبلی" else "گام ${(draft.step + 1).toPersianNumber()} از ۵ • ثبت کار جدید",
              style = MaterialTheme.typography.labelSmall,
              color = colors.tealText,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              StudioStepTitles.getOrElse(draft.step) { "" },
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
              fontWeight = FontWeight.Bold,
            )
          }
          val stepHelp = StudioStepHelpTips.getOrElse(draft.step) { StudioStepHelpTips.first() }
          ContextualInfoButton(
            title = "راهنمای گام ${(draft.step + 1).toPersianNumber()}",
            description = stepHelp.first,
            tips = stepHelp.second,
            onOpenFullGuide = onOpenHelpGuide,
            testTag = "create_step_info_button",
          )
        }
      }
      HorizontalDivider(color = colors.hairline)
    }

    // 2. Step Body
    AnimatedContent(targetState = draft.step, label = "create_wizard_step", modifier = Modifier.weight(1f)) { step ->
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = TaskyarSpacing.md, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        when (step) {
          0 -> {
            item {
              Column(
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                TaskyarTextField(
                  value = draft.rawRequest,
                  onValueChange = { txt -> onUpdateDraft { it.copy(rawRequest = txt) } },
                  label = "با زبان ساده بنویس چه کاری می‌خواهی",
                  placeholder = "مثلاً: برای ۲۰ محصول فایل فروش آماده بارگذاری می‌خواهم...",
                  singleLine = false,
                  minLines = 3,
                  maxLines = 5,
                  modifier = Modifier.testTag("create_raw_request_input"),
                )
                InlineHintStrip(
                  text = "می‌توانی محاوره‌ای بنویسی؛ در گام‌های بعد مبلغ، مهلت و ریسک را دقیق تنظیم می‌کنی.",
                )
              }
            }
            item {
              Column(
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text("شروع سریع", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  listOf(
                    "فایل فروش ۲۰ محصول" to "۲۰ ردیف محصول با شناسه و قیمت آماده شود",
                    "زیرنویس ویدئوی کوتاه" to "ویدئوی ۸ دقیقه‌ای آموزشی را زیرنویس فارسی کن",
                    "بررسی موجودی شعبه" to "موجودی یک مدل کالا را در سه شعبه همکار ثبت کن",
                  ).forEach { (chipLabel, text) ->
                    TaskyarChip(
                      label = chipLabel,
                      selected = draft.rawRequest == text,
                      onClick = { onUpdateDraft { it.copy(rawRequest = text, title = chipLabel) } },
                    )
                  }
                }
              }
            }
            item {
              Column(
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text("یا انتخاب از قالب‌های آماده", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Column(modifier = Modifier.fillMaxWidth()) {
                  HorizontalDivider(color = colors.hairline)
                  TaskyarSeedData.templates.forEachIndexed { idx, tpl ->
                    val num = (idx + 1).toPersianNumber().padStart(2, '۰')
                    val selected = draft.selectedTemplateId == tpl.id
                    Row(
                      modifier =
                        Modifier.fillMaxWidth()
                          .height(IntrinsicSize.Min)
                          .background(if (selected) colors.tealContainer.copy(alpha = 0.55f) else Color.Transparent)
                          .clickable { onSelectTemplate(tpl) },
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Box(
                        modifier =
                          Modifier.width(3.dp)
                            .fillMaxHeight()
                            .background(if (selected) colors.tealAccent else Color.Transparent)
                      )
                      Row(
                        modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                      ) {
                        Text(
                          num,
                          style = MaterialTheme.typography.labelLarge,
                          color = if (selected) colors.tealText else colors.mutedInk,
                          fontWeight = FontWeight.Bold,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                          Text(
                            tpl.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) colors.tealText else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                          Text(
                            "${tpl.mode.label} • ${tpl.paymentUnit}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedInk,
                          )
                        }
                        if (selected) {
                          Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.tealText, modifier = Modifier.size(19.dp))
                        } else {
                          Text(tpl.suggestedGrossToman.formatShortToman(false), style = MaterialTheme.typography.labelMedium, color = colors.tealText, fontWeight = FontWeight.SemiBold)
                        }
                      }
                    }
                    HorizontalDivider(color = colors.hairline)
                  }
                }
              }
            }
          }

          1 -> {
            item {
              Box(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
                TaskyarTextField(
                  value = draft.title,
                  onValueChange = { txt -> onUpdateDraft { it.copy(title = txt) } },
                  label = "عنوان کوتاه و روشن",
                )
              }
            }
            item {
              Column(
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text("شیوه اجرای کار", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  TaskMode.entries.forEach { mode ->
                    val sel = draft.mode == mode
                    val icon =
                      when (mode) {
                        TaskMode.ONLINE -> Icons.Outlined.Wifi
                        TaskMode.IN_PERSON -> Icons.Outlined.LocationOn
                        TaskMode.HYBRID -> Icons.Outlined.Layers
                      }
                    Surface(
                      onClick = { onUpdateDraft { it.copy(mode = mode) } },
                      shape = RoundedCornerShape(TaskyarRadius.md),
                      color = if (sel) colors.tealContainer else MaterialTheme.colorScheme.surface,
                      border = BorderStroke(if (sel) 1.5.dp else 1.dp, if (sel) colors.tealAccent else colors.hairline),
                      modifier = Modifier.weight(1f),
                    ) {
                      Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Icon(icon, contentDescription = null, tint = if (sel) colors.tealText else colors.mutedInk, modifier = Modifier.size(22.dp))
                        Text(
                          mode.label,
                          style = MaterialTheme.typography.labelLarge,
                          color = if (sel) colors.tealText else MaterialTheme.colorScheme.onSurface,
                          fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                        )
                      }
                    }
                  }
                }
              }
            }
            item {
              Column(
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text("نوع تعهد و پذیرش", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  CommitmentType.entries.forEach { ct ->
                    val sel = draft.commitmentType == ct
                    Surface(
                      onClick = { onUpdateDraft { it.copy(commitmentType = ct) } },
                      shape = RoundedCornerShape(TaskyarRadius.md),
                      color = if (sel) colors.tealContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                      border = BorderStroke(if (sel) 1.4.dp else 1.dp, if (sel) colors.tealAccent else colors.hairline),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                        Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(if (sel) colors.tealAccent else Color.Transparent))
                        Row(
                          modifier = Modifier.weight(1f).padding(horizontal = 13.dp, vertical = 13.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                              ct.label,
                              style = MaterialTheme.typography.titleSmall,
                              fontWeight = FontWeight.Bold,
                              color = if (sel) colors.tealText else MaterialTheme.colorScheme.onSurface,
                            )
                            Text(ct.shortHint, style = MaterialTheme.typography.bodySmall, color = colors.mutedInk)
                          }
                          if (sel) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.tealText, modifier = Modifier.size(20.dp))
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
            item {
              Column(
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text("پیوست فایل مرجع / نمونه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  listOf("فایل_نمونه_فروش.xlsx", "راهنمای_نام‌گذاری.pdf", "عکس_مرجع.jpg").forEach { fname ->
                    val added = draft.attachments.contains(fname)
                    TaskyarChip(
                      label = fname,
                      selected = added,
                      leadingIcon = if (added) Icons.Rounded.Close else Icons.Rounded.AttachFile,
                      onClick = { onUpdateDraft { it.copy(attachments = if (added) it.attachments - fname else it.attachments + fname) } },
                    )
                  }
                }
              }
            }
            item {
              Row(
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("فضای کار:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                listOf(WorkspaceKind.PERSONAL, WorkspaceKind.SHOP_MARYAM).forEach { ws ->
                  TaskyarChip(label = ws.label, selected = draft.workspace == ws, onClick = { onUpdateDraft { it.copy(workspace = ws) } })
                }
              }
            }
            if (draft.mode != TaskMode.ONLINE) {
              item {
                Column(
                  modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  TaskyarTextField(value = draft.locationZone, onValueChange = { txt -> onUpdateDraft { it.copy(locationZone = txt) } }, label = "محدودهٔ تقریبی عمومی")
                  Surface(
                    onClick = { onUpdateDraft { it.copy(hasVenueConsent = !it.hasVenueConsent) } },
                    shape = RoundedCornerShape(TaskyarRadius.md),
                    color = colors.amberContainer,
                    border = BorderStroke(1.dp, colors.amberBorder),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                      TaskyarCheckCircle(
                        checked = draft.hasVenueConsent,
                        onToggle = { onUpdateDraft { it.copy(hasVenueConsent = !it.hasVenueConsent) } },
                        accentColor = colors.amberAccent,
                      )
                      Text("تأیید می‌کنم هماهنگی و رضایت محل پیش از حضور انجام می‌شود.", style = MaterialTheme.typography.bodySmall, color = colors.amberInk, modifier = Modifier.weight(1f))
                    }
                  }
                }
              }
            } else {
              item {
                Box(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
                  StrategyCallout("حریم خصوصی خودکار", "چون این تسک آنلاین است، هیچ نشانی یا موقعیت مکانی از تو پرسیده نمی‌شود.")
                }
              }
            }
          }

          2 -> {
            // Bold Receipt-Style Dark Hero Financial Readout
            item {
              val heroBg = if (colors.isDark) colors.surfaceElevated else colors.navyHero
              val onHero = Color.White
              val onHeroMuted = Color.White.copy(alpha = 0.72f)
              Surface(
                shape = RoundedCornerShape(TaskyarRadius.xl),
                color = heroBg,
                border = if (colors.isDark) BorderStroke(1.dp, colors.cardBorder) else null,
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(20.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Text("دریافتی خالص مجری (پس از ۱۲٪ کارمزد)", style = MaterialTheme.typography.labelSmall, color = onHeroMuted)
                  Text(netToman.formatToman(), style = MaterialTheme.typography.displaySmall, color = onHero, fontWeight = FontWeight.Bold)
                  MoneySplitBar(
                    netToman = netToman,
                    commissionToman = commToman,
                    passThroughToman = draft.passThroughToman,
                    reducedMotion = reducedMotion,
                  )
                  HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                  Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text("اجرت کل", style = MaterialTheme.typography.labelSmall, color = onHeroMuted)
                      Text(draft.grossToman.formatShortToman(false), style = MaterialTheme.typography.titleSmall, color = onHero, fontWeight = FontWeight.Bold)
                    }
                    VerticalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(horizontal = 12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text("کارمزد ۱۲٪", style = MaterialTheme.typography.labelSmall, color = onHeroMuted)
                      Text(commToman.formatShortToman(false), style = MaterialTheme.typography.titleSmall, color = onHero, fontWeight = FontWeight.Bold)
                    }
                    if (draft.passThroughToman > 0L) {
                      VerticalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(horizontal = 12.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text("عبوری", style = MaterialTheme.typography.labelSmall, color = onHeroMuted)
                        Text(draft.passThroughToman.formatShortToman(false), style = MaterialTheme.typography.titleSmall, color = colors.amberAccent, fontWeight = FontWeight.Bold)
                      }
                    }
                  }
                }
              }
            }
            item {
              Column(
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text("مبالغ پیشنهادی", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  listOf(150_000L, 250_000L, 350_000L, 600_000L, 1_000_000L).forEach { preset ->
                    TaskyarChip(
                      label = preset.formatShortToman(false),
                      selected = draft.grossToman == preset,
                      onClick = { onUpdateDraft { it.copy(grossToman = preset) } },
                    )
                  }
                }
              }
            }
            // Sunken Sliders Control Band
            item {
              Surface(
                shape = RoundedCornerShape(TaskyarRadius.lg),
                color = colors.surfaceAlt,
                border = BorderStroke(1.dp, colors.hairline),
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("تنظیم دقیق اجرت", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(draft.grossToman.formatShortToman(), style = MaterialTheme.typography.labelLarge, color = colors.tealText, fontWeight = FontWeight.Bold)
                  }
                  TaskyarPrecisionSlider(
                    value = (draft.grossToman / 10_000f),
                    onValueChange = { v -> onUpdateDraft { it.copy(grossToman = (v.toLong() * 10_000L)) } },
                    valueRange = 8f..150f,
                  )
                  HorizontalDivider(color = colors.hairline)
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("مهلت تحویل: ساعت ${draft.deadlineHour.toPersianNumber()}:۰۰", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text("مدت: ${draft.durationMinutes.toPersianNumber()} دقیقه", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                  }
                  TaskyarPrecisionSlider(
                    value = draft.deadlineHour.toFloat(),
                    onValueChange = { h -> onUpdateDraft { it.copy(deadlineHour = h.toInt()) } },
                    valueRange = 12f..23f,
                    steps = 10,
                    accentColor = if (colors.isDark) colors.blueInfo else colors.navyHero,
                  )
                }
              }
            }
            item {
              Column(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("روش واگذاری", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  AssignmentMethod.entries.forEach { method ->
                    TaskyarChip(label = method.label, selected = draft.assignmentMethod == method, onClick = { onUpdateDraft { it.copy(assignmentMethod = method) } })
                  }
                }
              }
            }
            item {
              Box(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
                TaskyarTextField(
                  value = if (draft.passThroughToman == 0L) "" else draft.passThroughToman.toString(),
                  onValueChange = { v -> onUpdateDraft { it.copy(passThroughToman = v.filter(Char::isDigit).toLongOrNull() ?: 0L) } },
                  label = "مخارج عبوری مجاز با رسید (بدون کارمزد)",
                  placeholder = "مثلاً: ۲۰۰۰۰۰ بابت چاپ",
                )
              }
            }
            if (draft.grossToman < 150_000L) {
              item {
                Box(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
                  StrategyCallout("هشدار اقتصاد ریزکار", "ریزکارهای زیر ۱۰۰ هزار تومان با کارمزد ۱۲٪ ممکن است هزینه پشتیبانی را پوشش ندهند.", isAmber = true)
                }
              }
            }
          }

          3 -> {
            item {
              Column(
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Column {
                    Text("ماتریس پیچیدگی و ریسک", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("ارزیابی مستقل ایمنی و سطح اجرا", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                  }
                  RiskBadge(risk = riskLevel)
                }
                InteractiveRiskComplexityMatrix(
                  risk = riskLevel,
                  complexity = complexityLevel,
                  reducedMotion = reducedMotion,
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Text("پیچیدگی اجرا", style = MaterialTheme.typography.labelMedium, color = colors.mutedInk)
                  PillTag("سطح ${complexityLevel.code.toPersianNumber()} • ${complexityLevel.label}", colors.surfaceAlt, MaterialTheme.colorScheme.onSurface)
                }
                Text(riskLevel.policy, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            item {
              Box(modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth()) {
                when (riskLevel) {
                  RiskLevel.RED -> StrategyCallout("انتشار مسدود شد", "عبارت مغایر با قواعد ایمنی تسکی شناسایی شد (نظر جعلی، اجاره حساب یا رمز یک‌بارمصرف).", isDanger = true)
                  RiskLevel.ORANGE -> StrategyCallout("توقف پیش از انتشار برای بررسی انسانی", "به دلیل اشاره به داده یا فضای حساس، در صف بررسی انسانی قرار می‌گیرد.", isAmber = true)
                  else -> StrategyCallout("وضعیت ایمنی مناسب است", "این درخواست با کنترل‌های استاندارد تسکی قابل انتشار است.")
                }
              }
            }
            item {
              Surface(
                shape = RoundedCornerShape(TaskyarRadius.md),
                color = colors.surfaceAlt,
                border = BorderStroke(1.dp, colors.hairline),
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text("آزمایش سریع موتور تشخیص ریسک", style = MaterialTheme.typography.labelMedium, color = colors.mutedInk, fontWeight = FontWeight.SemiBold)
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskyarSecondaryButton(text = "تست قرمز", onClick = { onUpdateDraft { it.copy(rawRequest = "${it.rawRequest} ثبت نظر جعلی") } }, tint = colors.coralAccent, borderColor = colors.coralBorder, modifier = Modifier.weight(1f))
                    TaskyarSecondaryButton(text = "تست نارنجی", onClick = { onUpdateDraft { it.copy(rawRequest = "${it.rawRequest} سند هویتی محرمانه") } }, tint = colors.amberInk, borderColor = colors.amberBorder, modifier = Modifier.weight(1f))
                  }
                }
              }
            }
          }

          4 -> {
            item {
              Surface(
                shape = RoundedCornerShape(TaskyarRadius.xl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, colors.hairline),
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${draft.mode.label} • ${draft.commitmentType.label}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                    RiskBadge(risk = riskLevel)
                  }
                  Text(draft.title.ifBlank { draft.rawRequest.take(48) }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                  HorizontalDivider(color = colors.hairline)
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                      Text("دریافتی خالص مجری", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                      Text(netToman.formatToman(), style = MaterialTheme.typography.headlineSmall, color = colors.tealText, fontWeight = FontWeight.Bold)
                    }
                    Text("مهلت تا ${draft.deadlineHour.toPersianNumber()}:۰۰", style = MaterialTheme.typography.labelMedium, color = colors.mutedInk, fontWeight = FontWeight.Medium)
                  }
                }
              }
            }
            // Stepped 3-Scope Visibility Timeline Map
            item {
              Column(
                modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text("نقشهٔ دسترسی اطلاعات (سه محدوده دید)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                SteppedScopeNode(
                  icon = Icons.Outlined.Public,
                  stepNumber = "۱",
                  title = "دید عمومی (پیش از توافق)",
                  detail = "تا ساعت ${draft.deadlineHour.toPersianNumber()}:۰۰ • محدوده: ${draft.locationZone} • پیوست‌ها: ${if (draft.attachments.isEmpty()) "ندارد" else "${draft.attachments.size.toPersianNumber()} فایل (پس از توافق)"}",
                  accentColor = colors.tealAccent,
                  accentContainer = colors.tealContainer,
                  accentInk = colors.tealText,
                  isLast = false,
                )
                SteppedScopeNode(
                  icon = Icons.Outlined.Lock,
                  stepNumber = "۲",
                  title = "مجری منتخب (پس از توافق)",
                  detail = "دسترسی فقط به ورودی ضروری همین تسک، نشانی دقیق (در کار حضوری) و شرط پذیرش.",
                  accentColor = if (colors.isDark) colors.blueInfo else colors.navyHero,
                  accentContainer = colors.surfaceAlt,
                  accentInk = MaterialTheme.colorScheme.onSurface,
                  isLast = false,
                )
                SteppedScopeNode(
                  icon = Icons.Outlined.SupportAgent,
                  stepNumber = "۳",
                  title = "پشتیبان / داور (فقط در صورت ارجاع)",
                  detail = "فقط در پرونده ارجاع‌شده با ثبت علت، بندهای مرتبط و شواهد لازم را می‌بیند.",
                  accentColor = colors.amberAccent,
                  accentContainer = colors.amberContainer,
                  accentInk = colors.amberInk,
                  isLast = true,
                )
              }
            }
          }
        }
        item { Spacer(Modifier.height(10.dp)) }
      }
    }

    // 3. Sticky Bottom Action Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
    ) {
      Column {
        HorizontalDivider(color = colors.hairline)
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          Row(
            modifier = Modifier.widthIn(max = TaskyarSize.maxReadableWidth).fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (draft.step > 0) {
              TaskyarSecondaryButton(
                text = "قبلی",
                onClick = { onUpdateDraft { it.copy(step = it.step - 1) } },
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                height = 48.dp,
              )
            } else {
              Column(modifier = Modifier.padding(end = 4.dp)) {
                Text("خالص مجری", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                Text(netToman.formatShortToman(), style = MaterialTheme.typography.labelLarge, color = colors.tealText, fontWeight = FontWeight.Bold)
              }
            }

            if (draft.step < 4) {
              TaskyarPrimaryButton(
                text = "ادامه",
                onClick = { onUpdateDraft { it.copy(step = it.step + 1) } },
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                useDarkSpruce = false,
                enabled = draft.step != 0 || draft.rawRequest.isNotBlank() || draft.title.isNotBlank(),
                height = 48.dp,
                modifier = Modifier.weight(1f).testTag("create_next_step_button"),
              )
            } else {
              val blocked = riskLevel == RiskLevel.RED
              TaskyarPrimaryButton(
                text = if (blocked) "مسدود (مغایر قواعد)" else if (riskLevel == RiskLevel.ORANGE) "ارسال برای بررسی" else "انتشار تسک",
                onClick = onPublish,
                icon = if (blocked) Icons.Rounded.Block else Icons.Rounded.Publish,
                enabled = !blocked,
                height = 48.dp,
                modifier = Modifier.weight(1f).testTag("create_publish_button"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SteppedScopeNode(
  icon: ImageVector,
  stepNumber: String,
  title: String,
  detail: String,
  accentColor: Color,
  accentContainer: Color,
  accentInk: Color,
  isLast: Boolean,
) {
  val colors = TaskyarColors.current
  Row(
    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Box(
        modifier = Modifier.size(36.dp).clip(CircleShape).background(accentContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = accentInk, modifier = Modifier.size(18.dp))
      }
      if (!isLast) {
        Box(modifier = Modifier.width(2.dp).weight(1f).padding(vertical = 4.dp).background(colors.hairline))
      }
    }
    Column(
      modifier = Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 14.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        "محدودهٔ $stepNumber • $title",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
