import output.DirectoryFormatter
import serializer.JsonSerializer
import model.Bodies
import model.Content
import org.apache.pdfbox.Loader
import org.apache.pdfbox.text.PDFTextStripper
import org.apache.poi.xwpf.extractor.XWPFWordExtractor
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.HexFormat
import java.util.concurrent.atomic.AtomicInteger

object FileReader {
    @Throws(IOException::class)
    fun readTextFiles(directory: String) {
        val serializer = JsonSerializer()
        val index = AtomicInteger() // id
        val index2 = AtomicInteger(1) // scanId
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd, HH-mm-ss")
        val dirForm = DirectoryFormatter()

        Files.list(Path.of(directory)).use { files ->
            val resultsDir = dirForm.createResultsDir()

            files
                .filter { Files.isRegularFile(it) }
                .filter {
                    it.toString().endsWith(".txt") ||
                            it.toString().endsWith(".docx") ||
                            it.toString().endsWith(".pdf") ||
                            it.toString().endsWith(".md")
                }
                .forEach { path ->
                    try {
                        val date = LocalDateTime.now().format(formatter)

                        when (getFileExtension(path)) {
                            "docx" -> {
                                val contentsDocX = Files.newInputStream(path).use { input ->
                                    XWPFDocument(input).use { document ->
                                        XWPFWordExtractor(document).use { extractor ->
                                            extractor.text
                                        }
                                    }
                                }
                                println(
                                    serializer.saveArrays(
                                        resultsDir,
                                        createBody(index, index2, path),
                                        createContent(index, contentsDocX, "parsing", date)
                                    )
                                )
                            }

                            "txt", "md" -> {
                                val contentsTxt = Files.readString(path).trim()
                                println(
                                    serializer.saveArrays(
                                        resultsDir,
                                        createBody(index, index2, path),
                                        createContent(index, contentsTxt, "parsing", date)
                                    )
                                )
                            }

                            "pdf" -> {
                                val contentsPdf = Loader.loadPDF(File(path.toString())).use { document ->
                                    PDFTextStripper().getText(document)
                                }
                                println(
                                    serializer.saveArrays(
                                        resultsDir,
                                        createBody(index, index2, path),
                                        createContent(index, contentsPdf, "parsing", date)
                                    )
                                )
                            }
                        }

                        index.incrementAndGet()
                        index2.incrementAndGet()
                    } catch (e: IOException) {
                        throw RuntimeException("Can't read $path", e)
                    } catch (e: Exception) {
                        throw RuntimeException(e)
                    }
                }
        }
    }

    @Throws(IOException::class, java.security.NoSuchAlgorithmException::class)
    fun createBody(index: AtomicInteger, index2: AtomicInteger, path: Path): Bodies {
        return Bodies(
            index.get(),
            index2.get(),
            path.fileName.toString(),
            getFileExtension(path),
            path.toString(),
            Files.size(path),
            sha256(path)
        )
    }

    fun createContent(index: AtomicInteger, contents: String, method: String, date: String): Content {
        return Content(
            index.get(),
            contents,
            method,
            date
        )
    }

    fun getFileExtension(path: Path): String {
        val filename = path.fileName.toString()
        val dot = filename.lastIndexOf('.')
        return if (dot > 0) filename.substring(dot + 1) else ""
    }

    @Throws(IOException::class, java.security.NoSuchAlgorithmException::class)
    private fun sha256(path: Path): String {
        val digest = MessageDigest.getInstance("SHA-256")

        Files.newInputStream(path).use { input: InputStream ->
            val buffer = ByteArray(8192)
            while (true) {
                val bytesRead = input.read(buffer)
                if (bytesRead == -1) break
                digest.update(buffer, 0, bytesRead)
            }
        }

        return HexFormat.of().formatHex(digest.digest())
    }
}
