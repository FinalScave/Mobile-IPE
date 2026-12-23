package com.qiplat.develop.page.module.browser.fragment

interface IBrowser {
    /**
     * 前进
     */
    fun goForward()

    /**
     * 后退
     */
    fun goBackward()


    /**
     * 监听返回
     */
    fun onBack()
}