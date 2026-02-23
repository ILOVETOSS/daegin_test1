package com.example.modela2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.modela2.databinding.ActivitySigninBinding
import org.json.JSONObject

class SigninActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySigninBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySigninBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSignin.setOnClickListener {
            val username = binding.idusername.text.toString()
            val password = binding.idpassword.text.toString()

            // 1. 유효성 검사
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "아이디와 비밀번호를 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2. 서버로 보낼 데이터 생성
            val body = JSONObject().apply {
                put("mberId", username)
                put("mberPassword", password)
            }

            Log.d("SigninActivity", "Login Request: $body")




            // 3. API 요청 (로그인 경로는 보통 /authenticate/signin 또는 /login 입니다)
            api.request("POST", "/authenticate/signin", body) { res ->
                runOnUiThread {
                    Log.d("SigninActivity", "Login Response: $res")

                    if (res.optBoolean("success")) {
                        // 로그인 성공
                        Toast.makeText(this, "로그인 성공!", Toast.LENGTH_SHORT).show()

                        // 메인 화면으로 이동
                        val intent = Intent(this, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    } else {
                        // 로그인 실패 (아이디/비번 틀림 등)
                        val errorMessage = res.optString("STATUS_MSG", "로그인 실패")
                        Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }




        binding.btnSignup.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }

        binding.btnReset.setOnClickListener {
            Toast.makeText(this, "비밀번호 재설정 기능은 준비 중입니다.", Toast.LENGTH_SHORT).show()
        }
    }
}