package com.qiplat.develop.page.module.welcome.adapter

import android.view.View
import androidx.viewpager.widget.ViewPager

class DepthPageTransformer : ViewPager.PageTransformer {
    private val scale = 0.75f;

    @Override
    override fun transformPage(page: View, position: Float) {
        val pageWidth = page.width

        when {
            position < -1 -> {
                page.alpha = 0F
            }
            position <= 0 -> {
                //左页面时使用默认的幻灯片转换
                page.alpha = 1F
                page.translationX = 0F
                page.scaleX = 1F
                page.scaleY = 1F
            }
            position <= 1 -> {
                //右页面
                page.alpha = 1 - position
                page.translationX = pageWidth * -position
                //抵消默认的幻灯片转换
                val scaleFactor = scale.coerceAtLeast(1 - position)
                page.scaleX = scaleFactor
                page.scaleY = scaleFactor
            }
            else -> {
                page.alpha = 0F
            }
        }
    }
}