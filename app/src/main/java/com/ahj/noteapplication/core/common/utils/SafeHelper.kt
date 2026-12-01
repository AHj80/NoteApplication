package com.ahj.noteapplication.core.common.utils

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject


class SafeHelper @Inject constructor() {


    suspend fun <T> safeNetwork(request: suspend () -> Response<T>): Result<T> {
        return try {
            val response = request()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    @Suppress("UNCHECKED_CAST")
                    Result.success(Unit as T)
                }
            } else {
                val message =
                    customExceptions(response.code(), response.errorBody()?.string().orEmpty())
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            val customException = when (e) {
                is SocketTimeoutException -> Exception("زمان پاسخگویی سرور به پایان رسید.")
                is IOException -> Exception("اتصال اینترنت خود را بررسی کنید.")
                is HttpException -> Exception("خطای شبکه: ${e.code()}")
                is SerializationException -> Exception("خطا در پردازش اطلاعات دریافت شده. ${e.message}")
                else -> Exception(e.localizedMessage ?: "خطای ناشناخته رخ داده است.")
            }
            Result.failure(customException)
        }
    }


    suspend fun <T> safeDatabase(request: suspend () -> T): Result<T> {
        return try {
            val result = request()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(Exception("خطای داخلی $e"))
        }
    }

    suspend fun <T> safeAIResponse(request: suspend () -> Response<T>): Result<T> {
        return try {
            val response = request()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("محتوای پاسخ خالی میباشد"))
                }
            } else {

                Result.failure(
                    Exception(
                        if (response.code() == 429) "سهمیهٔ شما تکمیل شده است. حداکثر ۵ درخواست موفق در هر بازهٔ ۲۴ ساعته مجاز است."
                        else "خطای سرور: ${response.errorBody()?.string()}"

                    )
                )
            }
        } catch (e: HttpException) {
            val exception = when (e.code()) {
                401 -> "خطای احراز هویت در سرور"
                500 -> "خطای داخلی در سرور یا ارتباط با AI"
                else -> "خطای سرور با کد: ${e.code()}"
            }
            Result.failure(Exception(exception))

        } catch (_: IOException) {
            Result.failure(Exception("اتصال اینترنت خود را بررسی کنید."))
        } catch (e: Exception) {
            Result.failure(Exception("خطای ناشناخته: ${e.localizedMessage}"))
        }
    }

    private fun customExceptions(code: Int, error: String): String {
        return when {
            code == 401 -> "نشست شما منقضی شده است. لطفاً دوباره وارد شوید."
            code == 403 -> "شما دسترسی لازم برای انجام این عملیات را ندارید."
            "invalid_credentials" in error || "invalid_grant" in error -> "ایمیل یا رمز عبور اشتباه است."
            "email_not_confirmed" in error -> "لطفاً ابتدا ایمیل خود را تایید کنید."
            "current_password_required" in error || "invalid_current_password" in error ||
                    "wrong_password" in error -> "رمز عبور فعلی وارد شده اشتباه است."

            "user_already_exists" in error -> "این ایمیل قبلاً ثبت‌نام شده است."
            "same_password" in error || "same_password" in error || "password_same_as_old" in error ||
                    "password should be different" in error -> "رمز عبور جدید نباید با رمز فعلی یکسان باشد."

            "weak_password" in error || "password_too_weak" in error ||
                    "password_too_weak" in error -> "رمز عبور جدید خیلی ضعیف است؛ رمز قوی‌تری انتخاب کنید."

            "otp_expired" in error -> "کد تایید منقضی شده است."
            else -> "خطا از سمت سرور: $error"
        }
    }
}

