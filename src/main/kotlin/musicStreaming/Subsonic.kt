package musicStreaming

import dev.zt64.subsonic.api.model.AlbumListType
import dev.zt64.subsonic.client.SubsonicAuth
import dev.zt64.subsonic.client.SubsonicClient
import io.ktor.client.engine.cio.CIO

import java.security.cert.X509Certificate
import javax.net.ssl.X509TrustManager

class Subsonic {
    init {
        check(
            System.getenv("PI_PAPER_SUBSONIC_URL") != null ||
                    System.getenv("PI_PAPER_SUBSONIC_USER") != null ||
                    System.getenv("PI_PAPER_SUBSONIC_PSWD") != null
        ) {
            "Invalid environment configuration: "
        }
    }

    private val client = SubsonicClient(
        baseUrl = "https://nd.nas.home",
        auth = SubsonicAuth.Token(
            username = System.getenv("PI_PAPER_SUBSONIC_USER"),
            password = System.getenv("PI_PAPER_SUBSONIC_PSWD"),
        ),
        client = "pi-paper",
        engine = CIO.create {
            https {
                // trust all certs, because I have self-signed certs
                trustManager = object: X509TrustManager {
                    override fun checkClientTrusted(p0: Array<out X509Certificate>?, p1: String?) { }

                    override fun checkServerTrusted(p0: Array<out X509Certificate>?, p1: String?) { }

                    override fun getAcceptedIssuers(): Array<X509Certificate>? = null
                }
                // source: https://stackoverflow.com/questions/66490928/how-can-i-disable-ktor-client-ssl-verification
            }
        }
    )

    /**
     * @see SubsonicClient.ping
     * */
    suspend fun ping() = client.ping()

    /**
     * @see SubsonicClient.getRandomSongs
     * */
    suspend fun getRandomSongs(size: Int, genre: String? = null, fromYear: Int? = null, toYear: Int? = null)
        = client.getRandomSongs(size, genre, fromYear, toYear)

    /**
     * @see SubsonicClient.getAlbumsID3
     */
    suspend fun getAlbumsID3(type: AlbumListType, size: Int, offset: Int) = client.getAlbumsID3(type, size, offset)

    /**
     * @see SubsonicClient.getCoverArt
     * */
    suspend fun getCoverArt(id: String, size: String? = null) = client.getCoverArt(id, size)

    /**
     * @see SubsonicClient.getStreamUrl
     * */
    fun getStreamUrl(
        id: String,
        maxBitRate: Int = 0,
        format: String? = null,
        timeOffset: Int? = null,
        estimateContentLength: Boolean = false
    ) = client.getStreamUrl(
        id, maxBitRate, format, timeOffset, estimateContentLength
    )

}