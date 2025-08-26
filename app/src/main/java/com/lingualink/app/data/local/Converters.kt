package com.lingualink.app.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    @TypeConverter
    fun fromString(value: String?): List<String>? =
        value?.let { Gson().fromJson(it, object : TypeToken<List<String>>() {}.type) }

    @TypeConverter
    fun toString(value: List<String>?): String? = Gson().toJson(value)
}