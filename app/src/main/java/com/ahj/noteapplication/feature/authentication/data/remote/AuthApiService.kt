package com.ahj.noteapplication.feature.authentication.data.remote

import com.ahj.noteapplication.feature.authentication.data.remote.dto.AuthRequestDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.AuthResponseDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.ForgetPassDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.RefreshTokenDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.ResendOtpDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.VerifyingOtpDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query


interface AuthApiService {

    @POST("auth/v1/signup")
    suspend fun register(
        @Body dto: AuthRequestDto
    ): Response<Unit>


    @POST("auth/v1/verify")
    suspend fun verifyingOtp(
        @Body dto: VerifyingOtpDto
    ): Response<AuthResponseDto>

    @POST("auth/v1/resend")
    suspend fun resendOtp(
        @Body dto: ResendOtpDto
    ): Response<Unit>

    @POST("auth/v1/token")
    suspend fun login(
        @Query("grant_type") grantType: String = "password",
        @Body dto: AuthRequestDto
    ): Response<AuthResponseDto>




    @POST("auth/v1/otp")
    suspend fun forgetPass(
        @Body dto: ForgetPassDto
    ): Response<Unit>




}