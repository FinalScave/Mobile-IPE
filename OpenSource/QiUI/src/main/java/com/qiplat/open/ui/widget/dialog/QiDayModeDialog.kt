package com.qiplat.open.ui.widget.dialog

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.airbnb.lottie.LottieAnimationView
import com.qiplat.open.ui.R
import java.util.*


class QiDayModeDialog : DialogFragment() {

    private var i: Float = 0F
    private lateinit var animationView: LottieAnimationView

    private val begin = 0.5F
    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_dark_mode, container)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        animationView = requireView().findViewById<LottieAnimationView>(R.id.animation_view)
        i = begin
        Timer().schedule(object : TimerTask() {
            override fun run() {
                handler.sendEmptyMessage(0)
                i += 0.005F
                if (i > begin + 0.5) {
                    cancel()
                }
            }
        }, 0, 15)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.DialogFullScreen)
    }

    fun show(manager: FragmentManager, tag: String): QiDayModeDialog {
        super.show(manager, tag)
        return this
    }

    fun dismissWith(delay: Long, runnable: Runnable) {
        val handler = Handler(Looper.getMainLooper())
        val runnable2 = Runnable {
            runnable.run()
            dismiss()
        }
        handler.postDelayed(runnable2, delay)
    }

    private val handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            animationView.progress = i
        }
    }
}