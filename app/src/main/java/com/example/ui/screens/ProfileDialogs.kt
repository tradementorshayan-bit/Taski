package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.UserProfile
import com.example.model.WorkspaceKind
import com.example.ui.components.PillTag
import com.example.ui.components.TaskyarChip
import com.example.ui.components.TaskyarLogoMark
import com.example.ui.components.TaskyarModalDialog
import com.example.ui.components.TaskyarPrecisionSlider
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.theme.TaskyarColors
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpacing
import com.example.ui.util.toPersianNumber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileDialog(
  profile: UserProfile,
  onDismiss: () -> Unit,
  onSave: (
    displayName: String,
    roleTagline: String,
    cityZone: String,
    email: String,
    bio: String,
    hourlyFloorK: Int,
    freeUntilHourDefault: Int,
    defaultWorkspace: WorkspaceKind,
  ) -> Unit,
) {
  val colors = TaskyarColors.current
  var name by remember { mutableStateOf(profile.displayName) }
  var tagline by remember { mutableStateOf(profile.roleTagline) }
  var city by remember { mutableStateOf(profile.cityZone) }
  var email by remember { mutableStateOf(profile.email) }
  var bio by remember { mutableStateOf(profile.bio) }
  var floorK by remember { mutableIntStateOf(profile.hourlyFloorK) }
  var freeHour by remember { mutableIntStateOf(profile.freeUntilHourDefault) }
  var defaultWs by remember { mutableStateOf(profile.defaultWorkspace) }
  var nameError by remember { mutableStateOf(false) }

  TaskyarModalDialog(
    title = "ویرایش پروفایل کاربری",
    onDismiss = onDismiss,
    icon = Icons.Rounded.Edit,
    content = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Group 1: Identity
        Text("هویت و معرفی", style = MaterialTheme.typography.labelMedium, color = colors.tealText, fontWeight = FontWeight.Bold)
        TaskyarTextField(
          value = name,
          onValueChange = {
            name = it
            if (nameError && it.isNotBlank()) nameError = false
          },
          label = "نام نمایشی",
          leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = colors.tealText) },
          modifier = Modifier.testTag("edit_profile_name_input"),
        )
        if (nameError) {
          Text("لطفاً نام نمایشی را خالی نگذارید.", style = MaterialTheme.typography.labelSmall, color = colors.coralAccent)
        }
        TaskyarTextField(
          value = tagline,
          onValueChange = { tagline = it },
          label = "معرفی کوتاه / نقش",
        )

        HorizontalDivider(color = colors.hairline)

        // Group 2: Location & Bio
        Text("محدوده، ارتباط و بیو", style = MaterialTheme.typography.labelMedium, color = colors.tealText, fontWeight = FontWeight.Bold)
        TaskyarTextField(
          value = city,
          onValueChange = { city = it },
          label = "شهر و محدودهٔ فعالیت",
          leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = colors.tealText) },
        )
        TaskyarTextField(
          value = email,
          onValueChange = { email = it },
          label = "ایمیل (نمایشی)",
          leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = colors.tealText) },
        )
        TaskyarTextField(
          value = bio,
          onValueChange = { bio = it },
          label = "درباره من",
          singleLine = false,
          minLines = 2,
          maxLines = 4,
        )

        HorizontalDivider(color = colors.hairline)

        // Group 3: Defaults inside tonal block
        Text("پیش‌فرض‌های کاری", style = MaterialTheme.typography.labelMedium, color = colors.tealText, fontWeight = FontWeight.Bold)
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(TaskyarRadius.md))
              .background(colors.surfaceAlt)
              .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            WorkspaceKind.entries.filter { it != WorkspaceKind.ALL }.forEach { ws ->
              TaskyarChip(label = ws.label, selected = defaultWs == ws, onClick = { defaultWs = ws })
            }
          }
          HorizontalDivider(color = colors.hairline)
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("کف ساعتی خالص", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
              Text("${floorK.toPersianNumber()} هزار تومان", style = MaterialTheme.typography.labelSmall, color = colors.tealText, fontWeight = FontWeight.Bold)
            }
            TaskyarPrecisionSlider(
              value = floorK.toFloat(),
              onValueChange = { floorK = it.toInt() },
              valueRange = 60f..400f,
              steps = 16,
            )
          }
          HorizontalDivider(color = colors.hairline)
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("آزاد تا ساعت پیش‌فرض", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
              Text("تا ${freeHour.toPersianNumber()}:۰۰", style = MaterialTheme.typography.labelSmall, color = colors.tealText, fontWeight = FontWeight.Bold)
            }
            TaskyarPrecisionSlider(
              value = freeHour.toFloat(),
              onValueChange = { freeHour = it.toInt() },
              valueRange = 17f..23f,
              steps = 5,
            )
          }
        }
      }
    },
    actions = {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskyarSecondaryButton(text = "انصراف", onClick = onDismiss, modifier = Modifier.weight(0.75f))
        TaskyarPrimaryButton(
          text = "ذخیره محلی",
          onClick = {
            if (name.isBlank()) {
              nameError = true
            } else {
              onSave(name, tagline, city, email, bio, floorK, freeHour, defaultWs)
            }
          },
          height = 48.dp,
          modifier = Modifier.weight(1.25f).testTag("edit_profile_save_button"),
        )
      }
    },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddSkillDialog(
  onDismiss: () -> Unit,
  onAdd: (String) -> Unit,
) {
  var skillText by remember { mutableStateOf("") }
  val suggestions = remember { listOf("تدوین و زیرنویس", "عکاسی محصول", "گزارش‌دهی میدانی", "پشتیبانی سفارش", "صفحه‌آرایی کاتالوگ") }

  TaskyarModalDialog(
    title = "افزودن مهارت جدید",
    onDismiss = onDismiss,
    content = {
      TaskyarTextField(
        value = skillText,
        onValueChange = { skillText = it },
        label = "عنوان مهارت",
        placeholder = "مثلاً: ویرایش تصویر فروشگاه",
      )
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("پیشنهادهای پرتکرار:", style = MaterialTheme.typography.labelSmall, color = TaskyarColors.current.mutedInk)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          suggestions.forEach { s ->
            TaskyarChip(label = s, selected = skillText == s, onClick = { skillText = s })
          }
        }
      }
    },
    actions = {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskyarSecondaryButton(text = "بستن", onClick = onDismiss, modifier = Modifier.weight(0.75f))
        TaskyarPrimaryButton(
          text = "افزودن",
          enabled = skillText.isNotBlank(),
          onClick = { onAdd(skillText) },
          height = 48.dp,
          modifier = Modifier.weight(1.25f),
        )
      }
    },
  )
}

