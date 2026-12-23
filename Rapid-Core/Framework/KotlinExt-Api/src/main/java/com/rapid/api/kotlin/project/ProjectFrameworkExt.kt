package com.rapid.api.kotlin.project

import com.rapid.api.framework.project.ProjectFramework
import com.rapid.framework.service.Service
import kotlin.reflect.KClass

fun <T: Service> ProjectFramework.withService(
    identifier: String,
    klass: KClass<T>,
    block: (service: T) -> Unit
) = this.withService(identifier, klass.java, block)