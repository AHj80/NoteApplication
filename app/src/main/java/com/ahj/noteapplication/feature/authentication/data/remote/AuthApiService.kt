package com.ahj.noteapplication.feature.authentication.data.remote

import com.ahj.noteapplication.feature.authentication.data.remote.dto.AuthRequestDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.AuthResponseDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.RefreshTokenDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.ResendOtpDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.VerifyingRegisterDto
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
    suspend fun verifyingRegister(
        @Body dto: VerifyingRegisterDto
    ): AuthResponseDto

    @POST("auth/v1/resend")
    suspend fun resendOtp(
        @Body dto: ResendOtpDto
    ): Response<Unit>

    @POST("auth/v1/token?grant_type=password")
    suspend fun login(
        @Body dto: AuthRequestDto
    ): AuthResponseDto


    @POST("auth/v1/token?grant_type=refresh_token")
    suspend fun refreshToken(
        @Query("grant_type") grantType: String = "refresh_token",
        @Body dto: RefreshTokenDto
    ): AuthResponseDto

}