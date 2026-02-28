package com.example.multibankgroupinterviewproject

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import dagger.hilt.android.testing.HiltTestApplication

class HiltTestRunner : AndroidJUnitRunner() {
    override fun newApplication(
        cl: ClassLoader?,
        className: String?,
        context: Context?
    ): Application {
        // This swaps your real MainApplication for the Hilt one during tests
        return super.newApplication(cl, HiltTestApplication::class.java.name, context)
    }
}