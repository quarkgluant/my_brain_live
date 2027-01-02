package io.github.quarkgluant.mybrainlive.bluetooth

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

class PluxFrameSpec : DescribeSpec({

    describe("PluxFrame.parse") {

        context("with a standard multi-byte PLUX frame") {
            it("extracts sequence number, digital inputs, 16-bit analog channels, and hex preview") {
                // Byte 0: 0xC1 -> bit7=1, bit6=1; Channels: (0xC102), (0x0304); Last byte: 0xA5 -> seq = 0xA (10)
                val bytes = byteArrayOf(
                    0xC1.toByte(),
                    0x02,
                    0x03,
                    0x04,
                    0xA5.toByte(),
                )

                val frame = PluxFrame.parse(bytes, bytes.size)

                frame.sequence shouldBe 10
                frame.digitalInputs shouldBe listOf(1, 1)
                frame.analogChannels shouldBe listOf(0xC102, 0x0304)
                frame.rawBytesHex shouldBe "C1 02 03 04 A5"
            }

            it("converts cleanly to EegTelemetry with PLUX device type") {
                val bytes = byteArrayOf(0x40, 0x10, 0x00, 0x20, 0x50)
                val telemetry = PluxFrame.parse(bytes, bytes.size).toTelemetry()

                telemetry.deviceType shouldBe EegDeviceType.PLUX
                telemetry.signalQuality shouldBe 0
                telemetry.sequenceNumber shouldBe 5
                telemetry.pluxChannels shouldBe listOf(0x4010, 0x0020)
            }
        }

        context("with an empty or short byte buffer") {
            it("handles zero-length input safely without throwing") {
                val frame = PluxFrame.parse(ByteArray(0), 0)

                frame.sequence shouldBe 0
                frame.digitalInputs shouldBe listOf(0, 0)
                frame.analogChannels.shouldBeEmpty()
                frame.rawBytesHex shouldBe ""
            }
        }
    }
})
