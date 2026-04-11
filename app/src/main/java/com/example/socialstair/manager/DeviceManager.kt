package com.example.socialstair.manager

import android.content.Context
import android.provider.Settings
import com.google.firebase.firestore.FirebaseFirestore

/**
 * 기기 식별 및 /devices 컬렉션에서 층수를 가져오는 매니저.
 * Android ID로 기기를 식별하고, Firestore /devices/{floor-N} 문서에서
 * androidId 필드가 일치하는 문서의 floor 값을 반환합니다.
 */
class DeviceManager(private val context: Context) {

    val androidId: String
        get() = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"

    fun getFloor(
        onSuccess: (Int) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        FirebaseFirestore.getInstance()
            .collection("devices")
            .whereEqualTo("androidId", androidId)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                val floor = documents.firstOrNull()?.getLong("floor")?.toInt()
                if (floor != null) {
                    onSuccess(floor)
                } else {
                    onFailure(Exception("이 기기는 /devices에 등록되지 않았습니다. Android ID: $androidId"))
                }
            }
            .addOnFailureListener { e -> onFailure(e) }
    }
}
