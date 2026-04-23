package com.tanvirts.turja.openagent.feature.scheduler

import kotlinx.serialization.Serializable

@Serializable
data object SchedulerListRoute

@Serializable
data class SchedulerDetailRoute(val jobId: String)
