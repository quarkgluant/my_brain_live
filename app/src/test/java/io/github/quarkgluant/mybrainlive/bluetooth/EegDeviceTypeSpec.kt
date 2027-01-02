package io.github.quarkgluant.mybrainlive.bluetooth

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe

class EegDeviceTypeSpec : DescribeSpec({

    describe("EegDeviceType.detectType") {

        context("when the device name is missing or blank") {
            it("falls back to GENERIC for null, empty, or whitespace-only names") {
                EegDeviceType.detectType(null) shouldBe EegDeviceType.GENERIC
                EegDeviceType.detectType("") shouldBe EegDeviceType.GENERIC
                EegDeviceType.detectType("   ") shouldBe EegDeviceType.GENERIC
            }
        }

        context("when detecting BrainLink Lite headsets") {
            it("recognizes Macrotellect / BrainLink naming patterns case-insensitively") {
                EegDeviceType.detectType("BrainLink_Lite") shouldBe EegDeviceType.BRAINLINK_LITE
                EegDeviceType.detectType("BRAINLINK LITE V2.0") shouldBe EegDeviceType.BRAINLINK_LITE
                EegDeviceType.detectType("Macrotellect_BL") shouldBe EegDeviceType.BRAINLINK_LITE
            }
        }

        context("when detecting NeuroSky MindWave headsets") {
            it("recognizes MindWave, NeuroSky, and TGAM identifiers") {
                EegDeviceType.detectType("MindWave Mobile") shouldBe EegDeviceType.MINDWAVE_MOBILE
                EegDeviceType.detectType("NeuroSky-TGAM") shouldBe EegDeviceType.MINDWAVE_MOBILE
                EegDeviceType.detectType("MW2-Headset") shouldBe EegDeviceType.MINDWAVE_MOBILE
            }
        }

        context("when detecting PLUX / BITalino devices") {
            it("recognizes PLUX, BITalino, and Revolution identifiers") {
                EegDeviceType.detectType("BITalino-12-34") shouldBe EegDeviceType.PLUX
                EegDeviceType.detectType("PLUX Revolution BT") shouldBe EegDeviceType.PLUX
                EegDeviceType.detectType("BiosignalsPlux") shouldBe EegDeviceType.PLUX
            }
        }

        context("when the Bluetooth name is unrecognized") {
            it("returns GENERIC") {
                EegDeviceType.detectType("HC-05") shouldBe EegDeviceType.GENERIC
                EegDeviceType.detectType("CustomSensor-01") shouldBe EegDeviceType.GENERIC
            }
        }
    }
})
