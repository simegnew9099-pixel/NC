package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.i18n.AppStrings

@Composable
fun OrthodoxCrossIcon(
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  color: Color = MaterialTheme.colorScheme.primary,
  strokeWidthRatio: Float = 0.095f,
  contentDescription: String? = "Orthodox Cross",
) {
  Canvas(
    modifier =
      modifier.size(size).let { base ->
        if (contentDescription != null) {
          base.semantics { this.contentDescription = contentDescription }
        } else {
          base
        }
      }
  ) {
    val w = this.size.width
    val h = this.size.height
    val stroke = w * strokeWidthRatio
    val cx = w * 0.5f

    // Vertical beam
    drawLine(
      color = color,
      start = Offset(cx, h * 0.08f),
      end = Offset(cx, h * 0.92f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    // Upper titulus bar
    drawLine(
      color = color,
      start = Offset(w * 0.34f, h * 0.22f),
      end = Offset(w * 0.66f, h * 0.22f),
      strokeWidth = stroke * 0.9f,
      cap = StrokeCap.Round,
    )
    // Main crossbar
    drawLine(
      color = color,
      start = Offset(w * 0.17f, h * 0.42f),
      end = Offset(w * 0.83f, h * 0.42f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    // Slanted suppedaneum footrest bar
    drawLine(
      color = color,
      start = Offset(w * 0.32f, h * 0.70f),
      end = Offset(w * 0.68f, h * 0.79f),
      strokeWidth = stroke * 0.9f,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun LanguageToggleChip(
  language: AppLanguage,
  onToggleLanguage: () -> Unit,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onToggleLanguage)
        .testTag("language_toggle_button"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
      Text(
        text = "EN",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (language == AppLanguage.EN) FontWeight.Bold else FontWeight.Normal,
        color =
          if (language == AppLanguage.EN) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "|",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.outline,
      )
      Text(
        text = "አማ",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (language == AppLanguage.AM) FontWeight.Bold else FontWeight.Normal,
        color =
          if (language == AppLanguage.AM) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CovenantTopBar(
  title: String,
  language: AppLanguage,
  strings: AppStrings,
  onToggleLanguage: () -> Unit,
  onBack: (() -> Unit)? = null,
  extraActions: @Composable RowScope.() -> Unit = {},
) {
  Column {
    CenterAlignedTopAppBar(
      title = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (onBack == null) {
            OrthodoxCrossIcon(
              size = 20.dp,
              color = MaterialTheme.colorScheme.primary,
              contentDescription = null,
            )
          }
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      },
      navigationIcon = {
        if (onBack != null) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("top_bar_back"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
            )
          }
        }
      },
      actions = {
        extraActions()
        LanguageToggleChip(
          language = language,
          onToggleLanguage = onToggleLanguage,
          strings = strings,
          modifier = Modifier.padding(end = 8.dp),
        )
      },
      colors =
        TopAppBarDefaults.centerAlignedTopAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
  }
}

@Composable
fun StatusPillBadge(
  text: String,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
  contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
  borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun EmptySanctuaryState(
  title: String,
  subtitle: String = "",
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(24.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_sanctuary_study),
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.fillMaxWidth(0.65f)
            .height(120.dp)
            .clip(MaterialTheme.shapes.small),
      )
      Spacer(modifier = Modifier.height(14.dp))
      OrthodoxCrossIcon(size = 18.dp, color = MaterialTheme.colorScheme.secondary, contentDescription = null)
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      if (subtitle.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
fun SectionAccentHeader(
  title: String,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = modifier,
  ) {
    OrthodoxCrossIcon(
      size = 16.dp,
      color = MaterialTheme.colorScheme.tertiary,
      contentDescription = null,
    )
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.width(4.dp))
    HorizontalDivider(
      modifier = Modifier.weight(1f),
      color = MaterialTheme.colorScheme.outlineVariant,
    )
  }
}
