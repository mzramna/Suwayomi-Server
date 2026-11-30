package suwayomi.tachidesk.manga.controller

/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/. */

import io.javalin.http.Context
import io.javalin.http.HttpStatus
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import suwayomi.tachidesk.server.JavalinSetup.Attribute
import suwayomi.tachidesk.server.JavalinSetup.getAttribute
import suwayomi.tachidesk.server.user.ForbiddenException
import suwayomi.tachidesk.server.user.UserType
import suwayomi.tachidesk.server.user.requireUser

/** Compartilhado por [KarasuController] e [KarasuShelfController]. */
@Serializable
internal data class ErrorDto(
    val error: String,
)

internal val karasuJson =
    Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

internal inline fun <reified T> Context.respond(
    value: T,
    status: HttpStatus = HttpStatus.OK,
) {
    status(status)
    contentType("application/json")
    result(karasuJson.encodeToString(value))
}

internal fun Context.fail(
    status: HttpStatus,
    message: String,
) = respond(ErrorDto(message), status)

/**
 * A integração é de um usuário só, o admin (as rotas e o log de operações não têm `userId`):
 * visitante recebe 401, outro usuário autenticado 403.
 */
internal fun Context.user(): Int {
    val user = getAttribute(Attribute.TachideskUser)
    val id = user.requireUser()
    if (user !is UserType.Admin) throw ForbiddenException()
    return id
}
