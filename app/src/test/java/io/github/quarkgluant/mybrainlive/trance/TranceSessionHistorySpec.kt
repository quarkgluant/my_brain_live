package io.github.quarkgluant.mybrainlive.trance

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

class TranceSessionHistorySpec : DescribeSpec({

    fun sampleEntry(
        id: Long,
        inducerNote: String = "",
        tags: List<String> = emptyList(),
        markers: List<TranceMarker> = emptyList(),
        peakDepth: Int = 70,
    ) = TranceJournalEntry(
        id = id,
        timestamp = id * 1000L,
        protocol = TranceProtocol.SOMBRUN_SOUND_LOOPS,
        durationSeconds = 900,
        peakDepthScore = peakDepth,
        avgDepthScore = 60,
        crossoverCount = 3,
        avgThetaAlphaRatio = 1.15f,
        avgAperiodicSlope = 1.45f,
        avgSpectralEntropy = 0.72f,
        inducerNote = inducerNote,
        phenomenologyTags = tags,
        markers = markers,
    )

    describe("TranceSessionHistory") {

        describe("appendAndTrim") {
            it("prepends new sessions and keeps at most the 5 most recent sessions") {
                var history = emptyList<TranceJournalEntry>()

                for (sessionId in 1L..7L) {
                    history = TranceSessionHistory.appendAndTrim(history, sampleEntry(id = sessionId))
                }

                history shouldHaveSize TranceSessionHistory.MAX_SAVED_SESSIONS
                history.map { it.id } shouldBe listOf(7L, 6L, 5L, 4L, 3L)
            }

            it("replaces an existing entry with the same id without duplicating it") {
                val initial = listOf(sampleEntry(id = 2L), sampleEntry(id = 1L))
                val updated = TranceSessionHistory.appendAndTrim(
                    existing = initial,
                    newEntry = sampleEntry(id = 2L, peakDepth = 95),
                )

                updated shouldHaveSize 2
                updated.first().id shouldBe 2L
                updated.first().peakDepthScore shouldBe 95
            }
        }

        describe("upsertAndTrim") {
            context("when completing an already auto-saved session with notes and tags") {
                it("updates the auto-saved entry in place without creating a duplicate") {
                    val existing = listOf(
                        sampleEntry(id = 10L, inducerNote = "", tags = emptyList()),
                        sampleEntry(id = 9L, inducerNote = "ancienne séance"),
                    )
                    val draft = sampleEntry(
                        id = 999L,
                        inducerNote = "balancement léger",
                        tags = listOf("Absorption profonde", "Imagerie spontanée"),
                    )

                    val result = TranceSessionHistory.upsertAndTrim(
                        existing = existing,
                        entry = draft,
                        targetEntryId = 10L,
                    )

                    result shouldHaveSize 2
                    result[0].id shouldBe 10L
                    result[0].inducerNote shouldBe "balancement léger"
                    result[0].phenomenologyTags shouldBe listOf("Absorption profonde", "Imagerie spontanée")
                    result[1].id shouldBe 9L
                }

                it("preserves existing session markers if the draft has none") {
                    val marker = TranceMarker(
                        elapsedSeconds = 240,
                        phase = TranceSessionPhase.EXPLORATION,
                        label = "Bascule ressentie",
                        depthScore = 84,
                        thetaAlphaRatio = 1.3f,
                        aperiodicSlope = 1.6f,
                    )
                    val existing = listOf(sampleEntry(id = 20L, markers = listOf(marker)))
                    val draft = sampleEntry(id = 21L, inducerNote = "respiration", markers = emptyList())

                    val result = TranceSessionHistory.upsertAndTrim(
                        existing = existing,
                        entry = draft,
                        targetEntryId = 20L,
                    )

                    result shouldHaveSize 1
                    result[0].markers shouldBe listOf(marker)
                    result[0].inducerNote shouldBe "respiration"
                }
            }

            context("when no auto-saved entry matches targetEntryId") {
                it("inserts the entry and trims history to 5 sessions") {
                    val existing = (5L downTo 1L).map { sampleEntry(id = it) }
                    val manual = sampleEntry(id = 6L, inducerNote = "note manuelle")

                    val result = TranceSessionHistory.upsertAndTrim(
                        existing = existing,
                        entry = manual,
                        targetEntryId = null,
                    )

                    result shouldHaveSize 5
                    result.map { it.id } shouldBe listOf(6L, 5L, 4L, 3L, 2L)
                }
            }
        }
    }
})
