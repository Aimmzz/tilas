package com.aimcode.tilas.core.domain.usecase.settings

import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.model.UserSettings
import kotlinx.coroutines.flow.Flow

public class ObserveSettingsUseCase(private val repository: SettingsRepository) {
    public operator fun invoke(): Flow<UserSettings> = repository.settings
}
