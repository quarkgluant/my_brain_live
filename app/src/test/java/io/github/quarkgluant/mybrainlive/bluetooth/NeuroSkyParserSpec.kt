package io.github.quarkgluant.mybrainlive.bluetooth

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith

class NeuroSkyParserSpec : DescribeSpec({

    fun buildThinkGearPacket(vararg payload: Int, corruptChecksum: Boolean = false): ByteArray {
        val sum = payload.sum()
        val checksum = ((sum.inv()) and 0xFF).let { if (corruptChecksum) (it xor 0xFF) else it }
        val packet = ByteArray(3 + payload.size + 1)
        packet[0] = 0xAA.toByte()
        packet[1] = 0xAA.toByte()
        packet[2] = payload.size.toByte()
        payload.forEachIndexed { idx, value -> packet[3 + idx] = value.toByte() }
        packet[3 + payload.size] = checksum.toByte()
        return packet
    }

    describe("NeuroSkyParser") {

        context("when receiving standard ThinkGear eSense packets") {
            it("decodes poor signal, attention, meditation, and blink strength") {
                val parser = NeuroSkyParser(EegDeviceType.BRAINLINK_LITE)
                val packet = buildThinkGearPacket(
                    0x02, 0,    // Poor signal = 0 (perfect contact)
                    0x04, 72,   // Attention = 72
                    0x05, 88,   // Meditation = 88
                    0x16, 45,   // Blink strength = 45
                )

                val telemetry = parser.parseBytes(packet, packet.size)

                telemetry.deviceType shouldBe EegDeviceType.BRAINLINK_LITE
                telemetry.signalQuality shouldBe 0
                telemetry.attention shouldBe 72
                telemetry.meditation shouldBe 88
                telemetry.blinkStrength shouldBe 45
                telemetry.rawBytesHex shouldStartWith "AA AA"
            }
        }

        context("when receiving 16-bit signed raw wave samples (code 0x80)") {
            it("decodes positive raw values") {
                val parser = NeuroSkyParser(EegDeviceType.MINDWAVE_MOBILE)
                val packet = buildThinkGearPacket(0x80, 0x02, 0x01, 0x2C) // +300

                val telemetry = parser.parseBytes(packet, packet.size)

                telemetry.rawWave shouldBe 300
            }

            it("decodes negative two's complement raw values") {
                val parser = NeuroSkyParser(EegDeviceType.MINDWAVE_MOBILE)
                val packet = buildThinkGearPacket(0x80, 0x02, 0xFF, 0x00) // -256

                val telemetry = parser.parseBytes(packet, packet.size)

                telemetry.rawWave shouldBe -256
            }
        }

        context("when receiving 8-band ASIC EEG power packets (code 0x83)") {
            it("decodes all eight 24-bit big-endian unsigned bands and totalPower") {
                val parser = NeuroSkyParser(EegDeviceType.BRAINLINK_LITE)
                val expected = listOf(
                    0x010203, // delta
                    0x001020, // theta
                    0x000500, // lowAlpha
                    0x000600, // highAlpha
                    0x000300, // lowBeta
                    0x000200, // highBeta
                    0x000100, // lowGamma
                    0x000050, // midGamma
                )
                val bandBytes = expected.flatMap { value ->
                    listOf((value shr 16) and 0xFF, (value shr 8) and 0xFF, value and 0xFF)
                }
                val payload = (listOf(0x83, 24) + bandBytes).toIntArray()
                val packet = buildThinkGearPacket(*payload)

                val telemetry = parser.parseBytes(packet, packet.size)

                telemetry.eegBands shouldBe EegBands(
                    delta = expected[0],
                    theta = expected[1],
                    lowAlpha = expected[2],
                    highAlpha = expected[3],
                    lowBeta = expected[4],
                    highBeta = expected[5],
                    lowGamma = expected[6],
                    midGamma = expected[7],
                )
                telemetry.eegBands.totalPower shouldBe expected.sum()
            }
        }

        context("when handling corrupted or fragmented streams") {
            it("ignores packets with an invalid checksum without losing prior state") {
                val parser = NeuroSkyParser(EegDeviceType.MINDWAVE_MOBILE)
                val valid = buildThinkGearPacket(0x04, 65, 0x05, 80)
                val corrupted = buildThinkGearPacket(0x04, 10, 0x05, 10, corruptChecksum = true)

                parser.parseBytes(valid, valid.size)
                val afterCorrupted = parser.parseBytes(corrupted, corrupted.size)

                afterCorrupted.attention shouldBe 65
                afterCorrupted.meditation shouldBe 80
            }

            it("reassembles a packet split across two consecutive byte chunks") {
                val parser = NeuroSkyParser(EegDeviceType.GENERIC)
                val full = buildThinkGearPacket(0x02, 26, 0x04, 54, 0x05, 91)
                val part1 = full.copyOfRange(0, 5)
                val part2 = full.copyOfRange(5, full.size)

                val mid = parser.parseBytes(part1, part1.size)
                mid.meditation shouldBe 0

                val finalTelemetry = parser.parseBytes(part2, part2.size)
                finalTelemetry.signalQuality shouldBe 26
                finalTelemetry.attention shouldBe 54
                finalTelemetry.meditation shouldBe 91
            }

            it("skips leading noise bytes before the 0xAA 0xAA sync header") {
                val parser = NeuroSkyParser(EegDeviceType.MINDWAVE_MOBILE)
                val noise = byteArrayOf(0x00, 0x12, 0xFF.toByte(), 0xAA.toByte(), 0x55)
                val packet = buildThinkGearPacket(0x05, 77)
                val combined = noise + packet

                val telemetry = parser.parseBytes(combined, combined.size)

                telemetry.meditation shouldBe 77
            }
        }
    }
})
