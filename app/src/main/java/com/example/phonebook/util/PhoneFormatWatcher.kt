package com.example.phonebook.util

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText

class PhoneFormatWatcher(private val editText: EditText) : TextWatcher {

    private var isFormatting = false

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

    override fun afterTextChanged(s: Editable?) {
        if (isFormatting || s == null) return
        isFormatting = true

        var digits = s.toString().filter { it.isDigit() }
        if (digits.startsWith("7") || digits.startsWith("8")) {
            digits = digits.drop(1)
        }
        digits = digits.take(10)

        val result = StringBuilder("+7")
        if (digits.isNotEmpty()) {
            result.append(" (").append(digits.take(3))
        }
        if (digits.length > 3) {
            result.append(") ").append(digits.substring(3, minOf(6, digits.length)))
        }
        if (digits.length > 6) {
            result.append("-").append(digits.substring(6, minOf(8, digits.length)))
        }
        if (digits.length > 8) {
            result.append("-").append(digits.substring(8))
        }

        s.replace(0, s.length, result.toString())
        editText.setSelection(s.length)
        isFormatting = false
    }
}