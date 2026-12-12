package com.synnera.core.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guard checks ensuring Test builds never use Main Firebase settings and every app's
 * google-services.json matches its exact flavor application ID.
 *
 * Apps that do not have google-services.json files yet are skipped cleanly with a log message.
 */
class FirebaseConfigGuardTest {

    private data class AppSpec(
        val folderName: String,
        val mainApplicationId: String,
        val testApplicationId: String,
    )

    private val apps = listOf(
        AppSpec("party", "com.synnera.party", "com.synnera.party.test"),
        AppSpec("admin", "com.synnera.admin", "com.synnera.admin.test"),
        AppSpec("sales", "com.synnera.sales", "com.synnera.sales.test"),
        AppSpec("employee", "com.synnera.employee", "com.synnera.employee.test"),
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

    private fun extractProjectId(jsonFile: File): String {
        val text = jsonFile.readText()
        val match = Regex(""""project_id"\s*:\s*"([^"]+)"""").find(text)
            ?: error("Missing project_id in ${jsonFile.path}")
        return match.groupValues[1]
    }

    private fun extractPackageNames(jsonFile: File): Set<String> {
        val text = jsonFile.readText()
        val regex = Regex(""""package_name"\s*:\s*"([^"]+)"""")
        return regex.findAll(text).map { it.groupValues[1] }.toSet()
    }

    @Test
    fun configuredAppsHaveValidAndSeparateTestAndMainFirebaseConfigs() {
        val root = findProjectRoot()
        var checkedCount = 0

        for (app in apps) {
            val testFile = File(root, "apps/${app.folderName}/src/envTest/google-services.json")
            val mainFile = File(root, "apps/${app.folderName}/src/envMain/google-services.json")

            if (!testFile.exists() && !mainFile.exists()) {
                println("FirebaseConfigGuardTest: skipping :apps:${app.folderName} (no google-services.json files yet)")
                continue
            }

            assertTrue(
                "Missing envTest google-services.json for :apps:${app.folderName} while envMain exists",
                testFile.exists(),
            )
            assertTrue(
                "Missing envMain google-services.json for :apps:${app.folderName} while envTest exists",
                mainFile.exists(),
            )

            val testProjectId = extractProjectId(testFile)
            val mainProjectId = extractProjectId(mainFile)
            val testPackages = extractPackageNames(testFile)
            val mainPackages = extractPackageNames(mainFile)

            assertTrue(
                "envTest project_id must not be blank for :apps:${app.folderName}",
                testProjectId.isNotBlank(),
            )
            assertTrue(
                "envMain project_id must not be blank for :apps:${app.folderName}",
                mainProjectId.isNotBlank(),
            )
            assertNotEquals(
                "Safety violation for :apps:${app.folderName}: envTest and envMain must NOT share the same Firebase project_id ($testProjectId)",
                testProjectId,
                mainProjectId,
            )

            assertTrue(
                "envTest google-services.json for :apps:${app.folderName} must contain package_name '${app.testApplicationId}', found $testPackages",
                app.testApplicationId in testPackages,
            )
            assertFalse(
                "envTest google-services.json for :apps:${app.folderName} must NOT contain Main package_name '${app.mainApplicationId}'",
                app.mainApplicationId in testPackages,
            )

            assertTrue(
                "envMain google-services.json for :apps:${app.folderName} must contain package_name '${app.mainApplicationId}', found $mainPackages",
                app.mainApplicationId in mainPackages,
            )
            assertFalse(
                "envMain google-services.json for :apps:${app.folderName} must NOT contain Test package_name '${app.testApplicationId}'",
                app.testApplicationId in mainPackages,
            )

            checkedCount++
        }

        assertTrue(
            "Expected at least :apps:party to have validated envTest and envMain google-services.json files",
            checkedCount >= 1,
        )
    }
}
