package com.example.androidaijourney

import kotlin.math.exp
import kotlin.random.Random

// Made-up scores for "The best thing about Android is that it's…". A real model scores every token it knows.
val scores = mapOf(
    "flexible" to 3.0, "open" to 2.6, "fun" to 2.0,
    "everywhere" to 1.4, "chaotic" to 0.6, "purple" to -1.0,
)

// Softmax: divide by temperature, then scale so the probabilities add up to 1.
fun probabilities(
    scores: Map<String, Double>,
    temperature: Double,
): List<Pair<String, Double>> {
    val weights = scores.mapValues { exp(it.value / temperature) }
    val total = weights.values.sum()
    return weights.map { (word, w) -> word to w / total }
        .sortedByDescending { it.second }
}

// Keep the best K words, stop once the running total reaches P, then rescale to 1.
fun shortlist(
    words: List<Pair<String, Double>>,
    topK: Int,
    topP: Double,
): List<Pair<String, Double>> {
    var sum = 0.0
    val kept = words.take(topK).takeWhile { (_, p) ->
        (sum < topP).also { sum += p }
    }
    val total = kept.sumOf { it.second }
    return kept.map { (word, p) -> word to p / total }
}

// Weighted random draw: likely words cover more of the 0..1 range, so they win more often.
fun pick(words: List<Pair<String, Double>>): String {
    var r = Random.nextDouble()
    for ((word, p) in words) {
        r -= p
        if (r < 0) return word
    }
    return words.last().first
}
