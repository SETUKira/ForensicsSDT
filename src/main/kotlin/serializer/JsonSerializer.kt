package serializer

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.databind.node.ArrayNode
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import model.Bodies
import model.Content
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

class JsonSerializer {
    private val mapper: ObjectMapper = ObjectMapper()
        .enable(SerializationFeature.INDENT_OUTPUT)
        .disable(SerializationFeature.WRITE_SINGLE_ELEM_ARRAYS_UNWRAPPED)

    @Throws(IOException::class)
    fun saveArrays(resultsDir: Path, body: Bodies?, content: Content?): String {
        if (body == null || content == null) {
            return "failed to save"
        }

        appendToJsonArray(resultsDir.resolve("body.json"), body)
        appendToJsonArray(resultsDir.resolve("content.json"), content)
        return "saved successfully"
    }

    @Throws(IOException::class)
    private fun appendToJsonArray(file: Path, value: Any) {
        val array: ArrayNode = if (Files.exists(file) && Files.size(file) > 0) {
            val existing: JsonNode = mapper.readTree(file.toFile())
            if (!existing.isArray) {
                throw IOException("expected: $file")
            }
            existing as ArrayNode
        } else {
            mapper.createArrayNode()
        }

        array.add(mapper.valueToTree<JsonNode>(value))
        mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), array)
    }

    @Throws(IOException::class)
    fun readJSONtoArray(resultsDir: Path, value: String): List<JsonObject> {
        val bodyJsonPath = resultsDir.resolve("body.json")
        val contentJsonPath = resultsDir.resolve("content.json")

        val bodies: JsonArray = Files.newBufferedReader(bodyJsonPath).use { reader ->
            JsonParser.parseReader(reader).asJsonArray
        }
        val fileContents: JsonArray = Files.newBufferedReader(contentJsonPath).use { reader ->
            JsonParser.parseReader(reader).asJsonArray
        }

        val results = mutableListOf<JsonObject>()

        for (contentElement in fileContents) {
            val content = contentElement.asJsonObject
            val contentText = content.get("extractedTxt").asString

            if (!contentText.contains(value)) {
                continue
            }

            val id = content.get("id").asString

            for (bodyElement in bodies) {
                val file = bodyElement.asJsonObject

                if (file.get("id").asString == id) {
                    val result = JsonObject()
                    result.add("text", content)
                    result.add("file", file)
                    results.add(result)
                }
            }
        }

        return results
    }
}
