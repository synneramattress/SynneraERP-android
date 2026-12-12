package com.synnera.core.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Automatic architecture & module boundary checks enforced on every `./gradlew testDebugUnitTest`.
 *
 * Enforced rules (updated in Phase 1, Part 1.3):
 * 1. :core:domain is pure Kotlin/JVM and depends on NO other project module (no Android/Firebase/Compose).
 * 2. :core:common may depend only on :core:domain.
 * 3. :core:data may depend only on :core:domain and :core:common.
 * 4. :core:designsystem may depend only on :core:domain and :core:common.
 * 5. Any :core:* module must never depend on any :apps:* module or :app.
 * 6. Any :apps:* module may depend only on :core:* modules (never on another app or :app).
 * 7. Zero circular dependencies exist in the module graph.
 * 8. No source file imports a package belonging to a module it is not allowed to depend on.
 * 9. No app module (:apps:*) defines its own Material ColorScheme or Typography (brand styling lives in :core:designsystem).
 */
class ArchitectureBoundaryTest {

    private val expectedCoreModules = setOf(
        ":core:common",
        ":core:domain",
        ":core:data",
        ":core:designsystem",
        ":core:auth",
    )

    private val expectedAppModules = setOf(
        ":apps:party",
        ":apps:admin",
        ":apps:sales",
        ":apps:employee",
    )

    private val allowedProjectDependencies: Map<String, Set<String>> = mapOf(
        ":core:domain" to emptySet(),
        ":core:common" to setOf(":core:domain"),
        ":core:data" to setOf(":core:domain", ":core:common"),
        ":core:designsystem" to setOf(":core:domain", ":core:common"),
        ":core:auth" to setOf(":core:domain", ":core:common", ":core:designsystem"),
        ":apps:party" to expectedCoreModules,
        ":apps:admin" to expectedCoreModules,
        ":apps:sales" to expectedCoreModules,
        ":apps:employee" to expectedCoreModules,
        ":app" to expectedCoreModules,
    )

    private val moduleBasePackages: Map<String, String> = mapOf(
        ":core:common" to "com.synnera.core.common",
        ":core:domain" to "com.synnera.core.domain",
        ":core:data" to "com.synnera.core.data",
        ":core:designsystem" to "com.synnera.core.designsystem",
        ":core:auth" to "com.synnera.core.auth",
        ":apps:party" to "com.synnera.party",
        ":apps:admin" to "com.synnera.admin",
        ":apps:sales" to "com.synnera.sales",
        ":apps:employee" to "com.synnera.employee",
        ":app" to "com.example",
    )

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

    private fun moduleDirectory(root: File, modulePath: String): File =
        File(root, modulePath.removePrefix(":").replace(':', File.separatorChar))

    private fun stripComments(content: String): String {
        val withoutBlockComments = content.replace(Regex("/\\*[\\s\\S]*?\\*/"), "")
        return withoutBlockComments.lines().joinToString("\n") { line ->
            val index = line.indexOf("//")
            if (index >= 0) line.substring(0, index) else line
        }
    }

    private fun parseIncludedModules(root: File): Set<String> {
        val settingsContent = stripComments(File(root, "settings.gradle.kts").readText())
        val regex = Regex("""include\(\s*"(:[^"]+)"\s*\)""")
        return regex.findAll(settingsContent).map { it.groupValues[1] }.toSet()
    }

    private fun parseProjectDependencies(root: File, modulePath: String): Set<String> {
        val buildFile = File(moduleDirectory(root, modulePath), "build.gradle.kts")
        assertTrue("Missing build.gradle.kts for $modulePath", buildFile.exists())
        val content = stripComments(buildFile.readText())
        val regex = Regex("""project\(\s*"(:[^"]+)"\s*\)""")
        return regex.findAll(content).map { it.groupValues[1] }.toSet()
    }

    private fun collectMainSourceFiles(moduleDir: File): List<File> {
        val srcDir = File(moduleDir, "src")
        if (!srcDir.exists()) return emptyList()
        return srcDir.listFiles()
            ?.filter { it.isDirectory && (!it.name.contains("test", ignoreCase = true) || it.name == "envTest") }
            ?.flatMap { variantDir ->
                variantDir.walkTopDown()
                    .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
                    .toList()
            }
            ?: emptyList()
    }

