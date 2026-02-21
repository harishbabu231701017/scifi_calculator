package com.example.scificalc

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private var lastNumeric: Boolean = false
    private var stateError: Boolean = false
    private var lastDot: Boolean = false

    private var operand1: Double = 0.0
    private var pendingOperation: String = ""
    private var isNewOp: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvDisplay = findViewById(R.id.tvDisplay)

        setNumberListeners()
        setOperatorListeners()
        setScientificListeners()

        findViewById<Button>(R.id.btnC).setOnClickListener {
            tvDisplay.text = "0"
            lastNumeric = false
            stateError = false
            lastDot = false
            operand1 = 0.0
            pendingOperation = ""
            isNewOp = true
        }

        findViewById<Button>(R.id.btnEquals).setOnClickListener {
            onEqual()
        }
    }

    private fun setNumberListeners() {
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        val listener = android.view.View.OnClickListener { v ->
            if (stateError) {
                tvDisplay.text = (v as Button).text
                stateError = false
            } else {
                if (isNewOp || tvDisplay.text == "0") {
                    tvDisplay.text = (v as Button).text
                } else {
                    tvDisplay.append((v as Button).text)
                }
            }
            lastNumeric = true
            isNewOp = false
        }

        for (id in numberButtons) {
            findViewById<Button>(id).setOnClickListener(listener)
        }

        findViewById<Button>(R.id.btnDot).setOnClickListener {
            if (lastNumeric && !stateError && !lastDot) {
                tvDisplay.append(".")
                lastNumeric = false
                lastDot = true
            } else if (isNewOp || stateError) {
                tvDisplay.text = "0."
                lastNumeric = false
                lastDot = true
                stateError = false
                isNewOp = false
            }
        }
    }

    private fun setOperatorListeners() {
        val operators = mapOf(
            R.id.btnPlus to "+",
            R.id.btnMinus to "-",
            R.id.btnMul to "×",
            R.id.btnDiv to "÷"
        )

        val listener = android.view.View.OnClickListener { v ->
            if (lastNumeric && !stateError) {
                if (pendingOperation.isNotEmpty()) {
                    onEqual()
                }
                operand1 = tvDisplay.text.toString().toDouble()
                pendingOperation = operators[v.id]!!
                isNewOp = true
                lastNumeric = false
                lastDot = false
            }
        }

        for (id in operators.keys) {
            findViewById<Button>(id).setOnClickListener(listener)
        }
    }

    private fun setScientificListeners() {
        val scientificOps = mapOf(
            R.id.btnSin to "SIN",
            R.id.btnCos to "COS",
            R.id.btnTan to "TAN",
            R.id.btnLog to "LOG",
            R.id.btnSqrt to "√"
        )

        val listener = android.view.View.OnClickListener { v ->
            if (!stateError) {
                val value = tvDisplay.text.toString().toDouble()
                val result = when (v.id) {
                    R.id.btnSin -> sin(Math.toRadians(value))
                    R.id.btnCos -> cos(Math.toRadians(value))
                    R.id.btnTan -> tan(Math.toRadians(value))
                    R.id.btnLog -> if (value > 0) log10(value) else Double.NaN
                    R.id.btnSqrt -> if (value >= 0) sqrt(value) else Double.NaN
                    else -> 0.0
                }

                if (result.isNaN()) {
                    tvDisplay.text = "Error"
                    stateError = true
                    lastNumeric = false
                } else {
                    tvDisplay.text = formatResult(result)
                    isNewOp = true
                    lastNumeric = true
                }
            }
        }

        for (id in scientificOps.keys) {
            findViewById<Button>(id).setOnClickListener(listener)
        }
    }

    private fun onEqual() {
        if (lastNumeric && !stateError && pendingOperation.isNotEmpty()) {
            val operand2 = tvDisplay.text.toString().toDouble()
            val result = when (pendingOperation) {
                "+" -> operand1 + operand2
                "-" -> operand1 - operand2
                "×" -> operand1 * operand2
                "÷" -> if (operand2 != 0.0) operand1 / operand2 else Double.NaN
                else -> 0.0
            }

            if (result.isNaN()) {
                tvDisplay.text = "Error"
                stateError = true
                lastNumeric = false
            } else {
                tvDisplay.text = formatResult(result)
                operand1 = result
                pendingOperation = ""
                isNewOp = true
                lastNumeric = true
            }
            lastDot = false
        }
    }

    private fun formatResult(result: Double): String {
        return if (result == result.toLong().toDouble()) {
            result.toLong().toString()
        } else {
            // Keep a reasonable number of decimal places
            String.format("%.8g", result).replace(Regex("0+$"), "").replace(Regex("\\.$"), "")
        }
    }
}
