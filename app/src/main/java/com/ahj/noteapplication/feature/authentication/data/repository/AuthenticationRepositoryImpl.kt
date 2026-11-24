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


    /*override suspend fun login(requestModel: LoginModel): Result<UserModel> =
        safeHelper.authenticationHandler {
            supabaseAuth.signInWith(Email) {
                this.email = requestModel.email
                this.password = requestModel.password
            }
            checkUserData(supabaseAuth.currentUserOrNull())
        }


    override suspend fun register(requestModel: RegisterModel): Result<Boolean> =

        safeHelper.authenticationHandler {
            supabaseAuth.signUpWith(Email) {
                this.email = requestModel.email
                this.password = requestModel.password
            }
            true
        }


    override suspend fun otpVerify(requestModel: VerifyOtpModel): Result<UserModel> =
        safeHelper.authenticationHandler {
            supabaseAuth.verifyEmailOtp(
                type = OtpType.Email.SIGNUP,
                email = requestModel.email,
                token = requestModel.otp
            )

            checkUserData(supabaseAuth.currentUserOrNull())
        }

    override suspend fun resendOtp(email: String): Result<Boolean> =
        safeHelper.authenticationHandler {
            supabaseAuth.resendEmail(
                OtpType.Email.SIGNUP,
                email = email
            )
            true
        }

    override suspend fun sendResetPassOtp(emailAddress: String): Result<Boolean> =
        safeHelper.authenticationHandler {
            supabaseAuth.signInWith(OTP) {
                email = emailAddress
            }
            true
        }

    override suspend fun verifyResetPassOtp(requestModel: VerifyOtpModel): Result<UserModel> =
        safeHelper.authenticationHandler {
            supabaseAuth.verifyEmailOtp(
                OtpType.Email.RECOVERY,
                token = requestModel.otp,
                email = requestModel.email
            )
            checkUserData(supabaseAuth.currentUserOrNull())
        }

    private fun checkUserData(user: UserInfo?): UserModel {
        val user = checkNotNull(user) {
            "حساب کاربری یافت نشد"
        }
        return user.toDomain()
    }


    override suspend fun changePass(changePass: ChangePassword): Result<Unit> =

        safeHelper.authenticationHandler {
            supabaseAuth.updateUser {
                currentPassword = changePass.currentPass
                password = changePass.newPassword
            }
        }*/


    override suspend fun login(email: String, pass: String): Result<Unit> {
        val dto = AuthRequestDto(email, pass)

        return safeHelper.safeNetwork {
            api.login(dto = dto)
        }.map { response ->

            tokenManager.saveToken(response.accessToken, response.refreshToken)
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
        val dto = VerifyingOtpDto(email, otp)
        return safeHelper.safeNetwork {
            api.verifyingOtp(dto)
        }.map { response ->
            tokenManager.saveToken(response.accessToken, response.refreshToken)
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
        val dto = VerifyingOtpDto(email = email, otpCode = otp, type = "email")
        return safeHelper.safeNetwork {
            api.verifyingOtp(dto)
        }.map { response ->
            tokenManager.saveToken(response.accessToken, response.refreshToken)
            userSetting.saveUserData(response.user.email, response.user.id)
        }
    }

}