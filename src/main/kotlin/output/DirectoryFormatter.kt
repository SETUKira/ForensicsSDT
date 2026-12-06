package output

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class DirectoryFormatter {
    private val projectRoot: Path = Path.of("").toAbsolutePath()
    private val scansDir: Path = projectRoot.resolve("scans")

    private val dateYear: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val dateTime: DateTimeFormatter = DateTimeFormatter.ofPattern("HH-mm-ss")

    @Throws(IOException::class)
    fun createScansDir() {
        Files.createDirectories(scansDir)
    }

    @Throws(IOException::class)
    fun createResultsDir(): Path {
        val now = LocalDateTime.now()
        val timestamp = now.format(dateYear) + "T" + now.format(dateTime)
        val resultsDir = scansDir.resolve("${timestamp}V0.01alpha")
        return Files.createDirectory(resultsDir)
    }

    fun getScansDir(): Path = scansDir
}
