package com.ahj.noteapplication.feature.authentication.presentation.forgetPass

enum class ForgetPassStatus {

    IDELE,
    LOADING,
    // EMAIL SENDING OTP
    EMAIL_SUCCESS,
    EMAIL_ERROR,
    // VERIFY OTP
    VERIFY_SUCCESS,
    VERIFY_ERROR,

}