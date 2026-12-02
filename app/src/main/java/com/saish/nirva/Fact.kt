package com.saish.nirva

data class Fact(
    val id: String,
    val category: String,
    val topic: String,
    val fact: String,
    val source: String,
    val source_url: String,
    val confidence: String,
    val time_sensitive: Boolean,
    val status: String
)