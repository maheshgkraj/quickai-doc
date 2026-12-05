package com.maheshgkraj.quickaidock

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class ProcessTextActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val incomingText = when (intent?.action) {
            Intent.ACTION_PROCESS_TEXT -> {
                intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString().orEmpty()
            }
            Intent.ACTION_SEND -> {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty().trim()
                val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty().trim()
                if (subject.isNotEmpty() && sharedText.isNotEmpty() && !sharedText.contains(subject)) {
                    "$subject\n$sharedText"
                } else {
                    sharedText.ifEmpty { subject }
                }
            }
            else -> ""
        }

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            putExtra("initial_text", incomingText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(launchIntent)
        finish()
    }
}