package com.example.socialstair.data.model

import com.google.firebase.Timestamp

data class TagData(
    val cardUid: String,
    val floor: Int,          // 도착층 (기존 유지)
    val fromFloor: Int = 0,  // 출발층 (manual 전용)
    val toFloor: Int = 0,    // 도착층 중복 저장 (manual 전용)
    val inputType: String,   // "nfc" 또는 "manual"
    val timestamp: Timestamp,
    val deviceUuid: String
)

fun TagData.toMap(): Map<String, Any> {
    val map = mutableMapOf<String, Any>(
        "cardUid" to cardUid,
        "floor" to floor,
        "inputType" to inputType,
        "timestamp" to timestamp,
        "deviceUuid" to deviceUuid
    )
    if (fromFloor > 0) map["fromFloor"] = fromFloor
    if (toFloor > 0) map["toFloor"] = toFloor
    return map
}
