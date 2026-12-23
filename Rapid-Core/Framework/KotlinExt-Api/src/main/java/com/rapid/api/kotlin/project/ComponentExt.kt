package com.rapid.api.kotlin.project

import com.rapid.api.project.Project
import com.rapid.api.project.component.Component
import kotlin.reflect.KClass

fun <T : Component> Project.getComponent(klass: KClass<T>): T? = this.getComponent(klass.java)

fun <T : Component> Project.withComponent(
    klass: KClass<T>,
    block: (component: T) -> Unit
) = this.withComponent(klass.java, block)