package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.domain.model.AppDetails
import com.marcosanz.firmo.domain.repository.AppInfoRepository

/** Version, build date and system facts shown in "Technical details". */
class GetAppDetailsUseCase(
    private val appInfoRepository: AppInfoRepository,
) {
    operator fun invoke(): AppDetails = appInfoRepository.getAppDetails()
}
