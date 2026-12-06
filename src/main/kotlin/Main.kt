import Output.DirectoryFormatter
import Serializer.JsonSerializer
import com.google.gson.JsonObject
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.util.Scanner

class Main {
    val sc = Scanner(System.`in`)
    val dirForm = DirectoryFormatter()

    @Throws(IOException::class)
    fun main() {
        dirForm.createScansDir()
        app()
    }

    @Throws(IOException::class)
    fun app() {
        var index: Int

        do {
            println(
                """
                1.	Create Record
                2.	View Existing

                0.	Exit
                """.trimIndent()
            )

            index = sc.nextInt()
            sc.nextLine()

            when (index) {
                1 -> {
                    initDataScrape()
                }

                2 -> {
                    val scansDir = dirForm.getScansDir()
                    val records = listRecordFolders(scansDir)

                    if (records.isEmpty()) {
                        println("No saved records.")
                        continue
                    }

                    for (i in records.indices) {
                        println("${i + 1}. ${records[i].fileName}")
                    }

                    println("Choose a record number:")
                    val choice = sc.nextInt()
                    sc.nextLine()

                    if (choice < 1 || choice > records.size) {
                        println("Invalid option.")
                        continue
                    }

                    getInfo(records[choice - 1])
                }

                0 -> {
                    println("bye!")
                }

                else -> {
                    println("Invalid Option")
                }
            }
        } while (index != 0)
    }

    @Throws(IOException::class)
    fun initDataScrape() {
        println("Enter Path: ") // /Users/setu20117306/Desktop/testicals
        val path = sc.nextLine()
        FileReader.readTextFiles(path)
    }

    @Throws(IOException::class)
    fun getInfo(resultsDir: Path) {
        println("Enter a key word you want to find: ")
        val value = sc.nextLine().trim()
        val serializer = JsonSerializer()
        val results: List<JsonObject> = serializer.readJSONtoArray(resultsDir, value)
        printResults(results)
    }

    @Throws(IOException::class)
    private fun listRecordFolders(scansDir: Path): List<Path> {
        return Files.list(scansDir).use { paths ->
            paths
                .filter { Files.isDirectory(it) }
                .sorted()
                .toList()
        }
    }

    fun printResults(results: List<JsonObject>) {
        if (results.isEmpty()) {
            println("Couldn't Find similarities")
            return
        }

        for (result in results) {
            val text = result.getAsJsonObject("text")
            val file = result.getAsJsonObject("file")

            println("File Found:")
            println("  Name:\t${file.get("filename").asString}")
            println("  Extension:\t${file.get("extension").asString}")
            println("  Path:\t${file.get("path").asString}")
            println("  Size:\t${file.get("fileSize").asLong} Bytes")
            println("  Hash:\t${file.get("fileHash").asString}")
            println("  Method:\t${text.get("extractionMethod").asString}")
            println("  Text Found:\t")

            val extractedText = text.get("extractedTxt").asString
            println("  " + extractedText.replace("\n", "\n  "))

            println("----------------------------------------")
        }
    }
}