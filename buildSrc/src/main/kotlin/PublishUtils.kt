import groovy.json.JsonSlurper
import java.net.URI

data class ReleaseData(val name: String, val body: String, val versions: List<String>, val versions26: List<String>, val versions264: List<String>, val modrinthId: String = "gtWDB9au", val curseId: String = "1460993")

fun getReleaseData(version: Any): ReleaseData {
    val supportedVersions = listOf(
        "1.21", "1.21.1", "1.21.2", "1.21.3", "1.21.4",
        "1.21.5", "1.21.6", "1.21.7", "1.21.8", "1.21.9",
        "1.21.10", "1.21.11"
    )

    val supportedVersions26 = listOf(
        "26.1", "26.1.1", "26.1.2", "26.2", "26.3"
    )

    val supportedversions264 = listOf(
        "26.4", "26.4.1"
    )

    try {
        val url = "https://api.github.com/repos/Luncaaa/AdvancedLinks/releases/tags/$version"
        val api = URI(url).toURL().readText()
        val json = JsonSlurper().parseText(api) as Map<*, *>

        val name = json["name"] as String
        val rawBody = json["body"] as String

        val formattedBody = rawBody.replace("\r\n", "\n")
            .replace("\r", "\n")
            .replace("\n", "  \n")

        return ReleaseData(name, "# $name\n$formattedBody", supportedVersions, supportedVersions26, supportedversions264)
    } catch (_: Exception) {
        return ReleaseData("Release $version", "Changelog not found for tag: $version", supportedVersions, supportedVersions26, supportedversions264)
    }
}