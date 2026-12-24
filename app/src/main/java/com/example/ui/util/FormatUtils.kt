package com.example.ui.util

private val PersianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun String.toPersianDigits(): String {
  val sb = StringBuilder(length)
  for (ch in this) {
    if (ch in '0'..'9') {
      sb.append(PersianDigits[ch - '0'])
    } else {
      sb.append(ch)
    }
  }
  return sb.toString()
}

fun Int.toPersianNumber(): String = this.toString().toPersianDigits()

fun Long.formatToman(showUnit: Boolean = true): String {
  val negative = this < 0
  val absStr = kotlin.math.abs(this).toString()
  val sb = StringBuilder()
  for (i in absStr.indices) {
    sb.append(absStr[i])
    val remaining = absStr.length - 1 - i
    if (remaining > 0 && remaining % 3 == 0) {
      sb.append('٬')
    }
  }
  val digits = sb.toString().toPersianDigits()
  val signed = if (negative) "منفی $digits" else digits
  return if (showUnit) "$signed تومان" else signed
}

fun Long.formatShortToman(showUnit: Boolean = true): String {
  val negative = this < 0
  val absVal = kotlin.math.abs(this)
  val formatted =
    if (absVal >= 1_000_000L) {
      val millions = absVal / 1_000_000.0
      val str =
        if (millions % 1.0 == 0.0) millions.toInt().toString()
        else String.format(java.util.Locale.US, "%.2f", millions).trimEnd('0').trimEnd('.')
      "${str.replace('.', '٫').toPersianDigits()} میلیون"
    } else if (absVal >= 1_000L) {
      val k = absVal / 1_000.0
      val str =
        if (k % 1.0 == 0.0) k.toInt().toString()
        else String.format(java.util.Locale.US, "%.1f", k).trimEnd('0').trimEnd('.')
      "${str.replace('.', '٫').toPersianDigits()} هزار"
    } else {
      absVal.toString().toPersianDigits()
    }
  val signed = if (negative) "منفی $formatted" else formatted
  return if (showUnit) "$signed تومان" else signed
}

fun calculateCommission(grossToman: Long, ratePercent: Int = 12): Long =
  (grossToman * ratePercent) / 100L

fun calculateNetTakeHome(grossToman: Long, ratePercent: Int = 12): Long =
  grossToman - calculateCommission(grossToman, ratePercent)

fun Double.formatDecimalPersian(decimals: Int = 1): String {
  val negative = this < 0
  val raw = String.format(java.util.Locale.US, "%.${decimals}f", kotlin.math.abs(this))
  val cleaned = raw.replace('.', '٫').toPersianDigits()
  return if (negative) "منفی $cleaned" else cleaned
}
