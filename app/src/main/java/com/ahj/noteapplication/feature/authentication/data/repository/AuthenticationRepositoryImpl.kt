package com.ahj.noteapplication.feature.authentication.data.repository

import com.ahj.noteapplication.core.common.utils.SafeHelper
import com.ahj.noteapplication.core.dataStore.userSettings.UserSetting
import com.ahj.noteapplication.core.tokenManager.TokenManager
import com.ahj.noteapplication.feature.authentication.data.remote.AuthApiService
import com.ahj.noteapplication.feature.authentication.data.remote.dto.AuthRequestDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.ForgetPassDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.ResendOtpDto
import com.ahj.noteapplication.feature.authentication.data.remote.dto.VerifyingOtpDto
import com.ahj.noteapplication.feature.authentication.domain.repository.AuthenticationRepository
import javax.inject.Inject


class AuthenticationRepositoryImpl @Inject constructor(
    private val safeHelper: SafeHelper,
    private val api: AuthApiService,
    private val tokenManager: TokenManager,
    private val userSetting: UserSetting
) : AuthenticationRepository {


    override suspend fun login(email: String, pass: String): Result<Unit> {
        val dto = AuthRequestDto(email, pass)

        return safeHelper.safeNetwork {
            api.login(dto = dto)
        }.map { response ->

            tokenManager.saveToken(response.accessToken, response.refreshToken , response.expireIn)
            userSetting.saveUserData(response.user.email, response.user.id)
        }
    }


    override suspend fun register(email: String, pass: String): Result<Unit> {
        val dto = AuthRequestDto(email, pass)
        return safeHelper.safeNetwork {
            api.register(dto)
        }
    }

    override suspend fun otpVerify(email: String, otp: String): Result<Unit> {
        val dto = VerifyingOtpDto(email = email, otpCode = otp)
        return safeHelper.safeNetwork {
            api.verifyingOtp(dto)
        }.map { response ->
            tokenManager.saveToken(response.accessToken, response.refreshToken , response.expireIn)
            userSetting.saveUserData(response.user.email, response.user.id)
        }
    }

    override suspend fun resendOtp(email: String): Result<Unit> {
        val dto = ResendOtpDto(email = email)
        return safeHelper.safeNetwork {
            api.resendOtp(dto)
        }
    }

    override suspend fun forgetPass(email: String): Result<Unit> {
        val dto = ForgetPassDto(email = email)
        return safeHelper.safeNetwork {
            api.forgetPass(dto)
        }
    }

    override suspend fun verifyForgetPassOtp(email: String, otp: String): Result<Unit> {
        val dto = VerifyingOtpDto(email = email, otpCode = otp)
        return safeHelper.safeNetwork {
            api.verifyingOtp(dto)
        }.map { response ->
            tokenManager.saveToken(response.accessToken, response.refreshToken , response.expireIn)
            userSetting.saveUserData(response.user.email, response.user.id)
        }
    }

}