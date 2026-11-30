package suwayomi.tachidesk.manga.controller

import io.javalin.http.Context
import io.mockk.every
import io.mockk.mockk
import suwayomi.tachidesk.server.user.ForbiddenException
import suwayomi.tachidesk.server.user.UnauthorizedException
import suwayomi.tachidesk.server.user.UserType
import suwayomi.tachidesk.test.ApplicationTest
import kotlin.test.Test
import kotlin.test.assertFailsWith

/** A integração Karasu é de um usuário só: o admin. */
class KarasuAccessTest : ApplicationTest() {
    private fun contextOf(user: UserType): Context =
        mockk<Context>(relaxed = true).also { every { it.attribute<UserType>("user") } returns user }

    private val routes: List<(Context) -> Unit> =
        listOf(KarasuController::policyGet, KarasuController::operationsGet, KarasuShelfController::list)

    @Test
    fun `an authenticated user that is not the admin is forbidden`() {
        routes.forEach { route ->
            assertFailsWith<ForbiddenException> { route(contextOf(UserType.User(2, emptyList()))) }
        }
    }

    @Test
    fun `a visitor is unauthorized`() {
        routes.forEach { route -> assertFailsWith<UnauthorizedException> { route(contextOf(UserType.Visitor)) } }
    }

    @Test
    fun `the admin gets in`() {
        KarasuController.policyGet(contextOf(UserType.Admin(1)))
        KarasuShelfController.list(contextOf(UserType.Admin(1)))
    }
}
