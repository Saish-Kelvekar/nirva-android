package com.saish.nirva

object FactTokenizer {

    private val stopWords = setOf(
        "a", "an", "and", "are", "as", "at", "be", "by", "can",
        "do", "does", "for", "from", "how", "i", "in", "include",
        "includes", "is", "it", "its", "me", "of", "on", "or",
        "the", "their", "there", "this", "to", "was", "what",
        "when", "where", "which", "who", "why", "with", "you",
        "your", "known", "tell", "about", "state", "states"
    )

    fun tokenize(text:String):List<String>{
        val words= Regex("[a-z0-9]+").findAll(text.lowercase()).map{it.value}.toList()

        return words.filter{it !in stopWords}
    }

    private val queryExpansions = mapOf(
        "animals" to listOf(
            "wildlife", "tigers", "leopards", "elephants",
            "bison", "sambar", "deer", "bears", "boar",
            "hornbills"
        ),
        "animal" to listOf(
            "wildlife", "tigers", "leopards", "elephants",
            "bison", "sambar", "deer", "bears", "boar"
        ),
        "birds" to listOf("bird", "hornbills"),
        "bird" to listOf("birds", "hornbills")
    )

    fun expandQuery(tokens:List<String>):Set<String>{
        val expandedTerms=tokens.toMutableSet()

        for(term in tokens){
            expandedTerms.addAll(
                queryExpansions[term]?:emptyList()
            )
        }

        return expandedTerms
    }


    fun expandKnownFor(
        question: String,
        terms: Set<String>
    ): Set<String> {
        val expandedTerms = terms.toMutableSet()

        val pattern = Regex(
            """\b(known|famous|popular)\s+for\b""",
            RegexOption.IGNORE_CASE
        )

        if (pattern.containsMatchIn(question)) {
            expandedTerms.addAll(
                listOf(
                    "activities",
                    "rafting",
                    "kayaking",
                    "coracle",
                    "safari",
                    "birdwatching",
                    "wildlife",
                    "attractions"
                )
            )
        }

        return expandedTerms
    }
}