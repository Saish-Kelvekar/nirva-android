package com.saish.nirva


import  android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


object FactLoader {

    fun loadFacts(context: Context):List<Fact>{
        val jsonString=context.assets
            .open("raw_facts.json")
            .bufferedReader()
            .use{it.readText()}

        val listType=object:TypeToken<List<Fact>>(){}.type
        return Gson().fromJson(jsonString,listType)
    }
}