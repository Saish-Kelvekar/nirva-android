package com.saish.nirva

object BM25Retriever {
    fun retrieve(
        question:String,
        facts:List<Fact>,
        limit:Int=5
    ):List<Fact>{
        if(facts.isEmpty()||limit <=0){
            return emptyList()
        }
        var queryTerms= FactTokenizer.expandQuery(
            FactTokenizer.tokenize(question)
        )

        queryTerms= FactTokenizer.expandKnownFor(
            question,queryTerms
        )

        if (queryTerms.isEmpty()) {
            return emptyList()
        }
        val documents=facts.map{
            fact->
            FactTokenizer.tokenize(
                "${fact.fact} ${fact.category} ${fact.topic}"
            )
        }

        val documentLengths=documents.map{it.size}

        val totalDocuments=documents.size
        val averageLength=documentLengths.average()
        if (averageLength <= 0.0) {
            return emptyList()
        }

        val documentFrequency=queryTerms.associateWith { term->
            documents.count{
                document->term in document
            }
        }

        val k1=1.5
        val b=0.75

        val results = mutableListOf<Pair<Fact, Double>>()

        for (index in documents.indices) {
            val terms = documents[index]
            val docLength = documentLengths[index]
            val fact = facts[index]

            var score = 0.0

            for (term in queryTerms) {
                val frequency = terms.count { it == term }

                if (frequency == 0) continue
                val df = documentFrequency[term] ?: 0

                val idf = kotlin.math.ln(
                    1.0 + (totalDocuments - df + 0.5) / (df + 0.5)
                )

                val numerator = frequency * (k1 + 1)

                val denominator = frequency + k1 * (1 - b + b * docLength / averageLength)

                score += idf * numerator / denominator

                if (score >0.0){
                    results.add(Pair(fact,score))
                }
            }
        }
        return results.sortedByDescending { it.second }.take(limit).map{it.first}
    }
}