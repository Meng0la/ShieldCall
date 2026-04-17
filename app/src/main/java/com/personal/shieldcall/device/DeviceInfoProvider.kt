package com.personal.shieldcall.device

import android.annotation.SuppressLint
import android.os.Build
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceInfoProvider @Inject constructor() {
    fun get(): DeviceInfo = DeviceInfo(
        manufacturer = Build.MANUFACTURER.clean(),
        brand = Build.BRAND.clean(),
        model = Build.MODEL.clean(),
        device = Build.DEVICE.clean(),
        product = Build.PRODUCT.clean(),
        marketName = firstSystemProperty(
            "ro.product.marketname",
            "ro.config.marketing_name",
            "ro.product.vendor.marketname"
        ),
        androidVersion = Build.VERSION.RELEASE.clean(),
        sdkInt = Build.VERSION.SDK_INT,
        buildDisplay = Build.DISPLAY.clean(),
        buildId = Build.ID.clean(),
        securityPatch = Build.VERSION.SECURITY_PATCH.clean(),
        supportedAbis = Build.SUPPORTED_ABIS.joinToString(),
        miuiOrHyperOsVersion = firstSystemProperty(
            "ro.mi.os.version.name",
            "ro.miui.ui.version.name",
            "ro.build.version.incremental"
        )
    )

    @SuppressLint("PrivateApi")
    private fun firstSystemProperty(vararg keys: String): String {
        val systemProperties = runCatching { Class.forName("android.os.SystemProperties") }.getOrNull()
        val get = runCatching { systemProperties?.getMethod("get", String::class.java) }.getOrNull()
        for (key in keys) {
            val value = runCatching { get?.invoke(null, key) as? String }.getOrNull()
            if (!value.isNullOrBlank()) return value.clean()
        }
        return "Não disponível"
    }

    private fun String?.clean(): String = this?.takeIf { it.isNotBlank() } ?: "Não disponível"
}
