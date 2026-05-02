package com.example.socialstair

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.socialstair.data.model.TagData
import com.example.socialstair.data.repository.TagRepository
import com.example.socialstair.databinding.ActivityMainBinding
import com.example.socialstair.manager.DeviceManager
import com.example.socialstair.manager.NfcManager
import com.google.firebase.Timestamp

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var nfcManager: NfcManager
    private lateinit var deviceManager: DeviceManager
    private val tagRepository = TagRepository()

    private var deviceFloor: Int = 0
    private var isProcessingTag = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 화면 항상 켜짐 유지
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        nfcManager = NfcManager(this)
        deviceManager = DeviceManager(this)

        binding.btnManualInput.setOnClickListener {
            if (deviceFloor > 0) {
                startActivity(
                    Intent(this, ManualInputActivity::class.java).apply {
                        putExtra(ManualInputActivity.EXTRA_DEVICE_UUID, deviceManager.androidId)
                    }
                )
            } else {
                Toast.makeText(this, "층수 정보를 불러오는 중입니다.", Toast.LENGTH_SHORT).show()
            }
        }

        loadDeviceFloor()
    }

    // Firestore /devices에서 이 기기의 층수를 조회
    private fun loadDeviceFloor() {
        showState(UiState.Loading)
        deviceManager.getFloor(
            onSuccess = { floor ->
                deviceFloor = floor
                runOnUiThread { showState(UiState.Ready(floor)) }
            },
            onFailure = {
                runOnUiThread { showState(UiState.NotRegistered(deviceManager.androidId)) }
            }
        )
    }

    private fun showState(state: UiState) {
        when (state) {
            UiState.Loading -> {
                binding.tvFloor.text = "-"
                binding.tvNfcStatus.text = "기기 정보 불러오는 중..."
                binding.btnManualInput.isEnabled = false
                binding.tvAndroidId.visibility = View.GONE
            }
            is UiState.Ready -> {
                binding.tvFloor.text = "${state.floor}층 단말기"
                binding.tvNfcStatus.text = when {
                    !nfcManager.isAvailable -> "NFC를 지원하지 않는 기기입니다"
                    !nfcManager.isEnabled -> "설정에서 NFC를 활성화해주세요"
                    else -> "NFC 태그 대기 중"
                }
                binding.btnManualInput.isEnabled = true
                binding.tvAndroidId.visibility = View.GONE
            }
            is UiState.NotRegistered -> {
                binding.tvFloor.text = "미등록 기기"
                binding.tvNfcStatus.text = "관리자에게 기기 등록을 요청해주세요"
                binding.btnManualInput.isEnabled = false
                binding.tvAndroidId.visibility = View.VISIBLE
                binding.tvAndroidId.text = "Android ID: ${state.androidId}"
            }
        }
    }

    override fun onResume() {
        super.onResume()
        nfcManager.enableForegroundDispatch()
    }

    override fun onPause() {
        super.onPause()
        nfcManager.disableForegroundDispatch()
    }

    // NFC 태그 감지 시 호출 (Foreground Dispatch)
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        if (!NfcManager.isNfcIntent(intent)) return
        if (isProcessingTag || deviceFloor == 0) return

        val uid = NfcManager.extractUid(intent) ?: return
        processNfcTag(uid)
    }

    private fun processNfcTag(uid: String) {
        isProcessingTag = true
        binding.tvNfcStatus.text = "태그 처리 중..."

        val tagData = TagData(
            cardUid = uid,
            floor = deviceFloor,
            inputType = "nfc",
            timestamp = Timestamp.now(),
            deviceUuid = deviceManager.androidId
        )

        tagRepository.getNickname(uid) { nickname ->
            runOnUiThread {
                val message = if (nickname != null) "안녕하세요 ${nickname}님!" else "미등록 카드입니다"
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }

            tagRepository.saveTag(
                tagData = tagData,
                onSuccess = {
                    runOnUiThread {
                        isProcessingTag = false
                        startActivity(Intent(this, TagCompleteActivity::class.java))
                    }
                },
                onFailure = { e ->
                    runOnUiThread {
                        isProcessingTag = false
                        binding.tvNfcStatus.text = "NFC 태그 대기 중"
                        Toast.makeText(this, "전송 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }

    private sealed class UiState {
        object Loading : UiState()
        data class Ready(val floor: Int) : UiState()
        data class NotRegistered(val androidId: String) : UiState()
    }
}
