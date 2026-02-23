package com.example.modela2

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.modela2.databinding.ActivityProfiletargetBinding
import org.json.JSONObject

class ProfiletargetActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfiletargetBinding
    private var selectedGender = "M" // 기본값 설정 (M: 남성, W: 여성)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfiletargetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. 성별 선택 클릭 리스너 초기화
        initGenderSelection()

        // 2. COMPLETE 버튼 (API 전송)
        binding.btnComplete.setOnClickListener {
            val username = binding.usercomp.text.toString()
            val height = binding.userheight.text.toString()
            val weight = binding.userweight.text.toString()
            val birth = binding.userbirth.text.toString()
            val foot = binding.userfoot.text.toString()
            val waterdrop = binding.userwaterdrop.text.toString()


            if (height.isEmpty() || weight.isEmpty() || selectedGender.isEmpty() || username.isEmpty() || birth.isEmpty() || foot.isEmpty() || waterdrop.isEmpty()) {
                Toast.makeText(this, "모든 정보를 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 서버로 보낼 JSON 데이터 구성
            val body = JSONObject().apply {
                put("height", height.toInt())
                put("weight", weight.toInt())
                put("sexdstn", selectedGender)
                put("birth", birth)
                put("foot", foot.toInt())
                put("waterdrop", waterdrop.toInt())
            }
            //log
            Log.d("ProfileActivity", "Request Body: $body")


            // api.kt의 request 함수 사용
            api.request("POST", "/profile", body) { res ->
                runOnUiThread {
                    Log.d("ProfileActivity", "Response: $res")

                    if (res.optBoolean("success")) {
                        Toast.makeText(this, "프로필 설정 완료!", Toast.LENGTH_SHORT).show()
                        // 메인 화면으로 이동하면서 이전 기록 삭제
                        val intent = Intent(this, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    } else {
                        val msg = res.optString("STATUS_MSG", "저장 실패")
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // 3. 뒤로가기 버튼 (이미 Signup에서 왔으므로 finish만 하면 됨)
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun initGenderSelection() {
        // 남성 레이아웃 클릭 시
        binding.layoutMale.setOnClickListener {
            updateGenderUI("M")
        }
        // 여성 레이아웃 클릭 시
        binding.layoutFemale.setOnClickListener {
            updateGenderUI("W")
        }
        // 초기 상태 남성으로 설정
        updateGenderUI("M")
    }

    private fun updateGenderUI(gender: String) {
        selectedGender = gender
        val isMale = (gender == "M")

        // 남성 UI 토글
        binding.layoutMale.isSelected = isMale
        val maleColor = if (isMale) Color.BLACK else Color.LTGRAY
        binding.ivMale.imageTintList = ColorStateList.valueOf(maleColor)
        binding.tvMale.setTextColor(maleColor)

        // 여성 UI 토글
        binding.layoutFemale.isSelected = !isMale
        val femaleColor = if (!isMale) Color.BLACK else Color.LTGRAY
        binding.ivFemale.imageTintList = ColorStateList.valueOf(femaleColor)
        binding.tvFemale.setTextColor(femaleColor)
    }
}