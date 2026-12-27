package com.applivery.android.sdk.domain.usecases

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import com.applivery.android.sdk.domain.model.BindUser
import com.applivery.android.sdk.domain.model.DomainError
import com.applivery.android.sdk.domain.model.InvalidEmailError
import com.applivery.android.sdk.domain.repository.AppliveryRepository

internal interface BindUserUseCase {

    suspend operator fun invoke(bindUser: BindUser): Either<DomainError, Unit>
}

internal class BindUser(
    private val repository: AppliveryRepository
) : BindUserUseCase {

    override suspend fun invoke(bindUser: BindUser): Either<DomainError, Unit> {
        return either {
            ensure(bindUser.email.isValidEmail()) { InvalidEmailError() }
            repository.bindUser(bindUser).bind()
        }
    }

    private fun String.isValidEmail(): Boolean = EmailRegex.matches(trim())

    private companion object {
        val EmailRegex = Regex("[^\\s@]+@[^\\s@]+")
    }
}