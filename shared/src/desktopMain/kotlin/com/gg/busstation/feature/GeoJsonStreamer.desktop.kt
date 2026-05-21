package com.gg.busstation.feature

import com.gg.busstation.data.model.CloudFeature
import com.gg.busstation.network.KtorClient
import com.google.gson.JsonParser
import com.google.gson.stream.JsonReader
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsChannel
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.serialization.json.Json
import java.io.InputStreamReader

private val json = Json { ignoreUnknownKeys = true }

actual suspend fun streamGeoJsonFeatures(url: String, onFeature: suspend (CloudFeature) -> Unit) {
    val channel = KtorClient.client.get(url).bodyAsChannel()
    val inputStream = channel.toInputStream()
    JsonReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "features" -> {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        val element = JsonParser.parseReader(reader)
                        val jsonString = element.toString()
                        val feature = json.decodeFromString<CloudFeature>(jsonString)
                        onFeature(feature)
                    }
                    reader.endArray()
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()
    }
}