    @Test
    fun allExpectedModulesAreRegisteredInSettings() {
        val root = findProjectRoot()
        val included = parseIncludedModules(root)
        val expected = expectedCoreModules + expectedAppModules + ":app"
        for (module in expected) {
            assertTrue("Expected module $module is missing from settings.gradle.kts", module in included)
        }
    }

    @Test
    fun moduleDependenciesFollowStrictOneWayBoundaries() {
        val root = findProjectRoot()
        val modules = parseIncludedModules(root)

        for (module in modules) {
            val declaredDeps = parseProjectDependencies(root, module)
            val allowedDeps = allowedProjectDependencies[module]
                ?: error("Module $module has no boundary rule defined in ArchitectureBoundaryTest")

            for (dep in declaredDeps) {
                if (module.startsWith(":core:")) {
                    assertFalse(
                        "Boundary violation: core module $module must never depend on app module $dep",
                        dep.startsWith(":apps:") || dep == ":app",
                    )
                }
                if (module.startsWith(":apps:")) {
                    assertFalse(
                        "Boundary violation: app module $module must never depend on another app $dep",
                        dep.startsWith(":apps:") || dep == ":app",
                    )
                }
                assertTrue(
                    "Boundary violation: $module is not allowed to depend on $dep (allowed: $allowedDeps)",
                    dep in allowedDeps,
                )
            }
        }
    }

    @Test
    fun moduleDependencyGraphHasNoCircularDependencies() {
        val root = findProjectRoot()
        val modules = parseIncludedModules(root)
        val graph = modules.associateWith { parseProjectDependencies(root, it) }

        val visiting = mutableSetOf<String>()
        val visited = mutableSetOf<String>()
        val path = ArrayDeque<String>()

        fun dfs(node: String) {
            if (node in visited) return
            if (node in visiting) {
                val cycleStart = path.indexOf(node)
                val cycle = (path.drop(cycleStart) + node).joinToString(" -> ")
                error("Circular module dependency detected: $cycle")
            }
            visiting += node
            path.addLast(node)
            for (next in graph[node].orEmpty()) {
                dfs(next)
            }
            path.removeLast()
            visiting -= node
            visited += node
        }

        for (module in modules) {
            dfs(module)
        }
    }

    @Test
    fun coreDomainRemainsPureKotlinWithoutAndroidFirebaseOrCompose() {
        val root = findProjectRoot()
        val domainDir = moduleDirectory(root, ":core:domain")
        val buildFile = File(domainDir, "build.gradle.kts")
        assertTrue("Missing core/domain/build.gradle.kts", buildFile.exists())

        val buildContent = stripComments(buildFile.readText())
        val forbiddenGradleTokens = listOf(
            "android.library",
            "android.application",
            "com.android.",
            "kotlin.compose",
            "google.services",
            "androidx",
            "firebase",
            "compose",
            "android {",
            "project(",
        )
        for (token in forbiddenGradleTokens) {
            assertFalse(
                ":core:domain build.gradle.kts must remain pure Kotlin/JVM with no project/Android deps and must not reference '$token'",
                buildContent.contains(token, ignoreCase = true),
            )
        }

        val forbiddenImportPrefixes = listOf(
            "android.",
            "androidx.",
            "com.google.firebase.",
            "com.google.android.",
        )

        val sourceFiles = collectMainSourceFiles(domainDir)
        for (file in sourceFiles) {
            val imports = extractImports(file)
            for (imp in imports) {
                for (prefix in forbiddenImportPrefixes) {
                    assertFalse(
                        ":core:domain source ${file.relativeTo(root)} must not import '$imp'",
                        imp.startsWith(prefix),
                    )
                }
                assertFalse(
                    ":core:domain source ${file.relativeTo(root)} must not import Compose ('$imp')",
                    imp.contains(".compose."),
                )
            }
        }
    }

    @Test
    fun sourceFilesOnlyImportPackagesFromAllowedModules() {
        val root = findProjectRoot()
        val modules = parseIncludedModules(root)

        for (module in modules) {
            val allowedDeps = allowedProjectDependencies[module]
                ?: error("Module $module has no boundary rule defined in ArchitectureBoundaryTest")
            val declaredDeps = parseProjectDependencies(root, module)
            val sourceFiles = collectMainSourceFiles(moduleDirectory(root, module))

            for (file in sourceFiles) {
                val imports = extractImports(file)
                for (imp in imports) {
                    val targetModule = findOwnerModuleForImport(imp) ?: continue
                    if (targetModule == module) continue

                    assertTrue(
                        "Import boundary violation in ${file.relativeTo(root)}: " +
                            "$module imports '$imp' from $targetModule which is not allowed (allowed: $allowedDeps)",
                        targetModule in allowedDeps,
                    )
                    assertTrue(
                        "Undeclared module import in ${file.relativeTo(root)}: " +
                            "$module imports '$imp' from $targetModule, but build.gradle.kts does not declare project(\"$targetModule\")",
                        targetModule in declaredDeps,
                    )
                }
            }
        }
    }

