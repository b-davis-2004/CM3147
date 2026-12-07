package com.example.myapplication.data.network

import okhttp3.OkHttpClient
import okhttp3.Request
import org.jetbrains.kotlinx.dataframe.DataFrame
import org.jetbrains.kotlinx.dataframe.io.readJsonStr
import android.util.Log


object BabyNameApiService {


    private const val API_KEY = "UDWCvx0FBEERf487lqbc2IxSBG7LDacNj8rPdoXF"

    private val client = OkHttpClient()

    fun fetchBabyNamesDataFrame(
        gender: String = ""
    ): DataFrame<*> {

        val url =
            if (gender.isBlank()) {
                "https://api.api-ninjas.com/v1/babynames?popular_only=false"
            } else {
                "https://api.api-ninjas.com/v1/babynames?gender=$gender&popular_only=false"
            }

        val request = Request.Builder()
            .url(url)
            .addHeader("X-Api-Key", API_KEY)
            .build()

        val responseBody = client.newCall(request)
            .execute()
            .use { response ->

                if (!response.isSuccessful) {
                    throw Exception(
                        "API request failed with code ${response.code}"
                    )
                }

                response.body?.string()
                    ?: throw Exception("Empty response body")
            }

        println("API RESPONSE:")
        android.util.Log.d("BABY_API", responseBody)
        return DataFrame.readJsonStr(responseBody)
    }
}
