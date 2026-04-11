package com.example.socialstair.manager

import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Build

/**
 * NFC Foreground Dispatch를 관리하는 매니저.
 * onResume()에서 enableForegroundDispatch(), onPause()에서 disable 호출 필요.
 * 태그 감지 시 Activity의 onNewIntent()로 전달되며, extractUid()로 UID를 추출합니다.
 */
class NfcManager(private val activity: Activity) {

    private val nfcAdapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(activity)

    val isAvailable: Boolean get() = nfcAdapter != null
    val isEnabled: Boolean get() = nfcAdapter?.isEnabled == true

    private val pendingIntent: PendingIntent = PendingIntent.getActivity(
        activity,
        0,
        Intent(activity, activity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_MUTABLE
    )

    private val intentFilters = arrayOf(
        IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED),
        IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED),
        IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED).apply {
            try { addDataType("*/*") } catch (_: IntentFilter.MalformedMimeTypeException) {}
        }
    )

    fun enableForegroundDispatch() {
        if (isEnabled) {
            nfcAdapter?.enableForegroundDispatch(activity, pendingIntent, intentFilters, null)
        }
    }

    fun disableForegroundDispatch() {
        nfcAdapter?.disableForegroundDispatch(activity)
    }

    companion object {
        private val NFC_ACTIONS = setOf(
            NfcAdapter.ACTION_TAG_DISCOVERED,
            NfcAdapter.ACTION_TECH_DISCOVERED,
            NfcAdapter.ACTION_NDEF_DISCOVERED
        )

        fun isNfcIntent(intent: Intent): Boolean = intent.action in NFC_ACTIONS

        /**
         * Intent에서 NFC 태그 UID를 추출해 "XX:XX:XX:XX" 형식의 대문자 hex 문자열로 반환.
         * NTAG213의 경우 7바이트 UID.
         */
        fun extractUid(intent: Intent): String? {
            val tag: Tag? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(NfcAdapter.EXTRA_TAG, Tag::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
            }
            return tag?.id?.joinToString(":") { byte -> "%02X".format(byte) }
        }
    }
}
