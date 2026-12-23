package com.qiplat.develop.page.module.welcome.adapter

import android.view.View
import android.view.ViewGroup
import androidx.viewpager.widget.PagerAdapter

class WelcomePageAdapter(private val viewArray: ArrayList<View>) : PagerAdapter() {
    override fun getCount(): Int {
        return viewArray.size
    }

    // 实例化每一个布局
    override fun instantiateItem(container: ViewGroup, position: Int): Any {
        val v = viewArray[position]
        container.addView(v)
        return v
    }

    // 删除选项卡
    override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
        container.removeView(viewArray[position])
    }

    // 判断当前视图V是否为返回的对象
    override fun isViewFromObject(view: View, `object`: Any): Boolean {
        return view === `object`
    }
}