package net.isputnik.laika.core.domain.usecase

/**
 * Base class for use cases that return a single value or perform an action.
 * Use [FlowUseCase] for streaming/observable data.
 */
abstract class UseCase<in Params, out Result> {
    abstract suspend operator fun invoke(params: Params): Result
}

/**
 * Convenience for use cases that take no parameters.
 */
abstract class NoParamUseCase<out Result> {
    abstract suspend operator fun invoke(): Result
}

/**
 * A sealed result type for operations that can succeed or fail with a typed error.
 * Uses the standard library Result<T> for most cases; this exists for domain-level
 * failures that need to be handled explicitly in the UI.
 */
sealed class LaikaResult<out T> {
    data class Success<T>(val data: T) : LaikaResult<T>()
    data class Error(val exception: Throwable, val message: String? = null) : LaikaResult<Nothing>()

    val isSuccess get() = this is Success
    val isError   get() = this is Error

    fun getOrNull(): T? = (this as? Success)?.data
    fun exceptionOrNull(): Throwable? = (this as? Error)?.exception
}

fun <T> Result<T>.toLaikaResult(): LaikaResult<T> =
    fold(
        onSuccess = { LaikaResult.Success(it) },
        onFailure = { LaikaResult.Error(it, it.message) },
    )
