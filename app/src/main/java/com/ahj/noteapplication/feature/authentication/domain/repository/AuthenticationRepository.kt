package com.ahj.noteapplication.feature.authentication.domain.repository


interface AuthenticationRepository {

    suspend fun login(email: String, pass: String): Result<Unit>

    suspend fun register(email: String, pass: String): Result<Unit>

    suspend fun otpVerify(email: String, otp: String): Result<Unit>

    suspend fun resendOtp(email: String): Result<Unit>

    suspend fun forgetPass(email: String): Result<Unit>

    suspend fun verifyForgetPassOtp(email: String, otp: String): Result<Unit>

}