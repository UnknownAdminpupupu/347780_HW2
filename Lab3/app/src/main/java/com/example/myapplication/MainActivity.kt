package com.example.myapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
// 導入需要的 View 元件
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    // (優化 A) 使用 Enum Class 取代魔術數字 (0, 1, 2)
    // 將相關邏輯 (顯示名稱、勝利判斷) 封裝在 Enum 中
    enum class Mora(val value: Int, val displayName: String) {
        SCISSOR(0, "剪刀"),
        STONE(1, "石頭"),
        PAPER(2, "布");

        /**
         * 判斷 'this' (我方) 是否贏過 'other' (對方)
         * 贏的邏輯: (myMora - 1 + 3) % 3 == targetMora
         */
        fun beats(other: Mora): Boolean {
            return (this.value - 1 + 3) % 3 == other.value
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() //

        // 這裡使用的是 Lab 2 的介面檔案
        setContentView(R.layout.activity_main)

        // 使用你提供的範本中的 Insets 設定
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // (優化 B) 回退到使用 findViewById
        // Step1 定義元件變數
        val edName = findViewById<EditText>(R.id.edName)
        val tvText = findViewById<TextView>(R.id.tvText)
        val radioGroup = findViewById<RadioGroup>(R.id.radioGroup)
        val btnMora = findViewById<Button>(R.id.btnMora)
        val tvName = findViewById<TextView>(R.id.tvName)
        val tvWinner = findViewById<TextView>(R.id.tvWinner)
        val tvMyMora = findViewById<TextView>(R.id.tvMyMora)
        val tvTargetMora = findViewById<TextView>(R.id.tvTargetMora)

        // Step2 設定 btnMora 的點擊事件
        btnMora.setOnClickListener {
            // Step4 從 edName 取得玩家姓名 (優化: 加入 .trim() 去除空白)
            val playerName = edName.text.toString().trim()

            // Step3 如果 edName 為空，則顯示提示文字
            if (playerName.isEmpty()) {
                tvText.text = "請輸入玩家姓名"
                return@setOnClickListener
            }

            // Step5 使用 Enum.values().random() 隨機選取電腦出拳
            val targetMora = Mora.values().random()

            // Step6 透過 when 判斷選取的是哪個 RadioButton ID，並回傳對應的 Enum
            val myMora = when (radioGroup.checkedRadioButtonId) {
                R.id.btnScissor -> Mora.SCISSOR //
                R.id.btnStone -> Mora.STONE //
                else -> Mora.PAPER //
            }

            // Step8 設定玩家姓名、我方出拳、電腦出拳的文字
            // (優化 C: 直接使用 .displayName)
            tvName.text = "名字\n$playerName"
            tvMyMora.text = "我方出拳\n${myMora.displayName}"
            tvTargetMora.text = "電腦出拳\n${targetMora.displayName}"

            // Step9 判斷玩家和電腦誰獲勝
            // (優化 D: 簡化輸贏判斷)
            when {
                myMora == targetMora -> {
                    tvWinner.text = "勝利者\n平手"
                    tvText.text = "平局，請再試一次！"
                }
                // 使用 Enum 中定義的 beats 函式
                myMora.beats(targetMora) -> {
                    tvWinner.text = "勝利者\n$playerName"
                    tvText.text = "恭喜你獲勝了！！！"
                }
                else -> { // 電腦贏
                    tvWinner.text = "勝利者\n電腦"
                    tvText.text = "可惜，電腦獲勝了！"
                }
            }
        }
    }
}