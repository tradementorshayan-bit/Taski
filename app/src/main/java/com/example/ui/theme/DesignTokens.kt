package com.example.ui.theme

import androidx.compose.ui.unit.dp

/** Centralized spacing, architectural radius, sizing, and elevation tokens for Taski. */
object TaskyarSpacing {
  val xxs = 4.dp
  val xs = 8.dp
  val sm = 12.dp
  val md = 16.dp
  val lg = 20.dp
  val xl = 28.dp
  val xxl = 36.dp
}

object TaskyarRadius {
  val xs = 6.dp
  val sm = 8.dp
  val md = 10.dp
  val lg = 12.dp
  val xl = 16.dp
  val pill = 999.dp
}

object TaskyarSize {
  val touchMin = 48.dp
  val buttonHeight = 48.dp
  val buttonCompact = 48.dp
  val maxReadableWidth = 680.dp
  val maxDetailWidth = 760.dp
  val wideBreakpoint = 700.dp
}

object TaskyarElevation {
  val none = 0.dp
  val card = 0.dp
  val raised = 2.dp
  val dock = 0.dp
}
