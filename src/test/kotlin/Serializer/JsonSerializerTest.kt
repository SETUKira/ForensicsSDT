package Serializer

import com.google.gson.JsonParser
import model.Bodies
import model.Content
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import serializer.JsonSerializer
import java.nio.file.Files
import java.nio.file.Path

class JsonSerializerTest {
    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `saveArrays writes body and content JSON arrays`() {
        val serializer = JsonSerializer()
        val body = sampleBody(id = 4)
        val content = sampleContent(id = 4, text = "i <3 my gf")

        val message = serializer.saveArrays(tempDir, body, content)

        assertEquals("saved successfully", message)
        assertTrue(Files.exists(tempDir.resolve("body.json")))
        assertTrue(Files.exists(tempDir.resolve("content.json")))

        val bodyJson = JsonParser.parseString(Files.readString(tempDir.resolve("body.json"))).asJsonArray
        val contentJson = JsonParser.parseString(Files.readString(tempDir.resolve("content.json"))).asJsonArray

        assertEquals(1, bodyJson.size())
        assertEquals("txt3.txt", bodyJson[0].asJsonObject.get("filename").asString)
        assertEquals(1, contentJson.size())
        assertEquals("i <3 my gf", contentJson[0].asJsonObject.get("extractedTxt").asString)
    }

    @Test
    fun `readJSONtoArray finds text and joins matching body by id`() {
        val serializer = JsonSerializer()
        serializer.saveArrays(tempDir, sampleBody(id = 4), sampleContent(id = 4, text = "i <3 my gf"))
        serializer.saveArrays(tempDir, sampleBody(id = 5), sampleContent(id = 5, text = "unrelated text"))

        val results = serializer.readJSONtoArray(tempDir, "<3")

        assertEquals(1, results.size)
        assertEquals("i <3 my gf", results[0].getAsJsonObject("text").get("extractedTxt").asString)
        assertEquals("txt3.txt", results[0].getAsJsonObject("file").get("filename").asString)
        assertEquals("4", results[0].getAsJsonObject("file").get("id").asString)
    }

    @Test
    fun `readJSONtoArray returns empty list when there is no match`() {
        val serializer = JsonSerializer()
        serializer.saveArrays(tempDir, sampleBody(id = 4), sampleContent(id = 4, text = "hello world"))

        val results = serializer.readJSONtoArray(tempDir, "missing")

        assertTrue(results.isEmpty())
    }

    private fun sampleBody(id: Int) = Bodies(
        id = id,
        scanId = 1,
        filename = "txt3.txt",
        extension = "txt",
        path = "/example/txt3.txt",
        fileSize = 11L,
        fileHash = "abc123"
    )

    private fun sampleContent(id: Int, text: String) = Content(
        id = id,
        extractedTxt = text,
        extractionMethod = "parsing",
        processedAt = "2026-12-06, 12-46-51"
    )
}
