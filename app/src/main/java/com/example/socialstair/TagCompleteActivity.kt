package com.example.socialstair

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.socialstair.databinding.ActivityTagCompleteBinding

class TagCompleteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTagCompleteBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTagCompleteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val isManual = intent.getBooleanExtra(EXTRA_IS_MANUAL, false)
        val toFloor = intent.getIntExtra(EXTRA_FLOOR, 0)
        val fromFloor = intent.getIntExtra(EXTRA_FROM_FLOOR, 0)

        if (isManual && fromFloor > 0 && toFloor > 0) {
            binding.tvCompleteTitle.text = "수기 입력 완료!"
            binding.tvCompleteMessage.text = "${fromFloor}층 → ${toFloor}층 기록이 저장되었습니다"
        } else {
            binding.tvCompleteTitle.text = "태그 완료!"
            binding.tvCompleteMessage.text = "계단 이용이 기록되었습니다"
        }

        Handler(Looper.getMainLooper()).postDelayed({ finish() }, 2500)
    }

    companion object {
        const val EXTRA_IS_MANUAL = "extra_is_manual"
        const val EXTRA_FLOOR = "extra_floor"
        const val EXTRA_FROM_FLOOR = "extra_from_floor"
    }
}
