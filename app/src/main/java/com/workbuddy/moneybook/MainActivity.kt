package com.workbuddy.moneybook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.workbuddy.moneybook.ui.LedgerViewModel
import com.workbuddy.moneybook.ui.MoneyBookApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: LedgerViewModel = viewModel()
            MoneyBookApp(vm)
        }
    }
}