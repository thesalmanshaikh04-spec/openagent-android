pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "OpenAgent"

include(":app")

include(":core:common")
include(":core:designsystem")
include(":core:model")
include(":core:database")
include(":core:datastore")
include(":core:network")
include(":core:security")
include(":core:markdown")
include(":core:files")
include(":core:ai")
include(":core:tools")
include(":core:mcp")
include(":core:testing")

include(":feature:onboarding")
include(":feature:home")
include(":feature:chat")
include(":feature:voice")
include(":feature:research")
include(":feature:workspace")
include(":feature:files")
include(":feature:scheduler")
include(":feature:settings")

include(":provider:api")
include(":provider:openai")
include(":provider:anthropic")
include(":provider:gemini")
include(":provider:ollama")
include(":provider:custom")

include(":search:api")
include(":search:tavily")
include(":search:brave")
include(":search:serpapi")
include(":search:searxng")
include(":search:custom")
include(":search:duckduckgo")
include(":search:ranking")

include(":speech:api")
include(":speech:local")
include(":speech:deepgram")
include(":speech:whisper")
include(":speech:tts_local")
include(":speech:tts_cloud")
