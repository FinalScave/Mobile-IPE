package com.qiplat.develop.page

import androidx.lifecycle.ViewModel
import com.rapid.android.ui.app.RapidActivity
import com.rapid.android.ui.app.RapidBackActivity
import com.rapid.android.ui.app.RapidFragment

inline fun <reified T: ViewModel> RapidFragment.getViewModel(): T {
    return this.getViewModel(T::class.java)
}

inline fun <reified T: ViewModel> RapidActivity.getViewModel(): T {
    return this.getViewModel(T::class.java)
}

inline fun <reified T: ViewModel> RapidBackActivity.getViewModel(): T {
    return this.getViewModel(T::class.java)
}