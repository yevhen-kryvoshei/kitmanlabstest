package com.ekryvoshey.kitmanlabstest.presentation.main

import com.ekryvoshey.kitmanlabstest.data.remote.AthleteRemote
import com.ekryvoshey.kitmanlabstest.data.remote.SquadRemote

internal const val DEFAULT_STATUS_ERROR = "Oops! Something went wrong!"
internal const val DEFAULT_STATUS_SUCCESS = "Login successful"

data class MainState(
    var isLoggedIn: Boolean = false,
    var isLoading: Boolean = false,
    var statusMessage: String = "",
    var athletes: List<Athlete> = emptyList(),
    var squadsList: List<Squad> = emptyList()
)

data class Athlete(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val userName: String,
    val image: AthleteImage,
    val squadIds: List<Int>,
)

data class AthleteImage(
    val imageUrl: String,
)

data class Squad(
    val id: Int,
    val name: String,
    val organizationId: String,
    val createdAt: String,
    val updatedAt: String,
)

fun List<AthleteRemote>?.toUiList(): List<Athlete> {
    val resultList = mutableListOf<Athlete>()
    this?.forEach {
        resultList.add(it.toUiModel())
    }
    return resultList
}

fun AthleteRemote.toUiModel() = Athlete(
    id = this.id,
    firstName = this.firstName,
    lastName = this.lastName,
    userName = this.username,
    image = AthleteImage(
        imageUrl = this.image.url
    ),
    squadIds = this.squadIds
)

fun SquadRemote.toUiModel() = Squad(
    id = this.id,
    name = this.name,
    organizationId = this.organisationId,
    createdAt = this.createdAt,
    updatedAt = this.updatedAt
)
