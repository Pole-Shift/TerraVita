package net.ki4kao.terravita

/** A selectable data source for the home-screen widget. */
enum class FeedType { IMAGE, TEXT }

data class Feed(
    val id: String,
    val label: String,
    val type: FeedType,
    val url: String
)

object Feeds {
    // Native HTTP has no CORS restriction, so these hit the sources directly.
    val ALL: List<Feed> = listOf(
        // ---- image charts / imagery ----
        Feed("xray_img", "GOES X-ray Flux", FeedType.IMAGE,
            "https://services.swpc.noaa.gov/images/goes-xray-flux.gif"),
        Feed("kp_img", "Planetary K-index", FeedType.IMAGE,
            "https://services.swpc.noaa.gov/images/planetary-k-index.gif"),
        Feed("sdo131", "SDO AIA 131", FeedType.IMAGE,
            "https://sdo.gsfc.nasa.gov/assets/img/latest/latest_512_0131.jpg"),
        Feed("sdo193", "SDO AIA 193", FeedType.IMAGE,
            "https://sdo.gsfc.nasa.gov/assets/img/latest/latest_512_0193.jpg"),
        Feed("lasco_c2", "LASCO C2", FeedType.IMAGE,
            "https://soho.nascom.nasa.gov/data/realtime/c2/512/latest.jpg"),
        Feed("aurora_n", "Aurora Forecast N", FeedType.IMAGE,
            "https://services.swpc.noaa.gov/images/animations/ovation/north/latest.jpg"),
        Feed("swx_overview", "Space Wx Overview", FeedType.IMAGE,
            "https://services.swpc.noaa.gov/images/swx-overview-large.gif"),
        // ---- text values ----
        Feed("kp", "Planetary K-index", FeedType.TEXT,
            "https://services.swpc.noaa.gov/products/noaa-planetary-k-index.json"),
        Feed("wind_speed", "Solar Wind Speed", FeedType.TEXT,
            "https://services.swpc.noaa.gov/products/solar-wind/plasma-1-day.json"),
        Feed("imf_bz", "IMF Bz", FeedType.TEXT,
            "https://services.swpc.noaa.gov/products/solar-wind/mag-1-day.json"),
        Feed("xray_class", "X-ray Flux Class", FeedType.TEXT,
            "https://services.swpc.noaa.gov/json/goes/primary/xray-flares-latest.json"),
        Feed("quake", "Latest M4.5+ Quake", FeedType.TEXT,
            "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/4.5_day.geojson")
    )

    val DEFAULT_ID = "xray_img"

    fun byId(id: String?): Feed = ALL.firstOrNull { it.id == id } ?: ALL.first { it.id == DEFAULT_ID }
}
