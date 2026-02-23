package com.example.modela2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.modela2.databinding.ActivitySignupBinding
import org.json.JSONObject

class SignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignupBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnSignup.setOnClickListener {

            val userId = binding.UserId.text.toString()
            val userName = binding.Username.text.toString()
            val userPassword = binding.Userpassword.text.toString()
            val confirmPassword = binding.confirmpassword.text.toString()

            if (userId.isEmpty() || userName.isEmpty() || userPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "아이디, 비밀번호 공백 불가", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (userPassword != confirmPassword) {
                Toast.makeText(this, "비밀번호 불일치", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (userPassword.length < 4) {
                Toast.makeText(this, "비밀번호 4자리 이상", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val body = org.json.JSONObject().apply {
                put("mberId", userId)
                put("mberPassword", userPassword)
                put("mberNm", userName)
            }

            // 💡 로그 1: 서버로 전송하기 직전의 데이터 확인
            Log.d("SignupActivity", "Request Body: ${body.toString(4)}")

            api.request("POST", "/authenticate/signup", body) { res ->
                runOnUiThread {
                    // 💡 로그 2: 서버로부터 받은 응답 원본(JSON)을 그대로 확인 (가장 중요!)
                    Log.d("SignupActivity", "Server Response: ${res.toString(4)}")

                    if (res.optBoolean("success")) {
                        // 💡 로그 3: 성공 분기 진입 확인
                        Log.d("SignupActivity", "Success branch entered")
                        Toast.makeText(this, "회원가입 성공", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, ProfiletargetActivity::class.java))
                        finish()
                    } else {
                        val errorMessage = res.optString("STATUS_MSG", "회원가입 실패")
                        // 💡 로그 4: 실패 분기 진입 및 서버 에러 메시지 확인
                        Log.d("SignupActivity", "Failure branch entered: $errorMessage")
                        Toast.makeText(
                            this,
                            errorMessage,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
        binding.btnBack.setOnClickListener {
            val intent = Intent(this, SigninActivity::class.java)
            startActivity(intent)
        }

        binding.btnSignin.setOnClickListener {
            var intent = Intent(this, SigninActivity::class.java)
            startActivity(intent)
        }
        binding.passwordReset.setOnClickListener {
            Toast.makeText(this, "구현전 입니다", Toast.LENGTH_SHORT).show()
        }
    }
}