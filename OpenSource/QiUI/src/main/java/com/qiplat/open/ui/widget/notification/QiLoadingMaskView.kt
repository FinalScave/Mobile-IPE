package com.qiplat.open.ui.widget.notification

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.annotation.StringRes
import androidx.core.graphics.alpha
import androidx.core.graphics.blue
import androidx.core.graphics.green
import androidx.core.graphics.red
import androidx.core.view.setPadding
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.progress.QiProgressBar
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.util.DensityUtils

open class QiLoadingMaskView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): QiLinearLayout(context, attrs, defStyleAttr) {

    init {
        initView(attrs, defStyleAttr)
    }

    /**
     * 加载状态
     */
    enum class LoadState {
        LOADING, FINISHED
    }

    /**
     * 点击取消按钮的回调接口
     */
    @FunctionalInterface
    interface OnCancelListener {
        fun onCancel(view: View)
    }

    /**
     * 加载蒙版对外接口
     */
    interface OnLoadStateListener {
        fun onLoading()
        fun onFinished()
        fun onUpdateMessage(message: CharSequence?)
    }

    private var textColor: Int = Color.BLACK
    private var maskColor: Int = Color.parseColor("#00FFFFFF")
    //背景颜色
    private var backgroundColor: Int = Color.parseColor("#00FFFFFF")

    // 加载条
    private lateinit var circleProgress: QiProgressBar

    // 消息框
    private lateinit var messageText: QiTextView

    // 取消框
    private lateinit var cancelButton: QiButton

    // 加载状态
    private var loadState: LoadState = LoadState.LOADING

    // 动画时长
    private var duration: Long = 1500

    // 动画
    private var animator: ValueAnimator? = null
    private var animatorSet: AnimatorSet? = null

    // 取消回调
    private var onCancelListener: OnCancelListener? = null

    private fun initView(attrs: AttributeSet?, defStyleAttr: Int) {
        val typedArray = context.obtainStyledAttributes(
            attrs,
            R.styleable.QiLoadingMaskView,
            defStyleAttr,
            R.style.QiUI_LoadingMaskViewDefault
        )

        this.loadState = when (typedArray.getInt(R.styleable.QiLoadingMaskView_loadState, 0)) {
            1 -> LoadState.FINISHED
            else -> LoadState.LOADING
        }
        this.duration = typedArray.getInt(R.styleable.QiLoadingMaskView_loadDuration, 1500).toLong()
        this.maskColor = typedArray.getColor(R.styleable.QiLoadingMaskView_maskColor, Color.parseColor("#00FFFFFF"))
        this.textColor = typedArray.getColor(R.styleable.QiLoadingMaskView_messageColor, Color.BLACK)

        orientation = VERTICAL
        gravity = Gravity.CENTER
        setPadding(DensityUtils.dipToPx(context, 16f))

        val defAlpha = when (loadState) {
            LoadState.LOADING -> 1f
            LoadState.FINISHED -> 0f
        }

        circleProgress = QiProgressBar(context).apply {
            layoutParams = LayoutParams(
                DensityUtils.dipToPx(context, 56f),
                DensityUtils.dipToPx(context, 56f)
            ).apply {
                setMargins(0, 0, 0, DensityUtils.dipToPx(context, 12f))
            }
            isIndeterminate = true
            alpha = defAlpha
            this@QiLoadingMaskView.addView(this)
        }

        messageText = QiTextView(context).apply {
            layoutParams = LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, DensityUtils.dipToPx(context, 12f))
            }