    @Test
    fun appsDoNotDefineCustomColorSchemesOrTypography() {
        val root = findProjectRoot()
        for (appModule in expectedAppModules) {
            val sourceFiles = collectMainSourceFiles(moduleDirectory(root, appModule))
            for (file in sourceFiles) {
                val content = stripComments(file.readText())
                assertFalse(
                    "Design boundary violation in ${file.relativeTo(root)}: app must use SynneraTheme instead of defining its own ColorScheme",
                    content.contains("lightColorScheme(") || content.contains("darkColorScheme("),
                )
                assertFalse(
                    "Design boundary violation in ${file.relativeTo(root)}: app must use SynneraTheme instead of defining its own Typography",
                    content.contains("Typography("),
                )
            }
        }
    }

    @Test
    fun onlyCoreDataMayImportFirebase() {
        val root = findProjectRoot()
        val modules = parseIncludedModules(root)

        for (module in modules) {
            if (module == ":core:data") continue
            val sourceFiles = collectMainSourceFiles(moduleDirectory(root, module))
            for (file in sourceFiles) {
                val imports = extractImports(file)
                for (imp in imports) {
                    assertFalse(
                        "Firebase boundary violation in ${file.relativeTo(root)}: " +
                            "only :core:data may import com.google.firebase (found '$imp' in $module)",
                        imp == "com.google.firebase" || imp.startsWith("com.google.firebase."),
                    )
                }
            }
        }
    }

    @Test
    fun mainFlavorHasNoSecurityCheckCodeOrStrings() {
        val root = findProjectRoot()
        val mainSourceDirs = listOf(
            File(root, "apps/party/src/main"),
            File(root, "apps/party/src/envMain"),
        )
        val forbiddenTokens = listOf(
            "SecurityCheck",
            "securitycheck",
            "SecurityProbe",
            "security_check",
            "Security check",
        )

        for (dir in mainSourceDirs) {
            if (!dir.exists()) continue
            val files = dir.walkTopDown()
                .filter { it.isFile && (it.extension == "kt" || it.extension == "java" || it.extension == "xml") }
                .toList()
            for (file in files) {
                val content = file.readText()
                for (token in forbiddenTokens) {
                    assertFalse(
                        "Main flavor isolation violation: ${file.relativeTo(root)} must not reference '$token'",
                        content.contains(token),
                    )
                }
            }
        }
    }

    @Test
    fun coreModulesNeverUseNavigationCompose() {
        val root = findProjectRoot()

        for (coreModule in expectedCoreModules) {
            val moduleDir = moduleDirectory(root, coreModule)
            val buildFile = File(moduleDir, "build.gradle.kts")
            val buildContent = stripComments(buildFile.readText())
            assertFalse(
                "Navigation boundary violation: $coreModule must not depend on androidx.navigation",
                buildContent.contains("navigation.compose") || buildContent.contains("androidx.navigation"),
            )

            val sourceFiles = collectMainSourceFiles(moduleDir)
            for (file in sourceFiles) {
                val imports = extractImports(file)
                for (imp in imports) {
                    assertFalse(
                        "Navigation boundary violation in ${file.relativeTo(root)}: " +
                            "$coreModule must never import '$imp' (Navigation belongs in :apps:* only)",
                        imp == "androidx.navigation" || imp.startsWith("androidx.navigation."),
                    )
                }
            }
        }
    }

    private fun extractImports(file: File): List<String> {
        val content = stripComments(file.readText())
        val regex = Regex("""^\s*import\s+([A-Za-z0-9_.*]+)""", RegexOption.MULTILINE)
        return regex.findAll(content).map { it.groupValues[1] }.toList()
    }

    private fun findOwnerModuleForImport(importPath: String): String? {
        return moduleBasePackages.entries
            .sortedByDescending { it.value.length }
            .firstOrNull { (_, pkg) ->
                importPath == pkg || importPath.startsWith("$pkg.")
            }
            ?.key
    }
}
