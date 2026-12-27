package com.applivery.android.sdk.domain.usecases

import arrow.core.left
import arrow.core.right
import com.applivery.android.sdk.domain.asResult
import com.applivery.android.sdk.domain.model.InternalError
import com.applivery.android.sdk.domain.model.InvalidEmailError
import com.applivery.android.sdk.domain.repository.AppliveryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test
import com.applivery.android.sdk.domain.model.BindUser as BindUserModel

class BindUserUseCaseTests {

    @Test
    fun `Given empty or blank email then InvalidEmailError is returned and api is not called`() =
        runTest {
            listOf("", " ", "\n\t").forEach { assertRejected(it) }
        }

    @Test
    fun `Given malformed email then InvalidEmailError is returned and api is not called`() =
        runTest {
            listOf("null", "user", "user@", "@applivery.com", "us er@applivery.com", "a@b@c.com")
                .forEach { assertRejected(it) }
        }

    @Test
    fun `Given valid email then user is bound with the data received`() = runTest {
        listOf("user@example.com", "user+tag@mail.example.com", " user@example.com ").forEach {
            val user = bindUser(it)
            val repository = mockk<AppliveryRepository> {
                coEvery { bindUser(any()) } returns Unit.right()
            }

            val result = BindUser(repository)(user)

            Assert.assertTrue("<$it> should be accepted", result.isRight())
            coVerify(exactly = 1) { repository.bindUser(user) }
        }
    }

    @Test
    fun `Given valid email when repository fails then its error is returned`() = runTest {
        val error = InternalError()
        val repository = mockk<AppliveryRepository> {
            coEvery { bindUser(any()) } returns error.left()
        }

        val result = BindUser(repository)(bindUser("user@example.com"))

        Assert.assertSame(error, result.leftOrNull())
    }

    @Test
    fun `Given invalid email then the failure exposed to the host app has a message`() = runTest {
        val result = BindUser(mockk())(bindUser("")).asResult()

        Assert.assertFalse(result.exceptionOrNull()?.message.isNullOrBlank())
    }

    private suspend fun assertRejected(email: String) {
        val repository = mockk<AppliveryRepository>()

        val result = BindUser(repository)(bindUser(email))

        Assert.assertTrue(
            "<$email> should be rejected",
            result.leftOrNull() is InvalidEmailError
        )
        coVerify(exactly = 0) { repository.bindUser(any()) }
    }

    private fun bindUser(email: String) = BindUserModel(
        email = email,
        firstName = "Name",
        lastName = null,
        tags = listOf("tag")
    )
}
