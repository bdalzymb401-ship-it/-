package com.example.codegen

import com.example.model.AppProject
import com.example.model.ComponentType
import com.example.model.UiComponent
import com.example.model.UiScreen

data class GeneratedFile(
    val fileName: String,
    val language: String,
    val content: String
)

object CodeGenerator {

    fun generateAllFiles(project: AppProject): List<GeneratedFile> = listOf(
        GeneratedFile("MainScreen.kt", "kotlin", generateMainScreen(project)),
        GeneratedFile("Theme.kt", "kotlin", generateTheme(project)),
        GeneratedFile("build.gradle.kts", "kotlin", generateGradle(project)),
        GeneratedFile("strings.xml", "xml", generateStringsXml(project, isArabic = false)),
        GeneratedFile("strings-ar.xml", "xml", generateStringsXml(project, isArabic = true)),
        GeneratedFile("AndroidManifest.xml", "xml", generateManifest(project))
    )

    private fun escapeKt(raw: String): String =
        raw.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

    private fun escapeXml(raw: String): String =
        raw.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "\\'")

    private fun safeComposableName(route: String, index: Int): String {
        val cleaned = route.replace(Regex("[^a-zA-Z0-9]"), " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString("") { part -> part.replaceFirstChar { it.uppercaseChar() } }
        return if (cleaned.isNotBlank()) "${cleaned}Screen" else "Screen${index + 1}"
    }

    fun generateMainScreen(project: AppProject): String {
        val sb = StringBuilder()
        val screens = project.screens.ifEmpty {
            listOf(UiScreen(titleEn = "Home", titleAr = "الرئيسية", route = "home"))
        }

        sb.appendLine("package ${project.packageName}.ui")
        sb.appendLine()
        sb.appendLine("import androidx.compose.foundation.layout.*")
        sb.appendLine("import androidx.compose.foundation.lazy.LazyColumn")
        sb.appendLine("import androidx.compose.foundation.lazy.LazyRow")
        sb.appendLine("import androidx.compose.foundation.lazy.items")
        sb.appendLine("import androidx.compose.foundation.shape.RoundedCornerShape")
        sb.appendLine("import androidx.compose.material.icons.Icons")
        sb.appendLine("import androidx.compose.material.icons.rounded.*")
        sb.appendLine("import androidx.compose.material3.*")
        sb.appendLine("import androidx.compose.runtime.*")
        sb.appendLine("import androidx.compose.ui.Alignment")
        sb.appendLine("import androidx.compose.ui.Modifier")
        sb.appendLine("import androidx.compose.ui.draw.clip")
        sb.appendLine("import androidx.compose.ui.text.font.FontWeight")
        sb.appendLine("import androidx.compose.ui.unit.dp")
        sb.appendLine()

        screens.forEachIndexed { idx, screen ->
            val fnName = safeComposableName(screen.route, idx)
            sb.appendLine("@OptIn(ExperimentalMaterial3Api::class)")
            sb.appendLine("@Composable")
            sb.appendLine("fun $fnName(")
            sb.appendLine("    isArabic: Boolean = ${project.rtlPreview}")
            sb.appendLine(") {")
            val topBar = screen.components.firstOrNull { it.type == ComponentType.TOP_BAR }
            val bottomNav = screen.components.firstOrNull { it.type == ComponentType.BOTTOM_NAV }
            val bodyItems = screen.components.filter {
                it.type != ComponentType.TOP_BAR && it.type != ComponentType.BOTTOM_NAV
            }

            sb.appendLine("    Scaffold(")
            if (topBar != null) {
                sb.appendLine("        topBar = {")
                sb.appendLine("            TopAppBar(")
                sb.appendLine("                title = {")
                sb.appendLine("                    Text(")
                sb.appendLine("                        text = if (isArabic) \"${escapeKt(topBar.labelAr.ifBlank { screen.titleAr })}\" else \"${escapeKt(topBar.labelEn.ifBlank { screen.titleEn })}\",")
                sb.appendLine("                        fontWeight = FontWeight.SemiBold")
                sb.appendLine("                    )")
                sb.appendLine("                }")
                sb.appendLine("            )")
                sb.appendLine("        },")
            }
            if (bottomNav != null) {
                val enTabs = bottomNav.labelEn.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("Home", "Explore", "Profile") }
                val arTabs = bottomNav.labelAr.split("،", ",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { enTabs }
                sb.appendLine("        bottomBar = {")
                sb.appendLine("            var selectedTab by remember { mutableIntStateOf(0) }")
                sb.appendLine("            NavigationBar {")
                enTabs.take(4).forEachIndexed { tIdx, enLabel ->
                    val arLabel = arTabs.getOrElse(tIdx) { enLabel }
                    sb.appendLine("                NavigationBarItem(")
                    sb.appendLine("                    selected = selectedTab == $tIdx,")
                    sb.appendLine("                    onClick = { selectedTab = $tIdx },")
                    sb.appendLine("                    icon = { Icon(Icons.Rounded.Circle, contentDescription = null) },")
                    sb.appendLine("                    label = { Text(if (isArabic) \"${escapeKt(arLabel)}\" else \"${escapeKt(enLabel)}\") }")
                    sb.appendLine("                )")
                }
                sb.appendLine("            }")
                sb.appendLine("        },")
            }
            sb.appendLine("    ) { innerPadding ->")
            sb.appendLine("        LazyColumn(")
            sb.appendLine("            modifier = Modifier")
            sb.appendLine("                .fillMaxSize()")
            sb.appendLine("                .padding(innerPadding),")
            sb.appendLine("            contentPadding = PaddingValues(16.dp),")
            sb.appendLine("            verticalArrangement = Arrangement.spacedBy(12.dp)")
            sb.appendLine("        ) {")

            bodyItems.forEachIndexed { cIdx, cmp ->
                appendComponentCode(sb, cmp, cIdx)
            }

            sb.appendLine("        }")
            sb.appendLine("    }")
            sb.appendLine("}")
            if (idx < screens.lastIndex) sb.appendLine()
        }

        return sb.toString()
    }

    private fun appendComponentCode(sb: StringBuilder, cmp: UiComponent, index: Int) {
        val en = escapeKt(cmp.labelEn)
        val ar = escapeKt(cmp.labelAr.ifBlank { cmp.labelEn })
        val subEn = escapeKt(cmp.subTextEn)
        val subAr = escapeKt(cmp.subTextAr.ifBlank { cmp.subTextEn })
        sb.appendLine("            item(key = \"${escapeKt(cmp.id)}_$index\") {")
        when (cmp.type) {
            ComponentType.HERO_BANNER -> {
                sb.appendLine("                Card(")
                sb.appendLine("                    shape = RoundedCornerShape(22.dp),")
                sb.appendLine("                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),")
                sb.appendLine("                    modifier = Modifier.fillMaxWidth()")
                sb.appendLine("                ) {")
                sb.appendLine("                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {")
                sb.appendLine("                        Text(if (isArabic) \"$ar\" else \"$en\", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)")
                if (subEn.isNotBlank() || subAr.isNotBlank()) {
                    sb.appendLine("                        Text(if (isArabic) \"$subAr\" else \"$subEn\", style = MaterialTheme.typography.bodyMedium)")
                }
                sb.appendLine("                    }")
                sb.appendLine("                }")
            }
            ComponentType.HEADLINE -> {
                sb.appendLine("                Text(if (isArabic) \"$ar\" else \"$en\", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)")
            }
            ComponentType.BODY_TEXT -> {
                sb.appendLine("                Text(if (isArabic) \"$ar\" else \"$en\", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)")
            }
            ComponentType.PRIMARY_BUTTON -> {
                sb.appendLine("                Button(")
                sb.appendLine("                    onClick = { /* TODO */ },")
                sb.appendLine("                    shape = RoundedCornerShape(14.dp),")
                sb.appendLine("                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)")
                sb.appendLine("                ) {")
                sb.appendLine("                    Text(if (isArabic) \"$ar\" else \"$en\")")
                sb.appendLine("                }")
            }
            ComponentType.OUTLINED_BUTTON -> {
                sb.appendLine("                OutlinedButton(")
                sb.appendLine("                    onClick = { /* TODO */ },")
                sb.appendLine("                    shape = RoundedCornerShape(14.dp),")
                sb.appendLine("                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)")
                sb.appendLine("                ) {")
                sb.appendLine("                    Text(if (isArabic) \"$ar\" else \"$en\")")
                sb.appendLine("                }")
            }
            ComponentType.FEATURE_CARD -> {
                sb.appendLine("                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {")
                sb.appendLine("                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {")
                sb.appendLine("                        Text(if (isArabic) \"$ar\" else \"$en\", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)")
                if (subEn.isNotBlank() || subAr.isNotBlank()) {
                    sb.appendLine("                        Text(if (isArabic) \"$subAr\" else \"$subEn\", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)")
                }
                sb.appendLine("                    }")
                sb.appendLine("                }")
            }
            ComponentType.STAT_ROW -> {
                sb.appendLine("                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {")
                sb.appendLine("                    Card(Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {")
                sb.appendLine("                        Text(if (isArabic) \"$ar\" else \"$en\", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)")
                sb.appendLine("                    }")
                sb.appendLine("                    Card(Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {")
                sb.appendLine("                        Text(if (isArabic) \"$subAr\" else \"$subEn\", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)")
                sb.appendLine("                    }")
                sb.appendLine("                }")
            }
            ComponentType.LIST_ITEM -> {
                sb.appendLine("                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {")
                sb.appendLine("                    ListItem(")
                sb.appendLine("                        headlineContent = { Text(if (isArabic) \"$ar\" else \"$en\", fontWeight = FontWeight.Medium) },")
                if (subEn.isNotBlank() || subAr.isNotBlank()) {
                    sb.appendLine("                        supportingContent = { Text(if (isArabic) \"$subAr\" else \"$subEn\") },")
                }
                sb.appendLine("                        leadingContent = { Icon(Icons.Rounded.Star, contentDescription = null) }")
                sb.appendLine("                    )")
                sb.appendLine("                }")
            }
            ComponentType.TEXT_FIELD -> {
                sb.appendLine("                var value by remember { mutableStateOf(\"\") }")
                sb.appendLine("                OutlinedTextField(")
                sb.appendLine("                    value = value,")
                sb.appendLine("                    onValueChange = { value = it },")
                sb.appendLine("                    label = { Text(if (isArabic) \"$ar\" else \"$en\") },")
                sb.appendLine("                    shape = RoundedCornerShape(14.dp),")
                sb.appendLine("                    modifier = Modifier.fillMaxWidth()")
                sb.appendLine("                )")
            }
            ComponentType.TOGGLE_SWITCH -> {
                sb.appendLine("                var enabled by remember { mutableStateOf(${cmp.checked}) }")
                sb.appendLine("                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {")
                sb.appendLine("                    Column(Modifier.weight(1f)) {")
                sb.appendLine("                        Text(if (isArabic) \"$ar\" else \"$en\", style = MaterialTheme.typography.titleSmall)")
                if (subEn.isNotBlank() || subAr.isNotBlank()) {
                    sb.appendLine("                        Text(if (isArabic) \"$subAr\" else \"$subEn\", style = MaterialTheme.typography.bodySmall)")
                }
                sb.appendLine("                    }")
                sb.appendLine("                    Switch(checked = enabled, onCheckedChange = { enabled = it })")
                sb.appendLine("                }")
            }
            ComponentType.CHIP_ROW -> {
                val enChips = cmp.labelEn.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("All", "Featured") }
                val arChips = cmp.labelAr.split("،", ",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { enChips }
                sb.appendLine("                var selected by remember { mutableIntStateOf(0) }")
                sb.appendLine("                val labels = if (isArabic) listOf(${arChips.joinToString { "\"${escapeKt(it)}\"" }}) else listOf(${enChips.joinToString { "\"${escapeKt(it)}\"" }})")
                sb.appendLine("                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {")
                sb.appendLine("                    items(labels.size) { i ->")
                sb.appendLine("                        FilterChip(selected = selected == i, onClick = { selected = i }, label = { Text(labels[i]) })")
                sb.appendLine("                    }")
                sb.appendLine("                }")
            }
            ComponentType.PROGRESS_BAR -> {
                sb.appendLine("                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {")
                sb.appendLine("                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {")
                sb.appendLine("                        Text(if (isArabic) \"$ar\" else \"$en\", style = MaterialTheme.typography.labelLarge)")
                sb.appendLine("                        Text(if (isArabic) \"$subAr\" else \"$subEn\", style = MaterialTheme.typography.labelMedium)")
                sb.appendLine("                    }")
                sb.appendLine("                    LinearProgressIndicator(progress = { ${String.format(java.util.Locale.US, "%.2f", cmp.progress)}f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)))")
                sb.appendLine("                }")
            }
            ComponentType.DIVIDER -> {
                sb.appendLine("                HorizontalDivider()")
            }
            ComponentType.SPACER -> {
                sb.appendLine("                Spacer(modifier = Modifier.height(16.dp))")
            }
            else -> Unit
        }
        sb.appendLine("            }")
    }

    fun generateTheme(project: AppProject): String {
        val p = project.palette
        return """
            package ${project.packageName}.ui.theme

            import androidx.compose.material3.MaterialTheme
            import androidx.compose.material3.darkColorScheme
            import androidx.compose.material3.lightColorScheme
            import androidx.compose.runtime.Composable
            import androidx.compose.runtime.CompositionLocalProvider
            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.platform.LocalLayoutDirection
            import androidx.compose.ui.unit.LayoutDirection

            private val AppPrimary = Color(${p.primaryHex})
            private val AppSecondary = Color(${p.secondaryHex})

            private val DarkColors = darkColorScheme(
                primary = AppPrimary,
                secondary = AppSecondary,
                background = Color(0xFF0A0F1C),
                surface = Color(0xFF121A2D)
            )

            private val LightColors = lightColorScheme(
                primary = AppPrimary,
                secondary = AppSecondary,
                background = Color(0xFFF7F9FC),
                surface = Color(0xFFFFFFFF)
            )

            @Composable
            fun AppTheme(
                darkTheme: Boolean = ${project.darkPreview},
                isRtl: Boolean = ${project.rtlPreview},
                content: @Composable () -> Unit
            ) {
                val direction = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    MaterialTheme(
                        colorScheme = if (darkTheme) DarkColors else LightColors,
                        content = content
                    )
                }
            }
        """.trimIndent()
    }

    fun generateGradle(project: AppProject): String = """
        plugins {
            id("com.android.application")
            id("org.jetbrains.kotlin.plugin.compose")
        }

        android {
            namespace = "${project.packageName}"
            compileSdk = ${project.targetSdk}

            defaultConfig {
                applicationId = "${project.packageName}"
                minSdk = ${project.minSdk}
                targetSdk = ${project.targetSdk}
                versionCode = ${project.versionCode}
                versionName = "${project.versionName}"
            }

            buildFeatures {
                compose = true
            }
        }

        dependencies {
            implementation(platform("androidx.compose:compose-bom:2026.06.01"))
            implementation("androidx.activity:activity-compose:1.10.1")
            implementation("androidx.compose.material3:material3")
            implementation("androidx.compose.material:material-icons-extended")
            implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
        }
    """.trimIndent()

    fun generateStringsXml(project: AppProject, isArabic: Boolean): String {
        val sb = StringBuilder()
        sb.appendLine("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
        sb.appendLine("<resources>")
        val appTitle = if (isArabic) project.nameAr else project.nameEn
        sb.appendLine("    <string name=\"app_name\">${escapeXml(appTitle)}</string>")
        project.screens.forEachIndexed { sIdx, screen ->
            val sTitle = if (isArabic) screen.titleAr else screen.titleEn
            sb.appendLine("    <string name=\"screen_${sIdx}_title\">${escapeXml(sTitle)}</string>")
            screen.components.forEachIndexed { cIdx, cmp ->
                val lbl = if (isArabic) cmp.labelAr.ifBlank { cmp.labelEn } else cmp.labelEn.ifBlank { cmp.labelAr }
                if (lbl.isNotBlank()) {
                    sb.appendLine("    <string name=\"s${sIdx}_c${cIdx}_label\">${escapeXml(lbl)}</string>")
                }
            }
        }
        sb.appendLine("</resources>")
        return sb.toString()
    }

    fun generateManifest(project: AppProject): String = """
        <?xml version="1.0" encoding="utf-8"?>
        <manifest xmlns:android="http://schemas.android.com/apk/res/android">

            <uses-permission android:name="android.permission.INTERNET" />

            <application
                android:allowBackup="true"
                android:label="@string/app_name"
                android:supportsRtl="true"
                android:theme="@android:style/Theme.Material.NoActionBar">
                <activity
                    android:name=".MainActivity"
                    android:exported="true">
                    <intent-filter>
                        <action android:name="android.intent.action.MAIN" />
                        <category android:name="android.intent.category.LAUNCHER" />
                    </intent-filter>
                </activity>
            </application>
        </manifest>
    """.trimIndent()
}
