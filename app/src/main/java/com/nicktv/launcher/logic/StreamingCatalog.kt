package com.nicktv.launcher.logic

data class StreamingService(val label: String, val tvPackage: String, val alternative: String? = null) {
    fun installedPackage(packages: Set<String>): String? =
        tvPackage.takeIf { it in packages } ?: alternative?.takeIf { it in packages }
}

/** Atalhos para os apps de TV na Google Play. Não inclui nem baixa APKs. */
object StreamingCatalog {
    const val PLAY_STORE = "com.android.vending"
    const val CHROME = "com.android.chrome"
    const val YOUTUBE_TV = "com.google.android.youtube.tv"
    const val YOUTUBE_WEB = "https://www.youtube.com"
    fun usesWeb(service: StreamingService, preferWeb: Boolean): Boolean =
        preferWeb && service.tvPackage == YOUTUBE_TV
    val services = listOf(
        StreamingService("Netflix", "com.netflix.ninja", "com.netflix.mediaclient"),
        StreamingService("Prime Video", "com.amazon.amazonvideo.livingroom"),
        StreamingService("Disney+", "com.disney.disneyplus"),
        StreamingService("Globoplay", "com.globo.globotv"),
        StreamingService("Apple TV", "com.apple.atve.androidtv.appletv"),
        StreamingService("YouTube", YOUTUBE_TV, "com.google.android.youtube"),
    )
    val packages = services.flatMap { listOfNotNull(it.tvPackage, it.alternative) }.toSet()

    /** Filtra a apresentação, não representa verificação criptográfica do instalador. */
    fun showExtra(pkg: String, installer: String?, homePackages: Set<String>): Boolean =
        pkg !in packages && pkg != PLAY_STORE && pkg !in homePackages &&
            !pkg.startsWith("com.nicktv.launcher") && pkg != "com.tvlauncher" &&
            pkg != "com.xbs.tourobox" && installer == PLAY_STORE
}
