package com.rapid.api.kotlin.project

import com.rapid.api.project.ProjectManager
import com.rapid.framework.service.Service
import kotlin.reflect.KClass

fun <T: Service> ProjectManager<*>.addService(
    klass: KClass<T>,
    service: T
) = this.addService(klass.java, service)

fun <T: Service> ProjectManager<*>.hasService(klass: KClass<T>) = this.hasService(klass.java)

fun <T: Service> ProjectManager<*>.getService(klass: KClass<T>): T? = this.getService(klass.java)

fun <T: Service> ProjectManager<*>.withService(
    klass: KClass<T>,
    block: (service: T) -> Unit
) = this.withService(klass.java, block)