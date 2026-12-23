package com.qiplat.develop.page.module.search

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.core.widget.addTextChangedListener
import com.rapid.api.framework.common.CommonServiceKeys
import com.rapid.api.framework.common.interaction.SearchableItem
import com.qiplat.develop.R
import com.rapid.android.ui.app.RapidBackActivity
import com.qiplat.open.ui.module.list.QiRecyclerView
import com.qiplat.open.ui.module.progress.QiProgressBar
import com.qiplat.open.ui.module.text.QiEditText
import com.rapid.api.kotlin.runSafeUI
import com.qiplat.develop.page.module.search.adapter.SearchObjectAdapter
import com.rapid.api.Platform


class Search : RapidBackActivity() {

    private lateinit var searchInput: QiEditText
    private lateinit var progressBar: QiProgressBar
    private lateinit var resultView: QiRecyclerView
    private lateinit var adapter: SearchObjectAdapter
    private var searchResult = ArrayList<SearchableItem>()

    @SuppressLint("NonConstantResourceId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.initialize(R.layout.activity_search, R.string.title_search)
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun initViews() {
        this.searchInput = findViewById(R.id.search_input)
        this.progressBar = findViewById(R.id.search_progress)
        this.resultView = findViewById(R.id.search_result_list)

        searchInput.requestFocus()
        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
        )
        //监听输入变化
        searchInput.addTextChangedListener {
            searchResult.clear()
            adapter.notifyDataSetChanged()
            val text = it.toString()
            search(text)
        }
        //设置适配器
        this.adapter = SearchObjectAdapter(R.layout.item_search_object, searchResult)
        adapter.animationEnable = true
        resultView.adapter = adapter
        // 一进来就进行空搜索
        search("")
    }

    private fun search(text: String) {
        progressBar.visibility = View.VISIBLE
        resultView.visibility = View.GONE
        // 使用搜索引擎进行搜索
        val searchProvider = Platform.getService(CommonServiceKeys.SEARCH)
        searchProvider.search(text) { item ->
            runSafeUI(this@Search) {
                adapter.addData(item)
            }
        }
        // 更新UI
        progressBar.visibility = View.GONE
        resultView.visibility = View.VISIBLE
    }
}