            setTextColor(textColor)
            text = typedArray.getText(R.styleable.QiLoadingMaskView_message)
            alpha = defAlpha
            this@QiLoadingMaskView.addView(this)
        }

        cancelButton = QiButton(context).apply {
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)

            text = typedArray.getText(R.styleable.QiLoadingMaskView_buttonText)
            setOnClickListener {
                onCancelListener?.onCancel(it)
                finish()
            }
            alpha = defAlpha
            this@QiLoadingMaskView.addView(this)
        }
        typedArray.recycle()
    }

    /**
     * 更新背景颜色
     */
    private fun ValueAnimator.updateBackground() {
        val color = this.animatedValue as Int
        this@QiLoadingMaskView.backgroundColor = color
        this@QiLoadingMaskView.setBackgroundColor(color)
        val alpha = color.alpha
        showChildren(alpha)
    }

    private var tempAlpha: Int = 0
    private fun showChildren(alpha: Int) {
        val offsetAlpha = alpha - tempAlpha
        if (offsetAlpha > 0 && alpha > 30 && animatorSet == null) {
            // 显示动画集合
            val cpa = ObjectAnimator.ofFloat(circleProgress, "alpha", circleProgress.alpha, 1f)
            cpa.duration = 400

            val mta = ObjectAnimator.ofFloat(messageText, "alpha", messageText.alpha, 1f)
            mta.duration = 400

            val cba = ObjectAnimator.ofFloat(cancelButton, "alpha", cancelButton.alpha, 1f)
            cba.duration = 400
            cba.startDelay = 300
            cba.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    animatorSet = null
                }
            })

            animatorSet = AnimatorSet()
            animatorSet?.playTogether(cpa, mta, cba)
            animatorSet?.start()
        } else if (offsetAlpha < 0 && alpha < 100 && animatorSet == null) {
            // 隐藏动画集合
            val cpa = ObjectAnimator.ofFloat(circleProgress, "alpha", circleProgress.alpha, 0f)
            cpa.duration = 400

            val mta = ObjectAnimator.ofFloat(messageText, "alpha", messageText.alpha, 0f)
            mta.duration = 400

            val cba = ObjectAnimator.ofFloat(cancelButton, "alpha", cancelButton.alpha, 0f)
            cba.duration = 400
            cba.startDelay = 200
            cba.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    animatorSet = null
                }
            })

            animatorSet = AnimatorSet()
            animatorSet?.playTogether(cpa, mta, cba)
            animatorSet?.start()
        }
        tempAlpha = alpha
    }

    fun start() {
        //重置动画
        animator?.cancel()
        animator = null
        // 开始加载的线性动画
        animator = ObjectAnimator.ofArgb(backgroundColor, Color.argb(230, maskColor.red, maskColor.green, maskColor.blue))
        animator?.duration = duration
        animator?.interpolator = LinearInterpolator()
        animator?.addUpdateListener {
            it.updateBackground()
        }
        animator?.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                animator = null
            }
        })
        animator?.start()
    }

    fun finish() {
        //重置动画
        animator?.cancel()
        animator = null
        // 开始结束动画
        animator = ObjectAnimator.ofArgb(backgroundColor, Color.argb(0, maskColor.red, maskColor.green, maskColor.blue))
        animator?.duration = duration
        animator?.interpolator = LinearInterpolator()
        animator?.addUpdateListener {
            it.updateBackground()
        }
        animator?.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator, isReverse: Boolean) {
                super.onAnimationEnd(animation, isReverse)
                loadState = LoadState.FINISHED
                animator = null
            }
        })
        animator?.start()
    }

    fun setOnCancelListener(onCancelListener: OnCancelListener) {
        this.onCancelListener = onCancelListener
    }

    fun setMessage(message: CharSequence?) {
        this.messageText.text = message
    }

    fun setMessage(@StringRes msgId: Int) {
        this.messageText.setText(msgId)
    }

    fun setButtonText(text: CharSequence?) {
        this.cancelButton.text = text
    }

    fun setButtonText(@StringRes resId: Int) {
        this.cancelButton.setText(resId)
    }

    fun setLoadDuration(duration: Long) {
        this.duration = duration
    }

    /**
     * 如果处于加载状态就不向下分发事件
     */
    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        return this.loadState == LoadState.LOADING
    }
}