package com.example.data.remote

import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url
import java.io.File
import java.util.concurrent.TimeUnit

interface EspnApiService {

    @GET("apis/site/v2/sports/{sport}/{league}/scoreboard")
    suspend fun getScoreboard(
        @Path("sport") sport: String,
        @Path("league") league: String,
        @Query("dates") dates: String? = null,
        @Query("limit") limit: Int? = null,
        @Header("Cache-Control") cacheControl: String? = null
    ): ResponseBody

    @GET("apis/site/v2/sports/{sport}/{league}/summary")
    suspend fun getMatchSummary(
        @Path("sport") sport: String,
        @Path("league") league: String,
        @Query("event") eventId: String,
        @Header("Cache-Control") cacheControl: String? = null
    ): ResponseBody

    @GET("apis/v2/sports/{sport}/{league}/standings")
    suspend fun getStandings(
        @Path("sport") sport: String,
        @Path("league") league: String,
        @Header("Cache-Control") cacheControl: String? = null
    ): ResponseBody

    @GET("apis/site/v2/sports/{sport}/{league}/news")
    suspend fun getNews(
        @Path("sport") sport: String,
        @Path("league") league: String,
        @Query("limit") limit: Int = 18,
        @Header("Cache-Control") cacheControl: String? = null
    ): ResponseBody

    @GET("apis/site/v2/sports/{sport}/{league}/teams")
    suspend fun getTeams(
        @Path("sport") sport: String,
        @Path("league") league: String,
        @Query("limit") limit: Int = 200
    ): ResponseBody

    @GET("apis/site/v2/sports/{sport}/{league}/teams/{teamId}/schedule")
    suspend fun getTeamSchedule(
        @Path("sport") sport: String,
        @Path("league") league: String,
        @Path("teamId") teamId: String
    ): ResponseBody

    @GET("apis/site/v2/sports/{sport}/{league}/teams/{teamId}")
    suspend fun getTeamRoster(
        @Path("sport") sport: String,
        @Path("league") league: String,
        @Path("teamId") teamId: String,
        @Query("enable") enable: String = "roster"
    ): ResponseBody

    @GET("apis/site/v2/sports/{sport}/{league}/teams/{teamId}/injuries")
    suspend fun getTeamInjuries(
        @Path("sport") sport: String,
        @Path("league") league: String,
        @Path("teamId") teamId: String
    ): ResponseBody

    @GET("apis/site/v2/sports/{sport}/{league}/leaders")
    suspend fun getLeagueLeaders(
        @Path("sport") sport: String,
        @Path("league") league: String
    ): ResponseBody

    @GET("apis/site/v2/sports/{sport}/{league}/rankings")
    suspend fun getLeagueRankings(
        @Path("sport") sport: String,
        @Path("league") league: String
    ): ResponseBody

    @GET
    suspend fun fetchRawUrl(@Url url: String): ResponseBody

    companion object {
        private const val BASE_URL = "https://site.api.espn.com/"

        fun create(cacheDir: File? = null): EspnApiService {
            val dispatcher = okhttp3.Dispatcher().apply {
                maxRequests = 24
                maxRequestsPerHost = 12
            }
            val connectionPool = okhttp3.ConnectionPool(8, 5, TimeUnit.MINUTES)
            val client = OkHttpClient.Builder()
                .apply {
                    // Respect server cache headers: repeat standings/news/
                    // roster loads can be served from disk, while live
                    // scoreboard responses stay as fresh as ESPN allows.
                    if (cacheDir != null) {
                        cache(okhttp3.Cache(cacheDir, 16L * 1024 * 1024))
                    }
                }
                .callTimeout(25, TimeUnit.SECONDS)
                .dispatcher(dispatcher)
                .connectionPool(connectionPool)
                .retryOnConnectionFailure(true)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(14, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val req = chain.request().newBuilder()
                        .header("User-Agent", "SportsScores/1.0 (Android)")
                        .header("Accept", "application/json, application/rss+xml, application/xml, text/xml;q=0.9, */*;q=0.8")
                        .build()
                    chain.proceed(req)
                }
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .build()
                .create(EspnApiService::class.java)
        }
    }
}
