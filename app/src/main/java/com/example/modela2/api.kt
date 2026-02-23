package com.example.modela2

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.lang.reflect.Method
import java.net.HttpURLConnection
import java.net.URL
import javax.security.auth.callback.Callback

object api{
    const val BASE_URL ="http://10.0.2.2:51091/api"
    var token = ""
    fun request(
        method: String,
        path: String,
        body: JSONObject,
        callback: (JSONObject) -> Unit
    ){
        Thread {
            try {
                val url = URL(BASE_URL + path)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = method
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true

                conn.outputStream.use {
                    it.write(body.toString().toByteArray())
                }
                val res = conn.inputStream.bufferedReader().readText()
                callback(JSONObject(res))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }
}