package com.personal.shieldcall.device

data class DeviceInfo(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val device: String,
    val product: String,
    val marketName: String,
    val androidVersion: String,
    val sdkInt: Int,
    val buildDisplay: String,
    val buildId: String,
    val securityPatch: String,
    val supportedAbis: String,
    val miuiOrHyperOsVersion: String
)
