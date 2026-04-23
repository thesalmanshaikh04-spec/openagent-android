package com.tanvirts.turja.openagent.provider.api

interface LlmProviderFactory {
    fun getActiveProvider(): LlmProvider?
}
