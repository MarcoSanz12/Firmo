package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.domain.repository.AppInfoRepository

/** Returns the user-facing app version. */
class GetAppVersionUseCase(
    private val appInfoRepository: AppInfoRepository,
) {
    operator fun invoke(): String = appInfoRepository.getAppVersion()
}
