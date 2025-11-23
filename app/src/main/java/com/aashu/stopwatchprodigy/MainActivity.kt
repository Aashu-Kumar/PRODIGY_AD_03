package com.aashu.stopwatchprodigy

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.Button
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private lateinit var tvTimer: TextView
    private lateinit var btnStart: Button
    private lateinit var btnPause: Button
    private lateinit var btnReset: Button

    private var isRunning = false
    private var startTime = 0L          // when current run started
    private var elapsedTime = 0L        // total time across runs (ms)

    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            val current = SystemClock.elapsedRealtime()
            val total = elapsedTime + (current - startTime)
            updateTimerText(total)
            handler.postDelayed(this, 10)  // update every 10 ms
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvTimer = findViewById(R.id.tvTimer)
        btnStart = findViewById(R.id.btnStart)
        btnPause = findViewById(R.id.btnPause)
        btnReset = findViewById(R.id.btnReset)

        btnStart.setOnClickListener { startTimer() }
        btnPause.setOnClickListener { pauseTimer() }
        btnReset.setOnClickListener { resetTimer() }

    }

    private fun startTimer() {
        if (isRunning) return
        startTime = SystemClock.elapsedRealtime()
        handler.post(updateRunnable)
        isRunning = true
    }

    private fun pauseTimer() {
        if (!isRunning) return
        val now = SystemClock.elapsedRealtime()
        elapsedTime += now - startTime
        handler.removeCallbacks(updateRunnable)
        isRunning = false
    }

    private fun resetTimer() {
        isRunning = false
        handler.removeCallbacks(updateRunnable)
        elapsedTime = 0L
        updateTimerText(0L)
    }

    private fun updateTimerText(ms: Long) {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        val millis = ms % 1000

        val text = String.format("%02d:%02d:%03d", minutes, seconds, millis)
        tvTimer.text = text
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateRunnable)
    }
}