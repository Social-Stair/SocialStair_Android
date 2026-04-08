package com.example.socialstair

import android.graphics.Color
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import androidx.appcompat.app.AppCompatActivity
import com.example.socialstair.databinding.ActivityMainBinding
import android.view.View
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // 층수 변수
    private var currentFloor = 1;

    // 현재 측정 중인지 확인하는 변수
    private var isTracking = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 층수에 따라 버튼 변경 체크
        updateFloorUI()

        // 처음 화면이 켜졌을 때의 텍스트 세팅
        setInitialText()

        // 층수 글자 자체를 클릭했을 때 이벤트
        binding.tvFloor.setOnClickListener {
            // 비활성화일 때만 모달 띄우기
            if (!isTracking) {
                showFloorInputDialog()
            }
        }

        // 층수 버튼 클릭 이벤트
        binding.btnFloorUp.setOnClickListener {
            currentFloor++
            updateFloorUI()
        }

        binding.btnFloorDown.setOnClickListener {
            if (currentFloor > 1) {
                currentFloor--
                updateFloorUI()
            }
        }



        // 활성화 버튼 클릭 이벤트
        binding.btnNfcTag.setOnClickListener {
            // 켜고 끄기
            isTracking = !isTracking

            // 화면 변경
            updateScreenState()

            // 백엔드 코드 실행
            sendDataToBackend()
        }
    }

    // 화면 상태를 바꿔주는 함수
    private fun updateScreenState() {
        if (isTracking) {
            // 활성화 상태
            binding.tvFloor.text = "${currentFloor}층"
            binding.btnNfcTag.setImageResource(R.drawable.bg_circle_active)

            // 층수 버튼 숨기기
            binding.btnFloorUp.visibility = View.INVISIBLE
            binding.btnFloorDown.visibility = View.INVISIBLE

            binding.tvMainGuide.text = "위 버튼을 통해\n‘NFC 태깅’을 비활성화 할 수 있어요"
            binding.tvMainGuide.setTextColor(Color.parseColor("#111111"))
            binding.tvSubGuide.text = "비활성화시 사용자의 활동 측정을 중단합니다"

        } else {
            // 비활성화 상태
            binding.tvFloor.text = "${currentFloor}층"
            binding.btnNfcTag.setBackgroundResource(R.drawable.bg_circle_base)
            binding.btnNfcTag.setImageResource(R.drawable.bg_circle_shadow)

            // 층수 버튼 나타내기
            binding.btnFloorUp.visibility = View.VISIBLE
            binding.btnFloorDown.visibility = View.VISIBLE

            updateFloorUI()

            setInitialText()
            binding.tvSubGuide.text = "활성화시 사용자의 활동 측정이 가능해집니다"
        }
    }

    private fun updateFloorUI() {
        binding.tvFloor.text = "${currentFloor}층"

        // 1층일 때 화살표 색 비활성화
        if (currentFloor == 1) {
            binding.btnFloorDown.setImageResource(R.drawable.ic_arrow_left_off)
            binding.btnFloorDown.isEnabled = false // 클릭 안되게 막기
        } else {
            binding.btnFloorDown.setImageResource(R.drawable.ic_arrow_left_on)
            binding.btnFloorDown.isEnabled = true
        }
    }

    // 백엔드 코드
    private fun sendDataToBackend() {
        if (isTracking) {
            // TODO: 백엔드 개발자에게 "측정 시작(Start)" API 쏘기 등
        } else {
            // TODO: 백엔드 개발자에게 "측정 종료(Stop)" API 쏘기 등
        }
    }

    // 처음 글자 색상 초기화
    private fun setInitialText() {
        val fullText = "위 버튼을 통해\n‘NFC 태깅’을 활성화 해주세요"
        val spannable = SpannableStringBuilder(fullText)

        val highlightColor = ForegroundColorSpan(Color.parseColor("#3B57BC"))
        val highlightColor2 = ForegroundColorSpan(Color.parseColor("#3B57BC"))

        val start1 = fullText.indexOf("NFC 태깅")
        if (start1 != -1) spannable.setSpan(highlightColor, start1, start1 + 6, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

        val start2 = fullText.indexOf("활성화")
        if (start2 != -1) spannable.setSpan(highlightColor2, start2, start2 + 3, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

        binding.tvMainGuide.text = spannable
    }

    // 직접 층수를 입력받는 모달창 함수
    private fun showFloorInputDialog() {
        // 입력 칸 만들기
        val editText = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "예: 15"
            setPadding(20, 40, 20, 40)
        }

        // 입력 칸 넣을 콘테이너
        val container = android.widget.FrameLayout(this)
        container.setPadding(64, 24, 64, 0)
        container.addView(editText)

        // 모달창 조립하기
        AlertDialog.Builder(this)
            .setTitle("층수 직접 입력")
            .setMessage("이동할 층수를 입력해주세요.")
            .setView(container)
            .setPositiveButton("확인") { _, _ ->
                val input = editText.text.toString()

                if (input.isNotEmpty()) {
                    val newFloor = input.toIntOrNull()

                    if (newFloor != null && newFloor > 0) {
                        currentFloor = newFloor
                        updateFloorUI()
                    } else {
                        Toast.makeText(this, "1 이상의 올바른 층수를 입력해주세요.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("취소", null)
            .show()
    }
}