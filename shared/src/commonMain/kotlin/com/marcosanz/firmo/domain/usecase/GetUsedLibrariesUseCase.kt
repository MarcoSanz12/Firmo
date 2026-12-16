package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.domain.model.UsedLibrary
import com.marcosanz.firmo.domain.repository.AppInfoRepository

/** Open-source libraries of the current platform, with their versions. */
class GetUsedLibrariesUseCase(
    private val appInfoRepository: AppInfoRepository,
) {
    operator fun invoke(): List<UsedLibrary> = appInfoRepository.getUsedLibraries()
}
