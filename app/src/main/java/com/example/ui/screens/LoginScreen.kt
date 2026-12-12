package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ApprovalStatus
import com.example.data.model.UserEntity
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.OrthodoxCrossIcon
import com.example.ui.i18n.AppStrings

@Composable
fun LoginScreen(
  language: AppLanguage,
  strings: AppStrings,
  authError: String?,
  onToggleLanguage: () -> Unit,
  onLogin: (String, String) -> Unit,
  onRegisterStudent: (String, String, String) -> Unit,
  onTeacherQuickLogin: () -> Unit,
  onDemoStudentQuickLogin: () -> Unit,
  onClearError: () -> Unit,
) {
  var isRegisterMode by remember { mutableStateOf(false) }
  var fullName by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }
  var localValidationError by remember { mutableStateOf<String?>(null) }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 520.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Top Language Toggle Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OrthodoxCrossIcon(
              size = 20.dp,
              color = MaterialTheme.colorScheme.primary,
              contentDescription = null,
            )
            Text(
              text = strings.appName,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
          LanguageToggleChip(
            language = language,
            onToggleLanguage = onToggleLanguage,
            strings = strings,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Orthodox Welcome Artwork Card
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_orthodox_welcome_banner),
              contentDescription = strings.appName,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      colors = listOf(Color(0x401A1D21), Color(0xCC1E2228))
                    )
                  )
            )
            Column(
              modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OrthodoxCrossIcon(
                  size = 24.dp,
                  color = Color(0xFFF2F4F7),
                  contentDescription = null,
                )
                Text(
                  text = strings.appName,
                  style = MaterialTheme.typography.headlineMedium,
                  color = Color(0xFFF8F9FA),
                )
              }
              Text(
                text = strings.subtitleOrthodox,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD5DAE0),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sign In / Student Register Card
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              SegmentedButton(
                selected = !isRegisterMode,
                onClick = {
                  isRegisterMode = false
                  localValidationError = null
                  onClearError()
                },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("sign_in_mode_tab"),
              ) {
                Text(strings.signInTab)
              }
              SegmentedButton(
                selected = isRegisterMode,
                onClick = {
                  isRegisterMode = true
                  localValidationError = null
                  onClearError()
                },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("register_mode_tab"),
              ) {
                Text(strings.registerTab)
              }
            }

            if (isRegisterMode) {
              OutlinedTextField(
                value = fullName,
                onValueChange = {
                  fullName = it
                  localValidationError = null
                },
                label = { Text(strings.fullName) },
                leadingIcon = { Icon(Icons.Rounded.PersonOutline, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("register_name_input"),
              )
            }

            OutlinedTextField(
              value = email,
              onValueChange = {
                email = it
                localValidationError = null
                onClearError()
              },
              label = { Text(strings.email) },
              leadingIcon = { Icon(Icons.Rounded.MailOutline, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
            )

            OutlinedTextField(
              value = password,
              onValueChange = {
                password = it
                localValidationError = null
                onClearError()
              },
              label = { Text(strings.password) },
              leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
              trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                  Icon(
                    imageVector =
                      if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = "Toggle password",
                  )
                }
              },
              visualTransformation =
                if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
            )

            val displayedError =
              localValidationError
                ?: when (authError) {
                  "INVALID_CREDENTIALS" -> strings.invalidCredentials
                  "EMAIL_EXISTS" -> strings.emailAlreadyExists
                  else -> null
                }

            if (displayedError != null) {
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = displayedError,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }

            Button(
              onClick = {
                if (email.isBlank() || password.isBlank() || (isRegisterMode && fullName.isBlank())) {
                  localValidationError = strings.fillAllFields
                } else if (isRegisterMode) {
                  onRegisterStudent(fullName, email, password)
                } else {
                  onLogin(email, password)
                }
              },
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("login_submit_button"),
              shape = MaterialTheme.shapes.small,
            ) {
              Text(if (isRegisterMode) strings.registerButton else strings.signInButton)
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Direct Teacher Admin & Student Portal Buttons (Smooth Preview Access)
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = strings.quickAccessTitle,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onTeacherQuickLogin,
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                shape = MaterialTheme.shapes.small,
                modifier =
                  Modifier.weight(1f).height(48.dp).testTag("teacher_admin_login_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AdminPanelSettings,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.teacherAdminLoginBtn, maxLines = 1)
              }

              OutlinedButton(
                onClick = onDemoStudentQuickLogin,
                shape = MaterialTheme.shapes.small,
                modifier =
                  Modifier.weight(1f).height(48.dp).testTag("student_demo_login_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.School,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.demoStudentLoginBtn, maxLines = 1)
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = strings.scriptureQuote,
          style = MaterialTheme.typography.bodySmall,
          fontStyle = FontStyle.Italic,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
    }
  }
}

@Composable
fun ApprovalGateScreen(
  user: UserEntity,
  language: AppLanguage,
  strings: AppStrings,
  onToggleLanguage: () -> Unit,
  onSignOut: () -> Unit,
) {
  val isDeclined = user.approvalStatus == ApprovalStatus.DECLINED.name
  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OrthodoxCrossIcon(
              size = 24.dp,
              color = MaterialTheme.colorScheme.primary,
              contentDescription = null,
            )
            LanguageToggleChip(
              language = language,
              onToggleLanguage = onToggleLanguage,
              strings = strings,
            )
          }

          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.size(64.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.HourglassTop,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
              )
            }
          }

          Text(
            text = if (isDeclined) strings.declinedTitle else strings.pendingApprovalTitle,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
          )

          Text(
            text = "${user.fullName} (${user.email})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )

          Text(
            text = if (isDeclined) strings.declinedMessage else strings.pendingApprovalMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )

          Button(
            onClick = onSignOut,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pending_sign_out_button"),
          ) {
            Text(strings.backToLogin)
          }
        }
      }
    }
  }
}
