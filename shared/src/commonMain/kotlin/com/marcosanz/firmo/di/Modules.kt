package com.marcosanz.firmo.di

import com.marcosanz.firmo.core.pdf.BlankPdfEngine
import com.marcosanz.firmo.core.pdf.PassThroughPdfSignatureWriter
import com.marcosanz.firmo.core.pdf.PdfEngine
import com.marcosanz.firmo.core.pdf.PdfSignatureWriter
import com.marcosanz.firmo.core.time.SystemTimeProvider
import com.marcosanz.firmo.core.time.TimeProvider
import com.marcosanz.firmo.data.local.FirmoDatabase
import com.marcosanz.firmo.data.local.SignatureStrokesCodec
import com.marcosanz.firmo.data.repository.AppInfoRepositoryImpl
import com.marcosanz.firmo.data.repository.InMemorySignatureRepository
import com.marcosanz.firmo.data.repository.RoomSignatureRepository
import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.repository.AppInfoRepository
import com.marcosanz.firmo.domain.repository.SignatureRepository
import com.marcosanz.firmo.domain.usecase.DeleteSignatureUseCase
import com.marcosanz.firmo.domain.usecase.GetAppDetailsUseCase
import com.marcosanz.firmo.domain.usecase.GetAppVersionUseCase
import com.marcosanz.firmo.domain.usecase.GetUsedLibrariesUseCase
import com.marcosanz.firmo.feature.f03_legal_info.LegalDetailViewModel
import com.marcosanz.firmo.feature.f03_legal_info.LegalInfoViewModel
import com.marcosanz.firmo.feature.f03_legal_info.LegalTab
import com.marcosanz.firmo.domain.usecase.ObserveSignatureCountUseCase
import com.marcosanz.firmo.domain.usecase.ObserveSignaturesUseCase
import com.marcosanz.firmo.domain.usecase.SaveSignatureUseCase
import com.marcosanz.firmo.domain.usecase.GetSignatureUseCase
import com.marcosanz.firmo.domain.usecase.MarkSignaturesUsedUseCase
import com.marcosanz.firmo.domain.usecase.SignPdfUseCase
import com.marcosanz.firmo.feature.f01_sign_document.SignDocumentViewModel
import com.marcosanz.firmo.domain.usecase.SetSignaturesFavoriteUseCase
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureViewModel
import com.marcosanz.firmo.feature.f00_home.HomeViewModel
import com.marcosanz.firmo.feature.f02_my_signatures.MySignaturesViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Repository implementations (singletons). Requires a [FirmoDatabase] from the platform module
 * (`androidPlatformModule`, `iosPlatformModule` or `desktopPlatformModule`).
 */
val dataModule = module {
    single { get<FirmoDatabase>().signatureDao() }
    // Lambda instead of singleOf: the constructor's optional Json must keep its default value.
    single { SignatureStrokesCodec() }
    singleOf(::RoomSignatureRepository) { bind<SignatureRepository>() }
    singleOf(::AppInfoRepositoryImpl) { bind<AppInfoRepository>() }
    singleOf(::SystemTimeProvider) { bind<TimeProvider>() }
}

/** Use cases (stateless, created on demand). */
val domainModule = module {
    factoryOf(::ObserveSignatureCountUseCase)
    factoryOf(::ObserveSignaturesUseCase)
    factoryOf(::SetSignaturesFavoriteUseCase)
    factoryOf(::GetSignatureUseCase)
    factoryOf(::SignPdfUseCase)
    factoryOf(::MarkSignaturesUsedUseCase)
    factoryOf(::DeleteSignatureUseCase)
    factoryOf(::SaveSignatureUseCase)
    factoryOf(::GetAppVersionUseCase)
    factoryOf(::GetAppDetailsUseCase)
    factoryOf(::GetUsedLibrariesUseCase)
}

/** Screen ViewModels, scoped to their Navigation 3 entry. */
val presentationModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::MySignaturesViewModel)
    viewModelOf(::SignDocumentViewModel)
    viewModelOf(::LegalInfoViewModel)
    // Tab to open first, passed with parametersOf from the screen.
    viewModel { params ->
        LegalDetailViewModel(
            initialTab = params.getOrNull<LegalTab>() ?: LegalTab.About,
            getAppDetails = get(),
        )
    }
    // Optional Long? parameter (signature to edit), passed with parametersOf from the screen.
    viewModel { params ->
        DrawSignatureViewModel(
            signatureId = params.getOrNull<Long>(),
            saveSignature = get(),
            getSignature = get(),
        )
    }
}

/** Every common module; the app must also load its platform module. */
val appModules = listOf(dataModule, domainModule, presentationModule)

/**
 * Modules for previews: same use cases and ViewModels, but with an in-memory
 * repository seeded with [signatures] instead of the database, and blank PDF pages.
 */
fun previewModules(signatures: List<Signature> = emptyList()): List<Module> = listOf(
    module {
        single<SignatureRepository> { InMemorySignatureRepository(signatures) }
        single<PdfEngine> { BlankPdfEngine() }
        single<PdfSignatureWriter> { PassThroughPdfSignatureWriter() }
        singleOf(::AppInfoRepositoryImpl) { bind<AppInfoRepository>() }
        singleOf(::SystemTimeProvider) { bind<TimeProvider>() }
    },
    domainModule,
    presentationModule,
)