@Composable
fun SignedOutDemoView(
  profile: UserProfile,
  onSignInDemo: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = TaskyarColors.current
  Box(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(TaskyarSpacing.lg),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      TaskyarLogoMark(size = 64.dp, darkVariant = colors.isDark)
      PillTag("نشست آزمایشی بسته شده", colors.amberContainer, colors.amberInk)
      Text(
        "از حساب آزمایشی خارج شدید",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
      )
      Text(
        "این برنامه به‌صورت کاملاً فرانت‌اند و محلی اجرا می‌شود. همهٔ پرونده‌ها و تنظیمات «${profile.displayName}» در حافظهٔ جلسه محفوظ مانده‌اند.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.mutedInk,
        textAlign = TextAlign.Center,
      )
      Surface(
        shape = RoundedCornerShape(TaskyarRadius.lg),
        color = colors.surfaceAlt,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(colors.tealContainer),
            contentAlignment = Alignment.Center,
          ) {
            Text(profile.avatarInitial, style = MaterialTheme.typography.titleMedium, color = colors.tealText, fontWeight = FontWeight.Bold)
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(profile.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(profile.email, style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
          }
        }
      }
      TaskyarPrimaryButton(
        text = "ورود مجدد به حساب آزمایشی",
        onClick = onSignInDemo,
        icon = Icons.AutoMirrored.Rounded.Login,
        height = 50.dp,
        modifier = Modifier.fillMaxWidth().testTag("demo_sign_in_button"),
      )
    }
  }
}
