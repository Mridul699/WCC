package com.example.dreampro

import android.os.CountDownTimer
import android.widget.TextView
import java.util.concurrent.TimeUnit

object MatchCountdownHelper {
    fun bindTimer(textView: TextView, targetTimeMillis: Long, onFinishLock: () -> Unit = {}) {
        (textView.tag as? CountDownTimer)?.cancel()
        val remaining = targetTimeMillis - System.currentTimeMillis()
        if (remaining <= 0L) {
            textView.text = "• LIVE / LOCKED"
            onFinishLock()
            return
        }

        val timer = object : CountDownTimer(remaining, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val hrs = TimeUnit.MILLISECONDS.toHours(millisUntilFinished)
                val mins = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60
                val secs = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
                textView.text = String.format("Starts in %02dh %02dm %02ds", hrs, mins, secs)
            }

            override fun onFinish() {
                textView.text = "• LIVE / LOCKED"
                onFinishLock()
            }
        }.start()
        textView.tag = timer
    }
}
