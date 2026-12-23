package com.qiplat.develop.page.module.welcome


import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.viewpager.widget.ViewPager
import com.airbnb.lottie.LottieAnimationView
import com.qiplat.develop.R
import com.rapid.android.ui.app.SimpleActivity
import com.qiplat.develop.page.module.splash.Splash
import com.qiplat.develop.page.module.welcome.adapter.DepthPageTransformer
import com.qiplat.develop.page.module.welcome.adapter.WelcomePageAdapter
import com.rapid.util.android.StatusBarUtils
import com.rapid.api.ext.app.PageNames
import java.util.*


class Welcome : SimpleActivity(), ViewPager.OnPageChangeListener {
    private lateinit var startTv: AppCompatTextView
    private lateinit var skip: AppCompatTextView
    private lateinit var titleView: AppCompatTextView
    private lateinit var tips: AppCompatTextView
    private lateinit var introView: AppCompatTextView

    private val animationTimes = floatArrayOf(0f, 0.20f, 0.40f, 0.60f, 0.80f, 1f, 1f)

    private var views = ArrayList<View>()

    private lateinit var textViews: Array<TextView>
    private lateinit var animationView: LottieAnimationView
    private lateinit var animationView2: LottieAnimationView
    private var currentIndex = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)
        StatusBarUtils.setTranslucentStatus(this)
        initViews()
        initPoint()
    }

    private fun initViews() {
        startTv = findViewById(R.id.start)
        skip = findViewById(R.id.skip)
        introView = findViewById(R.id.welcome_intro)
        titleView = findViewById(R.id.welcome_title)
        tips = findViewById(R.id.welcome_tips)
        startTv.setOnClickListener { finishWelcome() }
        skip.setOnClickListener { finishWelcome() }
        animationView = findViewById(R.id.wel_animation_view)
        animationView2 = findViewById(R.id.wel_animation_view2)
        val viewPager: ViewPager = findViewById(R.id.welcome_viewpager)
        val page1 = View.inflate(this, R.layout.fragment_welcome_page_one, null)
        val page2 = View.inflate(this, R.layout.fragment_welcome_page_two, null)
        val page3 = View.inflate(this, R.layout.fragment_welcome_page_three, null)
        val page4 = View.inflate(this, R.layout.fragment_welcome_page_four, null)
        val page5 = View.inflate(this, R.layout.fragment_welcome_page_five, null)
        views.add(page1)
        views.add(page2)
        views.add(page3)
        views.add(page4)
        views.add(page5)
        viewPager.addOnPageChangeListener(this)
        viewPager.adapter = WelcomePageAdapter(views)
        viewPager.setPageTransformer(true, DepthPageTransformer())
    }


    /**
     *  初始化进度点
     */
    private fun initPoint() {
        val pointer = findViewById<LinearLayoutCompat>(R.id.point_layout)
        textViews = Array(views.size) { TextView(this) }
        for (i in textViews.indices) {
            val textView = TextView(this)
            val param: LinearLayout.LayoutParams = LinearLayout.LayoutParams(20, 20)
            textView.layoutParams = param
            pointer.addView(textView)
            textViews[i] = textView
        }
        textViews[0].setBackgroundResource(R.drawable.bac_welcome_dot_t)
        currentIndex = 0
    }

    /**
     * 结束该页面
     */
    private fun finishWelcome() {
        val myIntent = Intent(this@Welcome, Splash::class.java)
        startActivity(myIntent)
        overridePendingTransition(R.anim.window_fade_in, R.anim.window_fade_out)
        finish()
    }

    private fun setTitleIntroduce(titleResId: Int, introResId: Int) {
        titleView.setText(titleResId)
        introView.setText(introResId)
    }

    /**
     * 选中当前进度
     */
    private fun setCurrentPoint(position: Int) {
        if (currentIndex < 0 || currentIndex == position || currentIndex > views.size - 1) {
            return
        }
        textViews[currentIndex].setBackgroundResource(R.drawable.bac_welcome_dot_f)
        textViews[position].setBackgroundResource(R.drawable.bac_welcome_dot_t)
        currentIndex = position
    }


    /**
     * 动画运行与ViewPager联动
     *
     * @param position       ViewPager当前页
     * @param positionOffset ViewPager下一页
     */
    private fun setAnimationProgress(position: Int, positionOffset: Float) {
        val startProgress: Float = animationTimes[position]
        val endProgress: Float = animationTimes[position + 1]
        animationView.progress = progress(startProgress, endProgress, positionOffset)
        animationView2.progress = progress(startProgress, endProgress, positionOffset)
    }

    /**
     * 可以用于物体到达另外一个目标物体之间进行平滑过渡运动效果
     *
     * @param start 开始位置
     * @param end   结束位置
     * @param t     [0,1]
     */
    private fun progress(start: Float, end: Float, t: Float): Float {
        return start + t * (end - start)
    }


    /**
     * 重写的ViewPager监听
     */
    override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
        setAnimationProgress(position, positionOffset)
    }

    override fun onPageSelected(position: Int) {
        setCurrentPoint(position)
        when (position) {
            0 -> setTitleIntroduce(R.string.start_title_ui, R.string.start_intro_ui)
            1 -> setTitleIntroduce(R.string.start_title_core, R.string.start_intro_core)
            2 -> setTitleIntroduce(R.string.start_title_perfomance, R.string.start_intro_perfomance)
            3 -> setTitleIntroduce(R.string.start_title_community, R.string.start_intro_community)
            4 -> setTitleIntroduce(R.string.start_title_platform, R.string.start_intro_platform)
        }
        tips.visibility = if (position > 0) View.INVISIBLE else View.VISIBLE
        skip.visibility =
            if (position > 0 && position != views.size - 1) View.VISIBLE else View.INVISIBLE
        startTv.visibility =
            if (position != views.size - 1) View.INVISIBLE else View.VISIBLE
    }

    override fun onPageScrollStateChanged(state: Int) {}

}