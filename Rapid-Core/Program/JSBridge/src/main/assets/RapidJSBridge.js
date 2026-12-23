var Platform = com.rapid.api.Platform
var Unit = com.rapid.api.Unit
var Key = com.rapid.framework.data.Key
var DataKeys = com.rapid.api.framework.DataKeys
var ServiceKeys = com.rapid.api.framework.ServiceKeys
var EventKeys = com.rapid.api.framework.EventKeys

function withData(key, callback) {
    callback(Platform.getData(key))
}

function withService(key, callback) {
    callback(Platform.getService(key))
}

function getData(key) {
    return Platform.getData(key)
}

function getService(key) {
    return Platform.getService(key)
}

function getActivity() {
    return Platform.getActivity()
}

function getContext() {
    return Platform.getApplicationContext()
}