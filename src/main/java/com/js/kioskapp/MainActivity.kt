package com.js.kioskapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.js.kioskapp.data.DataManager
import com.js.kioskapp.databinding.ActivityMainBinding
import java.io.IOException

/**
 * 메인 액티비티이고 카페 이름을 표시할 예정입니다.
 * @author ehrl1234
 * @property binding 뷰 바인딩을 위한 변수입니다.
 */
class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding

    /**
     * 액티비티가 생성되었을 때 실행되는 코드입니다.
     * 메뉴 액티비티로 이동하는 버튼만 있습니다.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val enterBtn = binding.enterBtn

        enterBtn.setOnClickListener{
            val intent = Intent(this, InOutActivity::class.java)
            startActivity(intent);
        }
    }
}