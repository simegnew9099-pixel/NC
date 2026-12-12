package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DocCategory
import com.example.data.model.StudyDocumentEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.CovenantTopBar
import com.example.ui.components.EmptySanctuaryState
import com.example.ui.components.OrthodoxCrossIcon
import com.example.ui.components.StatusPillBadge
import com.example.ui.i18n.AppStrings
import kotlinx.coroutines.launch

@Composable
fun FilesLibraryScreen(
  currentUser: UserEntity,
  documents: List<StudyDocumentEntity>,
  language: AppLanguage,
  strings: AppStrings,
  onToggleLanguage: () -> Unit,
  onBack: () -> Unit,
  onAddDocument: (title: String, category: String, fileType: String, content: String, sizeLabel: String, uri: String) -> Unit,
  onDeleteDocument: (Int) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val isTeacher = currentUser.role == UserRole.TEACHER.name

  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(DocCategory.ALL) }
  var readingDoc by remember { mutableStateOf<StudyDocumentEntity?>(null) }
  var showAddDialog by remember { mutableStateOf(false) }
  var pendingDownloadDoc by remember { mutableStateOf<StudyDocumentEntity?>(null) }

  // Zero-permission SAF Document Picker to import real PDF / DOCX / TXT files
  val importLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
      if (uri != null) {
        var displayName = "Imported Study File"
        var sizeKb = 12L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
          val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
          val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
          if (cursor.moveToFirst()) {
            if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
            if (sizeIdx >= 0) sizeKb = (cursor.getLong(sizeIdx) / 1024L).coerceAtLeast(1L)
          }
        }
        val ext = displayName.substringAfterLast('.', "TXT").uppercase()
        val previewContent =
          if (ext == "TXT") {
            runCatching {
              context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull() ?: "Imported study document ($displayName)."
          } else {
            "Imported study file: $displayName ($ext). Tap Download to export a copy."
          }
        onAddDocument(
          displayName.substringBeforeLast('.'),
          DocCategory.CATECHISM.name,
          ext.take(4),
          previewContent,
          "$sizeKb KB",
          uri.toString(),
        )
      }
    }

  // SAF Document Exporter for real file download
  val downloadLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri: Uri? ->
      val doc = pendingDownloadDoc
      pendingDownloadDoc = null
      if (uri != null && doc != null) {
        runCatching {
          context.contentResolver.openOutputStream(uri)?.use { out ->
            if (doc.localUriString.isNotBlank()) {
              context.contentResolver.openInputStream(Uri.parse(doc.localUriString))?.use { input ->
                input.copyTo(out)
              } ?: out.write("${doc.title}\n\n${doc.fullContent}".toByteArray())
            } else {
              out.write("${doc.title}\nBy: ${doc.authorName}\n\n${doc.fullContent}".toByteArray())
            }
          }
        }
        scope.launch { snackbarHostState.showSnackbar(strings.documentSavedNotice) }
      }
    }

  val filteredDocs =
    remember(documents, selectedCategory, searchQuery, language) {
      documents.filter { doc ->
        val matchesCategory =
          selectedCategory == DocCategory.ALL || doc.category == selectedCategory.name
        val title = if (language == AppLanguage.AM) doc.titleAm else doc.title
        val summary = if (language == AppLanguage.AM) doc.summaryAm else doc.summary
        val matchesSearch =
          searchQuery.isBlank() ||
            title.contains(searchQuery, ignoreCase = true) ||
            summary.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
      }
    }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      CovenantTopBar(
        title = strings.filesLibraryTitle,
        language = language,
        strings = strings,
        onToggleLanguage = onToggleLanguage,
        onBack = onBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).padding(horizontal = 16.dp),
      ) {
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text(strings.searchDocumentsHint) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("files_search_input"),
        )

        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 10.dp),
        ) {
          items(DocCategory.entries) { cat ->
            val label =
              when (cat) {
                DocCategory.ALL -> strings.docAll
                DocCategory.SCRIPTURE -> strings.docScripture
                DocCategory.LITURGY -> strings.docLiturgy
                DocCategory.PATRISTICS -> strings.docPatristics
                DocCategory.CATECHISM -> strings.docCatechism
              }
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(label) },
            )
          }
        }

        // Upload / Author Study File Actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { showAddDialog = true },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.weight(1f).height(44.dp).testTag("add_document_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.addDocument, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          OutlinedButton(
            onClick = {
              importLauncher.launch(
                arrayOf(
                  "application/pdf",
                  "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                  "application/msword",
                  "text/plain",
                )
              )
            },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.weight(1f).height(44.dp).testTag("import_file_button"),
          ) {
            Icon(
              Icons.Rounded.FileUpload,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.importFile, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredDocs.isEmpty()) {
          EmptySanctuaryState(title = strings.filesLibraryTitle)
        } else {
          LazyColumn(
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            items(filteredDocs, key = { it.id }) { doc ->
              val title = if (language == AppLanguage.AM) doc.titleAm else doc.title
              val summary = if (language == AppLanguage.AM) doc.summaryAm else doc.summary
              Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      modifier = Modifier.weight(1f),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                      Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    StatusPillBadge(text = "${doc.fileType} · ${doc.fileSizeLabel}")
                  }

                  Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = doc.authorName,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      OutlinedButton(
                        onClick = { readingDoc = doc },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp),
                      ) {
                        Icon(
                          Icons.Rounded.MenuBook,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.readDocument, style = MaterialTheme.typography.labelMedium)
                      }
                      Button(
                        onClick = {
                          pendingDownloadDoc = doc
                          val ext = doc.fileType.lowercase()
                          downloadLauncher.launch("${doc.title.take(28)}.$ext")
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp),
                      ) {
                        Icon(
                          Icons.Rounded.Download,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.downloadFile, style = MaterialTheme.typography.labelMedium)
                      }
                      if (isTeacher) {
                        IconButton(
                          onClick = { onDeleteDocument(doc.id) },
                          modifier = Modifier.size(36.dp),
                        ) {
                          Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = strings.deleteLabel,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  readingDoc?.let { doc ->
    AlertDialog(
      onDismissRequest = { readingDoc = null },
      title = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OrthodoxCrossIcon(size = 18.dp, contentDescription = null)
          Text(
            text = if (language == AppLanguage.AM) doc.titleAm else doc.title,
            style = MaterialTheme.typography.titleLarge,
          )
        }
      },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text(
            text = "${doc.authorName} · ${doc.fileType}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = doc.fullContent,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { readingDoc = null }) { Text(strings.close) }
      },
    )
  }

  if (showAddDialog) {
    AddDocumentDialog(
      strings = strings,
      onSave = { title, cat, type, content ->
        onAddDocument(title, cat, type, content, "18 KB", "")
        showAddDialog = false
      },
      onDismiss = { showAddDialog = false },
    )
  }
}

@Composable
private fun AddDocumentDialog(
  strings: AppStrings,
  onSave: (String, String, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var content by remember { mutableStateOf("") }
  var fileType by remember { mutableStateOf("PDF") }
  var category by remember { mutableStateOf(DocCategory.SCRIPTURE) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.addDocument) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(strings.documentTitleLabel) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("PDF", "DOCX", "TXT").forEach { fmt ->
            FilterChip(
              selected = fileType == fmt,
              onClick = { fileType = fmt },
              label = { Text(fmt) },
            )
          }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(DocCategory.entries.filter { it != DocCategory.ALL }) { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat.name.lowercase().replaceFirstChar { it.uppercase() }) },
            )
          }
        }
        OutlinedTextField(
          value = content,
          onValueChange = { content = it },
          label = { Text(strings.documentContentLabel) },
          minLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank() && content.isNotBlank()) {
            onSave(title, category.name, fileType, content)
          }
        }
      ) {
        Text(strings.save)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  )
}
