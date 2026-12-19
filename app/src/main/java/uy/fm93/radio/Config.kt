package uy.fm93.radio

/**
 * Datos de la radio. Es el único archivo que hay que editar para personalizar la app.
 * Los campos de contacto que queden vacíos no se muestran en la app.
 */
object Config {
    const val STATION_NAME = "FM93 Online"
    /** Calidad normal. */
    const val STREAM_URL = "https://a13.asurahosting.com:7370/radio.mp3"
    const val STREAM_KBPS = 192

    /**
     * Calidad reducida para quien escucha con datos móviles («Ahorro de datos» en Más).
     * Si queda vacío, la opción no se muestra.
     */
    const val STREAM_URL_DATA_SAVER = "http://162.244.80.106:11069/"
    const val DATA_SAVER_KBPS = 128

    /** Datos tomados de https://fm93.uy. Número con código de país y sin signos. */
    const val WHATSAPP_NUMBER = "59893972093"
    const val CONTACT_EMAIL = "fmnoventaytres@gmail.com"
    const val WEBSITE_URL = "https://fm93.uy"
    const val INSTAGRAM_URL = "https://www.instagram.com/fm93.uy/"

    /** Obligatoria para publicar en Google Play (ver privacidad.html y GUIA_PUBLICACION.md). */
    const val PRIVACY_POLICY_URL = ""

    /** Se usa al compartir la app. Usa el applicationId de la app publicada. */
    const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.fm93.radio"
}
