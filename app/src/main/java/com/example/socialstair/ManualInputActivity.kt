package com.example.socialstair

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.socialstair.data.model.TagData
import com.example.socialstair.data.repository.TagRepository
import com.example.socialstair.databinding.ActivityManualInputBinding
import com.google.firebase.Timestamp

class ManualInputActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManualInputBinding
    private val tagRepository = TagRepository()
    private var deviceUuid = ""

    private var step = Step.FROM   // 현재 단계
    private var fromFloor = 0      // 선택된 출발층

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManualInputBinding.inflate(layoutInflater)
        setContentView(binding.root)

        deviceUuid = intent.getStringExtra(EXTRA_DEVICE_UUID) ?: ""

        binding.btnBack.setOnClickListener { onBackPressed() }

        setupFloorButtons()
        updateStepUI()
    }

    // 뒤로가기: 2단계에서는 1단계로 돌아가기
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (step == Step.TO) {
            step = Step.FROM
            fromFloor = 0
            updateStepUI()
        } else {
            super.onBackPressed()
        }
    }

    private fun setupFloorButtons() {
        floorButtons().forEachIndexed { index, button ->
            val floor = index + 1
            button.setOnClickListener { onFloorSelected(floor) }
        }
    }

    private fun onFloorSelected(floor: Int) {
        when (step) {
            Step.FROM -> {
                fromFloor = floor
                step = Step.TO
                updateStepUI()
            }
            Step.TO -> {
                submitManualTag(fromFloor = fromFloor, toFloor = floor)
            }
        }
    }

    private fun updateStepUI() {
        when (step) {
            Step.FROM -> {
                binding.tvGuide.text = "몇 층에서 오셨나요?"
                binding.tvSubGuide.text = "출발한 층을 선택해주세요"
                floorButtons().forEach { button ->
                    button.isEnabled = true
                    button.background = ContextCompat.getDrawable(this, R.drawable.bg_floor_btn)
                }
            }
            Step.TO -> {
                binding.tvGuide.text = "몇 층으로 오셨나요?"
                binding.tvSubGuide.text = "${fromFloor}층에서 출발 · 올라간 층만 선택 가능해요"
                floorButtons().forEachIndexed { index, button ->
                    val floor = index + 1
                    when {
                        floor == fromFloor -> {
                            // 출발층: 하이라이트 + 비활성화
                            button.isEnabled = false
                            button.background = ContextCompat.getDrawable(this, R.drawable.bg_floor_btn_selected)
                        }
                        floor < fromFloor -> {
                            // 출발층보다 아래: 비활성화 (내려가는 방향 불허)
                            button.isEnabled = false
                            button.background = ContextCompat.getDrawable(this, R.drawable.bg_floor_btn)
                        }
                        else -> {
                            // 출발층보다 위: 활성화
                            button.isEnabled = true
                            button.background = ContextCompat.getDrawable(this, R.drawable.bg_floor_btn)
                        }
                    }
                }
            }
        }
    }

    private fun submitManualTag(fromFloor: Int, toFloor: Int) {
        setButtonsEnabled(false)

        val tagData = TagData(
            cardUid = "MANUAL",
            floor = toFloor,
            fromFloor = fromFloor,
            toFloor = toFloor,
            inputType = "manual",
            timestamp = Timestamp.now(),
            deviceUuid = deviceUuid
        )

        tagRepository.saveTag(
            tagData = tagData,
            onSuccess = {
                runOnUiThread {
                    val intent = Intent(this, TagCompleteActivity::class.java).apply {
                        putExtra(TagCompleteActivity.EXTRA_IS_MANUAL, true)
                        putExtra(TagCompleteActivity.EXTRA_FLOOR, toFloor)
                        putExtra(TagCompleteActivity.EXTRA_FROM_FLOOR, fromFloor)
                    }
                    startActivity(intent)
                    finish()
                }
            },
            onFailure = { e ->
                runOnUiThread {
                    updateStepUI()  // 버튼 상태 복원
                    Toast.makeText(this, "전송 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun floorButtons(): List<Button> = listOf(
        binding.btnFloor1, binding.btnFloor2, binding.btnFloor3, binding.btnFloor4,
        binding.btnFloor5, binding.btnFloor6, binding.btnFloor7
    )

    private fun setButtonsEnabled(enabled: Boolean) {
        floorButtons().forEach { it.isEnabled = enabled }
    }

    private enum class Step { FROM, TO }

    companion object {
        const val EXTRA_DEVICE_UUID = "extra_device_uuid"
    }
}
