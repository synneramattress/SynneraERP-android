package com.synnera.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class TranslationCheckTest {

    private fun findProjectRoot(): File {
        var dir = File(System.getProperty("user.dir") ?: ".").absoluteFile
        repeat(6) {
            if (File(dir, "settings.gradle.kts").exists()) {
                return dir
            }
            dir = dir.parentFile ?: return@repeat
        }
        error("Could not locate project root containing settings.gradle.kts")
    }

    private fun parseStringsXml(file: File): List<Pair<String, String>> {
        assertTrue("Missing strings file: ${file.path}", file.exists())
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = doc.getElementsByTagName("string")
        val entries = mutableListOf<Pair<String, String>>()
        for (i in 0 until nodes.length) {
            val node = nodes.item(i)
            val nameAttr = node.attributes?.getNamedItem("name")?.nodeValue
                ?: error("Found <string> without name attribute in ${file.path}")
            entries += nameAttr to (node.textContent ?: "")
        }
        return entries
    }

    @Test
    fun allModulesHaveCompleteNonDuplicateEnglishHindiAndGujaratiTranslations() {
        val root = findProjectRoot()
        val requiredResourceSets = listOf(
            "core/designsystem/src/main/res",
            "core/auth/src/main/res",
            "app/src/main/res",
            "apps/party/src/main/res",
            "apps/party/src/envMain/res",
            "apps/party/src/envTest/res",
            "apps/admin/src/main/res",
            "apps/admin/src/envMain/res",
            "apps/admin/src/envTest/res",
            "apps/sales/src/main/res",
            "apps/sales/src/envMain/res",
            "apps/sales/src/envTest/res",
            "apps/employee/src/main/res",
            "apps/employee/src/envMain/res",
            "apps/employee/src/envTest/res",
        )

        val optionalResourceSets = listOf(
            "core/common/src/main/res",
            "core/domain/src/main/res",
            "core/data/src/main/res",
        ).filter { path ->
            val dir = File(root, path)
            File(dir, "values/strings.xml").exists() ||
                File(dir, "values-hi/strings.xml").exists() ||
                File(dir, "values-gu/strings.xml").exists()
        }

        for (resPath in requiredResourceSets + optionalResourceSets) {
            val resDir = File(root, resPath)
            val enEntries = parseStringsXml(File(resDir, "values/strings.xml"))
            val hiEntries = parseStringsXml(File(resDir, "values-hi/strings.xml"))
            val guEntries = parseStringsXml(File(resDir, "values-gu/strings.xml"))

            val enKeys = enEntries.map { it.first }
            val hiKeys = hiEntries.map { it.first }
            val guKeys = guEntries.map { it.first }

            assertEquals("Duplicate keys in $resPath/values/strings.xml", enKeys.size, enKeys.toSet().size)
            assertEquals("Duplicate keys in $resPath/values-hi/strings.xml", hiKeys.size, hiKeys.toSet().size)
            assertEquals("Duplicate keys in $resPath/values-gu/strings.xml", guKeys.size, guKeys.toSet().size)

            assertEquals("Hindi keys mismatch in $resPath", enKeys.toSet(), hiKeys.toSet())
            assertEquals("Gujarati keys mismatch in $resPath", enKeys.toSet(), guKeys.toSet())

            (enEntries + hiEntries + guEntries).forEach { (key, value) ->
                assertTrue("Empty string value for '$key' in $resPath", value.isNotBlank())
            }
        }
    }

    @Test
    fun brandTaglineRemainsOfficialEnglishAcrossAllLocales() {
        val root = findProjectRoot()
        val designSystemRes = File(root, "core/designsystem/src/main/res")
        for (localeFolder in listOf("values", "values-hi", "values-gu")) {
            val entries = parseStringsXml(File(designSystemRes, "$localeFolder/strings.xml")).toMap()
            assertEquals(
                "Official tagline must stay untranslated English in $localeFolder/strings.xml",
                "Let your Life Flow",
                entries["brand_tagline"],
            )
        }
    }

    @Test
    fun appModulesDoNotDependOnEachOther() {
        val root = findProjectRoot()
        val appNames = listOf("party", "admin", "sales", "employee")
        for (app in appNames) {
            val buildFile = File(root, "apps/$app/build.gradle.kts")
            assertTrue("Missing ${buildFile.path}", buildFile.exists())
            val content = buildFile.readText()
            assertTrue("$app must depend on :core:designsystem", content.contains("project(\":core:designsystem\")"))
            for (other in appNames) {
                assertFalse(
                    "$app must not depend on :apps:$other",
                    content.contains(":apps:$other"),
                )
            }
        }
    }

    @Test
    fun composeUiCodeUsesStringResourcesInsteadOfHardcodedLiterals() {
        val root = findProjectRoot()
        val rootsToScan = listOf(File(root, "core"), File(root, "apps"))
        val excludedDirNames = setOf(
            "build",
            ".gradle",
            "test",
            "testEnvTest",
            "testEnvMain",
            "androidTest",
            "gallery",
        )

        val hardcodedPattern = Regex(
            pattern = """(?:\bText\s*\(\s*"[^"\\]+"|\bText\s*\([^)]*?\btext\s*=\s*"[^"\\]+"|\b(?:label|title|subtitle|message|placeholder|hint|supportingText|errorText|confirmText|cancelText|actionLabel|partReference|contentDescription)\s*=\s*"[^"\\]+")""",
            options = setOf(RegexOption.DOT_MATCHES_ALL),
        )

        val violations = mutableListOf<String>()

        for (scanRoot in rootsToScan) {
            if (!scanRoot.exists()) continue
            scanRoot.walkTopDown()
                .onEnter { dir -> dir.name !in excludedDirNames }
                .filter { it.isFile && it.extension == "kt" }
                .forEach { file ->
                    val raw = file.readText()
                    if (!raw.contains("@Composable")) return@forEach

                    val cleaned = stripPreviewFunctions(stripComments(raw))
                    hardcodedPattern.findAll(cleaned).forEach { match ->
                        val lineNo = cleaned.substring(0, match.range.first).count { it == '\n' } + 1
                        val snippet = match.value.replace('\n', ' ').take(90)
                        violations += "${file.relativeTo(root)}:$lineNo -> $snippet"
                    }
                }
        }

        assertTrue(
            "Found hard-coded UI string literal(s) in Compose code. Move them to strings.xml (EN/HI/GU):\n" +
                violations.joinToString("\n"),
            violations.isEmpty(),
        )
    }

    private fun stripComments(content: String): String {
        val withoutBlockComments = content.replace(Regex("/\\*[\\s\\S]*?\\*/")) { match ->
            match.value.replace(Regex("[^\\n]"), " ")
        }
        return withoutBlockComments.lines().joinToString("\n") { line ->
            val idx = line.indexOf("//")
            if (idx >= 0) line.substring(0, idx) else line
        }
    }

    private fun stripPreviewFunctions(content: String): String {
        val previewRegex = Regex("""@Preview(?:\([^)]*\))?[\s\S]*?\bfun\s+[A-Za-z0-9_]+\s*\([^)]*\)\s*\{""")
        val chars = content.toCharArray()
        for (match in previewRegex.findAll(content)) {
            var depth = 1
            var i = match.range.last + 1
            while (i < chars.size && depth > 0) {
                when (chars[i]) {
                    '{' -> depth++
                    '}' -> depth--
                }
                if (chars[i] != '\n') chars[i] = ' '
                i++
            }
            for (j in match.range) {
                if (chars[j] != '\n') chars[j] = ' '
            }
        }
        return String(chars)
    }
}
