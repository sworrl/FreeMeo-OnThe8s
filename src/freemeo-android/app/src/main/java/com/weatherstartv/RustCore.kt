package com.weatherstartv

object RustCore {
    init {
        System.loadLibrary("freemeo_ffi")
    }

    external fun nativeStart(
        assetsDir: String,
        dataDir: String,
        photosDir: String,
        bind: String,
        apiPort: Int,
        displayPort: Int,
    ): Int

    external fun nativeStop(): Int

    external fun nativeVersion(): String
}
