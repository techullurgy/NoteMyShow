/*
 * Optional, personal module selection for the Gradle builds that have several modules
 * (notemyshow-frontend and notemyshow-backend). Applied from their settings.gradle.kts:
 *
 *     extra["selectableModules"] = listOf("shared", "androidApp", ...)   // folder name = module name
 *     apply(from = "../gradle/local-modules.settings.gradle.kts")
 *
 * Without a settings.local.properties next to that settings file, every module is included
 * (this is what CI's all-in-one job and a fresh clone get). With one, e.g.
 *
 *     modules=desktopApp
 *
 * only the listed modules are included, plus every module they depend on, found by reading each
 * module's build.gradle.kts for project(":name") references. A build for one target then
 * configures only what it needs, and does not need the SDKs of the others (no Android SDK for a
 * desktop build). Modules whose dependencies are added by the root build script rather than their
 * own can declare them in extra["implicitModuleDependencies"] (module -> list of modules).
 *
 * The file is git-ignored (*.local.properties) and read as a configuration-cache input, so editing
 * it is picked up by the next ./gradlew run or IDE sync. Separate names with commas and/or spaces;
 * `#` comments go on their own line.
 */

@Suppress("UNCHECKED_CAST")
val selectable = settings.extra["selectableModules"] as List<String>

@Suppress("UNCHECKED_CAST")
val implicitDependencies =
    (if (settings.extra.has("implicitModuleDependencies")) settings.extra["implicitModuleDependencies"] else null)
        as Map<String, List<String>>? ?: emptyMap()

fun readRootFile(name: String): String? =
    providers.fileContents(layout.rootDirectory.file(name)).asText.orNull

fun parseModuleList(fileName: String, text: String): List<String> {
    val props = java.util.Properties().apply { load(java.io.StringReader(text)) }
    val unknownKeys = props.stringPropertyNames() - "modules"
    require(unknownKeys.isEmpty()) { "$fileName: unknown keys $unknownKeys (allowed: modules)" }
    return props.getProperty("modules").orEmpty()
        .split(',', ' ', '\t').map { it.trim() }.filter { it.isNotEmpty() }
}

val projectPathRef = Regex("""project\(\s*"\s*:([^"]+?)\s*"\s*\)""")

fun dependenciesOf(module: String): Set<String> {
    val declared = readRootFile("$module/build.gradle.kts")
        ?.let { script -> projectPathRef.findAll(script).map { it.groupValues[1] }.toList() }
        .orEmpty()
    return (declared + implicitDependencies[module].orEmpty()).onEach { dependency ->
        require(dependency in selectable) {
            "$module depends on :$dependency, which is not listed in selectableModules in settings.gradle.kts"
        }
    }.toSet()
}

fun withDependencies(requested: List<String>): Set<String> {
    val result = linkedSetOf<String>()
    val queue = ArrayDeque(requested)
    while (queue.isNotEmpty()) {
        val module = queue.removeFirst()
        if (result.add(module)) queue += dependenciesOf(module)
    }
    return result
}

val localFile = "settings.local.properties"
val requested = readRootFile(localFile)?.let { parseModuleList(localFile, it) }.orEmpty()

val unknown = requested.filter { it !in selectable }
require(unknown.isEmpty()) {
    "$localFile: unknown modules: ${unknown.joinToString()} (available: ${selectable.joinToString()})"
}

val included = if (requested.isEmpty()) selectable else selectable.filter { it in withDependencies(requested) }
if (requested.isNotEmpty()) {
    println("NoteMyShow settings: $localFile -> ${included.size} of ${selectable.size} modules (${included.joinToString()})")
}
included.forEach { settings.include(it) }
