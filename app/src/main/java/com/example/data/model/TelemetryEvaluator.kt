package com.example.data.model

/**
 * Pure domain evaluator for Cocoflow telemetry freshness and ESP32 safety interlocks.
 * Keeps safety verification deterministic and directly unit-testable.
 */
object TelemetryEvaluator {
    const val LIVE_WINDOW_MS = 5_000L
    const val MIN_SCRAP_WEIGHT_G = 50.0

    fun evaluateFreshness(
        firebaseConnected: Boolean,
        telemetry: MachineTelemetry?,
        nowMs: Long,
    ): Pair<TelemetryFreshness, Long?> {
        val refTimeMs = telemetry?.parsedTimestampMs ?: telemetry?.receivedAtMs
        val ageMs = refTimeMs?.let { (nowMs - it).coerceAtLeast(0L) }
        val freshness = when {
            !firebaseConnected && telemetry == null -> TelemetryFreshness.OFFLINE
            telemetry == null -> TelemetryFreshness.WAITING
            !firebaseConnected -> TelemetryFreshness.OFFLINE
            ageMs != null && ageMs < LIVE_WINDOW_MS -> TelemetryFreshness.LIVE
            else -> TelemetryFreshness.STALE
        }
        return freshness to ageMs?.div(1000L)
    }

    fun buildSafetyInterlockChecklist(telemetry: MachineTelemetry?): List<InterlockCheckItem> {
        val s = telemetry?.sensors
        val a = telemetry?.actuators

        val lidStatus = when (s?.safetyLidClosed) {
            true -> InterlockStatus.PASS
            false -> InterlockStatus.FAIL
            null -> InterlockStatus.UNKNOWN
        }
        val waterStatus = when (s?.reservoirFloatOk) {
            true -> InterlockStatus.PASS
            false -> InterlockStatus.FAIL
            null -> InterlockStatus.UNKNOWN
        }
        val scrapIrStatus = when (s?.scrapDetected) {
            true -> InterlockStatus.PASS
            false -> InterlockStatus.FAIL
            null -> InterlockStatus.UNKNOWN
        }
        val scrapWeightStatus = when {
            s == null || s.upperHx711Ready == false || s.upperHx711WeightG == null -> InterlockStatus.UNKNOWN
            s.upperHx711WeightG >= MIN_SCRAP_WEIGHT_G -> InterlockStatus.PASS
            else -> InterlockStatus.FAIL
        }
        val loadCellsStatus = when {
            s == null -> InterlockStatus.UNKNOWN
            s.upperHx711Ready == false || s.hx711Ready == false -> InterlockStatus.FAIL
            s.upperHx711Calibrated == false || s.lowerHx711Calibrated == false -> InterlockStatus.FAIL
            s.upperHx711Ready == true && s.hx711Ready == true -> InterlockStatus.PASS
            else -> InterlockStatus.UNKNOWN
        }
        val doorStatus = when {
            a == null -> InterlockStatus.UNKNOWN
            a.stepperDoorPositionKnown == true && a.stepperDoorOpen == false -> InterlockStatus.PASS
            a.stepperDoorPositionKnown == false || a.stepperDoorOpen == true -> InterlockStatus.FAIL
            else -> InterlockStatus.UNKNOWN
        }

        return listOf(
            InterlockCheckItem(
                id = "lid",
                label = "Safety lid interlock (HC-SR04)",
                status = lidStatus,
                detail = when (lidStatus) {
                    InterlockStatus.PASS -> "Closed (${s?.safetyLidDistanceCm?.let { String.format("%.1f cm", it) } ?: "OK"})"
                    InterlockStatus.FAIL -> "Lid open (${s?.safetyLidDistanceCm?.let { String.format("%.1f cm", it) } ?: "open"})"
                    InterlockStatus.UNKNOWN -> "Waiting for ultrasonic telemetry"
                },
            ),
            InterlockCheckItem(
                id = "water",
                label = "Water reservoir float (GPIO 27)",
                status = waterStatus,
                detail = when (waterStatus) {
                    InterlockStatus.PASS -> "Water available"
                    InterlockStatus.FAIL -> "Reservoir LOW / EMPTY"
                    InterlockStatus.UNKNOWN -> "No float reading"
                },
            ),
            InterlockCheckItem(
                id = "scrap_ir",
                label = "Coconut scrap IR (GPIO 34)",
                status = scrapIrStatus,
                detail = when (scrapIrStatus) {
                    InterlockStatus.PASS -> "Scrap object detected"
                    InterlockStatus.FAIL -> "No coconut scrap detected"
                    InterlockStatus.UNKNOWN -> "No IR reading"
                },
            ),
            InterlockCheckItem(
                id = "scrap_weight",
                label = "Minimum scrap mass (≥ 50 g)",
                status = scrapWeightStatus,
                detail = when (scrapWeightStatus) {
                    InterlockStatus.PASS -> String.format("%.1f g loaded", s?.upperHx711WeightG ?: 0.0)
                    InterlockStatus.FAIL -> String.format("%.1f g (below 50 g minimum)", s?.upperHx711WeightG ?: 0.0)
                    InterlockStatus.UNKNOWN -> "Upper HX711 weight unavailable"
                },
            ),
            InterlockCheckItem(
                id = "load_cells",
                label = "Upper & lower HX711 scales",
                status = loadCellsStatus,
                detail = when (loadCellsStatus) {
                    InterlockStatus.PASS -> "Both scales ready & calibrated"
                    InterlockStatus.FAIL -> "Scale not ready or needs calibration"
                    InterlockStatus.UNKNOWN -> "Waiting for HX711 readiness flags"
                },
            ),
            InterlockCheckItem(
                id = "door",
                label = "Dispensing stepper door closed",
                status = doorStatus,
                detail = when (doorStatus) {
                    InterlockStatus.PASS -> "Confirmed closed (step estimate)"
                    InterlockStatus.FAIL -> "Open or position unconfirmed"
                    InterlockStatus.UNKNOWN -> "No door status received"
                },
            ),
        )
    }

    fun collectStartRejections(
        telemetry: MachineTelemetry?,
        freshness: TelemetryFreshness,
    ): List<String> {
        if (telemetry == null || freshness == TelemetryFreshness.OFFLINE) {
            return listOf("Machine is offline or no live ESP32 telemetry has been received.")
        }
        return buildList {
            if (freshness == TelemetryFreshness.STALE) {
                add("Telemetry is stale — waiting for fresh ESP32 heartbeat before allowing start.")
            }
            if (telemetry.safetyOk != true) {
                if (telemetry.activeFaults.isNotEmpty()) {
                    addAll(telemetry.activeFaults)
                } else {
                    add("ESP32 start interlocks are not confirmed ready.")
                }
            }
            if (telemetry.sensors.reservoirFloatOk == false) {
                add("Water reservoir reports LOW / EMPTY.")
            }
            if (telemetry.sensors.safetyLidClosed == false) {
                add("Safety lid is OPEN.")
            }
            if (telemetry.sensors.scrapDetected == false) {
                add("Coconut scrap IR has not detected scrap.")
            }
            val upperG = telemetry.sensors.upperHx711WeightG
            if (upperG == null || upperG < MIN_SCRAP_WEIGHT_G) {
                add("Upper load cell scrap weight is below 50 g or unavailable.")
            }
            if (telemetry.sensors.hx711Ready != true) {
                add("Lower HX711 milk scale is not ready.")
            }
        }.distinct()
    }
}
