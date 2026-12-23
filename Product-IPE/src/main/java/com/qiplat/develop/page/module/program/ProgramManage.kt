package com.qiplat.develop.page.module.program

import android.os.Bundle
import android.widget.ListView
import com.qiplat.develop.R
import com.qiplat.develop.page.module.program.adapter.ProgramAdapter
import com.rapid.android.ui.app.RapidBackActivity
import com.rapid.program.impl.manager.ProgramManagerImpl

class ProgramManage: RapidBackActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.initialize(R.layout.activity_program_manage, R.string.title_plugin_manage)
    }

    override fun initViews() {
        val listView = findViewById<ListView>(R.id.plugin_list)
        val programManager =  ProgramManagerImpl.getInstance()
        val adapter =
            ProgramAdapter(
                this,
                programManager.programWrappers
            )
        listView.adapter = adapter
    }
}