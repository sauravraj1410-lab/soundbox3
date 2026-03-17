package com.soundbox.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.soundbox.app.data.LocalHistoryDatabase
import com.soundbox.app.data.PaymentTransactionEntity

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val history: LiveData<List<PaymentTransactionEntity>> =
        LocalHistoryDatabase.getInstance(application).paymentTransactionDao().observeAll()
}
