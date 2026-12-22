package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codegen.CodeGenerator
import com.example.i18n.LocalAppLang
import com.example.i18n.LocalAppStrings
import com.example.model.AppProject
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeGutter
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SyntaxAnnotation
import com.example.ui.theme.SyntaxComment
import com.example.ui.theme.SyntaxDefault
import com.example.ui.theme.SyntaxKeyword
import com.example.ui.theme.SyntaxNumber
import com.example.ui.theme.SyntaxString
import com.example.ui.theme.SyntaxType

private val KOTLIN_KEYWORDS = setOf(
    "package", "import", "fun", "val", "var", "if", "else", "return", "private", "true", "false",
    "null", "class", "object", "data", "id", "implementation", "platform", "android", "dependencies",
    "defaultConfig", "buildFeatures", "plugins"
)

private val TOKEN_REGEX = Regex(
    "(//.*)|(\"(?:\\\\.|[^\"\\\\])*\")|(@[A-Za-z]+)|(\\b\\d+(?:\\.\\d+)?f?\\b)|(\\b[A-Z][A-Za-z0-9_]*\\b)|(\\b[a-z_][A-Za-z0-9_]*\\b)"
)

private fun highlightCodeLine(line: String, isXml: Boolean): AnnotatedString = buildAnnotatedString {
    if (isXml) {
        append(line)
        val tagRegex = Regex("</?[A-Za-z0-9_:.-]+|/?>")
        val attrRegex = Regex("\"[^\"]*\"")
        tagRegex.findAll(line).forEach { m ->
            addStyle(SpanStyle(color = SyntaxType), m.range.first, m.range.last + 1)
        }
        attrRegex.findAll(line).forEach { m ->
            addStyle(SpanStyle(color = SyntaxString), m.range.first, m.range.last + 1)
        }
        return@buildAnnotatedString
    }

    var cursor = 0
    for (match in TOKEN_REGEX.findAll(line)) {
        if (match.range.first > cursor) {
            pushStyle(SpanStyle(color = SyntaxDefault))
            append(line.substring(cursor, match.range.first))
            pop()
        }
        val token = match.value
        val color = when {
            match.groupValues[1].isNotEmpty() -> SyntaxComment
            match.groupValues[2].isNotEmpty() -> SyntaxString
            match.groupValues[3].isNotEmpty() -> SyntaxAnnotation
            match.groupValues[4].isNotEmpty() -> SyntaxNumber
            match.groupValues[5].isNotEmpty() -> SyntaxType
            token in KOTLIN_KEYWORDS -> SyntaxKeyword
            else -> SyntaxDefault
        }
        pushStyle(SpanStyle(color = color))
        append(token)
        pop()
        cursor = match.range.last + 1
    }
    if (cursor < line.length) {
        pushStyle(SpanStyle(color = SyntaxDefault))
        append(line.substring(cursor))
        pop()
    }
}

@Composable
fun CodeExportScreen(
    project: AppProject?,
    onCopiedToast: (String) -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLang.current
    val context = LocalContext.current

    if (project == null) {
        Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Rounded.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
                Text(strings.noActiveProject, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(strings.createOrSelectProject, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onGoHome, shape = RoundedCornerShape(14.dp)) { Text(strings.navHome) }
            }
        }
        return
    }

    val files = remember(project) { CodeGenerator.generateAllFiles(project) }
    var selectedFileIndex by remember { mutableIntStateOf(0) }
    val activeFile = files[selectedFileIndex.coerceIn(0, files.lastIndex)]
    val lines = remember(activeFile) { activeFile.content.lines() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(strings.codeTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("${project.displayName(lang)} • ${strings.codeSubtitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // File selector chips (LTR names)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(files) { idx, file ->
                val selected = idx == selectedFileIndex
                Surface(
                    onClick = { selectedFileIndex = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.testTag("code_tab_${file.fileName}")
                ) {
                    Text(
                        text = file.fileName,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Action Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${lines.size} ${strings.linesLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            FilledTonalButton(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText(activeFile.fileName, activeFile.content))
                    onCopiedToast(strings.copiedToast)
                },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("copy_code_button")
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.copyCode, style = MaterialTheme.typography.labelMedium)
            }
            Button(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "${project.nameEn} - ${activeFile.fileName}")
                        putExtra(Intent.EXTRA_TEXT, activeFile.content)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, activeFile.fileName))
                },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("share_code_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.shareCode, style = MaterialTheme.typography.labelMedium)
            }
        }

        // Syntax Highlighted Code Pane (ALWAYS LTR)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CodeBg,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Gutter line numbers
                    Column(
                        modifier = Modifier
                            .background(CodeGutter)
                            .padding(horizontal = 10.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        lines.forEachIndexed { idx, _ ->
                            Text(
                                text = "${idx + 1}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.5.sp,
                                lineHeight = 19.sp,
                                color = SyntaxComment
                            )
                        }
                    }

                    // Code content
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        val isXml = activeFile.language == "xml"
                        lines.forEach { line ->
                            Text(
                                text = highlightCodeLine(line, isXml),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                lineHeight = 19.sp,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}
