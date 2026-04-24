package com.tanvirts.turja.openagent.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.tanvirts.turja.openagent.feature.chat.navigation.chatGraph
import com.tanvirts.turja.openagent.feature.chat.navigation.navigateToChatDetail
import com.tanvirts.turja.openagent.feature.chat.navigation.navigateToConversationList
import com.tanvirts.turja.openagent.feature.files.navigation.filesGraph
import com.tanvirts.turja.openagent.feature.files.navigation.navigateToFileImport
import com.tanvirts.turja.openagent.feature.files.navigation.navigateToFileList
import com.tanvirts.turja.openagent.feature.home.HomeRoute
import com.tanvirts.turja.openagent.feature.home.navigation.homeGraph
import com.tanvirts.turja.openagent.feature.home.navigation.navigateToHome
import com.tanvirts.turja.openagent.feature.onboarding.OnboardingRoute
import com.tanvirts.turja.openagent.feature.onboarding.navigation.onboardingGraph
import com.tanvirts.turja.openagent.feature.research.navigation.navigateToResearch
import com.tanvirts.turja.openagent.feature.research.navigation.navigateToResearchSession
import com.tanvirts.turja.openagent.feature.research.navigation.navigateToSourceViewer
import com.tanvirts.turja.openagent.feature.research.navigation.researchGraph
import com.tanvirts.turja.openagent.feature.scheduler.SchedulerDetailRoute
import com.tanvirts.turja.openagent.feature.scheduler.navigation.schedulerGraph
import com.tanvirts.turja.openagent.feature.scheduler.navigation.navigateToScheduler
import com.tanvirts.turja.openagent.feature.settings.navigation.navigateToMcpServerEdit
import com.tanvirts.turja.openagent.feature.settings.navigation.navigateToMcpServers
import com.tanvirts.turja.openagent.feature.settings.navigation.navigateToProviderEdit
import com.tanvirts.turja.openagent.feature.settings.navigation.navigateToProviders
import com.tanvirts.turja.openagent.feature.settings.navigation.navigateToSettings
import com.tanvirts.turja.openagent.feature.settings.navigation.settingsGraph
import com.tanvirts.turja.openagent.feature.voice.navigation.navigateToVoiceChat
import com.tanvirts.turja.openagent.feature.voice.navigation.navigateToVoiceSession
import com.tanvirts.turja.openagent.feature.voice.navigation.voiceGraph
import com.tanvirts.turja.openagent.feature.workspace.navigation.navigateToDocumentViewer
import com.tanvirts.turja.openagent.feature.workspace.navigation.navigateToNoteEditor
import com.tanvirts.turja.openagent.feature.workspace.navigation.navigateToWorkspace
import com.tanvirts.turja.openagent.feature.workspace.navigation.workspaceGraph
import java.util.UUID

@Composable
fun OpenAgentNavHost(
    navController: NavHostController,
    startDestination: Any,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        onboardingGraph(
            onFinish = {
                navController.navigateToHome()
            },
        )

        homeGraph(
            onNavigateToChat = { conversationId ->
                navController.navigateToChatDetail(conversationId)
            },
            onNavigateToWorkspace = { workspaceId ->
                navController.navigateToWorkspace(workspaceId)
            },
            onNavigateToNewChat = {
                navController.navigateToConversationList()
            },
            onNavigateToNewVoiceChat = {
                navController.navigateToVoiceChat()
            },
            onNavigateToNewResearch = {
                navController.navigateToResearch()
            },
            onNavigateToWorkspaceFiles = {
                navController.navigateToFileList()
            },
            onNavigateToSettings = {
                navController.navigateToSettings()
            },
            onNavigateToScheduler = {
                navController.navigateToScheduler()
            },
        )

        chatGraph(
            onNavigateToChatDetail = { conversationId ->
                navController.navigateToChatDetail(conversationId)
            },
            onNavigateToNewChat = {
                navController.navigateToChatDetail(UUID.randomUUID().toString())
            },
            onNavigateBack = {
                navController.popBackStack()
            },
        )

        voiceGraph(
            onNavigateToVoiceSession = { conversationId ->
                navController.navigateToVoiceSession(conversationId)
            },
            onNavigateToNewVoiceSession = {
                navController.navigateToVoiceSession(UUID.randomUUID().toString())
            },
            onNavigateBack = {
                navController.popBackStack()
            },
        )

        researchGraph(
            onNavigateToSession = { sessionId ->
                navController.navigateToResearchSession(sessionId)
            },
            onNavigateToNewResearch = {
                navController.navigateToResearchSession(UUID.randomUUID().toString())
            },
            onNavigateToSource = { sourceId ->
                navController.navigateToSourceViewer(sourceId)
            },
            onNavigateBack = {
                navController.popBackStack()
            },
        )

        workspaceGraph(
            onNavigateBack = {
                navController.popBackStack()
            },
            onNavigateToFile = { fileId ->
                navController.navigateToDocumentViewer(fileId)
            },
            onNavigateToNote = { workspaceId, noteId ->
                navController.navigateToNoteEditor(workspaceId, noteId)
            },
            onNavigateToCreateNote = { workspaceId ->
                navController.navigateToNoteEditor(workspaceId)
            },
        )

        schedulerGraph(
            onNavigateBack = {
                navController.popBackStack()
            },
            onNavigateToJob = { jobId ->
                navController.navigate(SchedulerDetailRoute(jobId))
            },
        )

        settingsGraph(
            onNavigateBack = {
                navController.popBackStack()
            },
            onNavigateToProviders = {
                navController.navigateToProviders()
            },
            onNavigateToMcpServers = {
                navController.navigateToMcpServers()
            },
            onNavigateToProviderEdit = { providerId ->
                navController.navigateToProviderEdit(providerId)
            },
            onNavigateToMcpServerEdit = { serverId ->
                navController.navigateToMcpServerEdit(serverId)
            },
        )

        filesGraph(
            onNavigateBack = {
                navController.popBackStack()
            },
            onNavigateToImport = {
                navController.navigateToFileImport()
            },
        )
    }
}
