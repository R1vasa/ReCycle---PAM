package com.example.recycle.core.data.remote

import com.example.recycle.core.data.model.EducationTip
import com.example.recycle.core.data.model.EducationTipRequest
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

// Pemilik: Anggota 4
interface EducationApiService {

    @GET("education_tips")
    suspend fun getAllTips(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<EducationTip>>

    @GET("education_tips")
    suspend fun getTipById(
        @Query("id") idFilter: String, // format: "eq.<uuid>"
        @Query("select") select: String = "*"
    ): Response<List<EducationTip>>

    @POST("education_tips")
    suspend fun createTip(
        @Body body: EducationTipRequest
    ): Response<List<EducationTip>>

    @PATCH("education_tips")
    suspend fun updateTip(
        @Query("id") idFilter: String, // format: "eq.<uuid>"
        @Body body: EducationTipRequest
    ): Response<List<EducationTip>>

    @DELETE("education_tips")
    suspend fun deleteTip(
        @Query("id") idFilter: String // format: "eq.<uuid>"
    ): Response<Unit>

    /**
     * Endpoint penuh untuk upload gambar ke Supabase Storage
     * URL: https://mdexyjeyuviifjwqarpz.supabase.co/storage/v1/object/<bucket>/<fileName>
     */
    @POST
    suspend fun uploadImage(
        @Url fullUrl: String,
        @Header("Content-Type") contentType: String = "image/jpeg",
        @Body imageBody: RequestBody
    ): Response<Unit>
}