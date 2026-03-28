package com.zuari.health.core.di

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.storage.AppSettings
import com.zuari.health.data.datasource.AiAnalysisRemoteDataSource
import com.zuari.health.data.datasource.EncounterRemoteDataSource
import com.zuari.health.data.datasource.MedicalTestRemoteDataSource
import com.zuari.health.data.datasource.PatientRemoteDataSource
import com.zuari.health.data.datasource.VitalsRemoteDataSource
import com.zuari.health.data.repository.AiAnalysisRepository
import com.zuari.health.data.repository.AiAnalysisRepositoryContract
import com.zuari.health.data.repository.MedicalTestRepository
import com.zuari.health.data.repository.MedicalTestRepositoryContract
import com.zuari.health.data.repository.VitalsRepository
import com.zuari.health.data.repository.VitalsRepositoryContract
import com.zuari.health.domain.usecase.ConfirmImportUseCase
import com.zuari.health.domain.usecase.CreateMedicalTestUseCase
import com.zuari.health.domain.usecase.CreatePatientUseCase
import com.zuari.health.domain.usecase.DeleteMedicalTestUseCase
import com.zuari.health.domain.usecase.DeletePatientUseCase
import com.zuari.health.domain.usecase.GetAiDoctorsUseCase
import com.zuari.health.domain.usecase.GetHealthStatusUseCase
import com.zuari.health.domain.usecase.GetLatestVitalsUseCase
import com.zuari.health.domain.usecase.GetMedicalTestsUseCase
import com.zuari.health.domain.usecase.GetOrganComparisonUseCase
import com.zuari.health.domain.usecase.GetPatientUseCase
import com.zuari.health.domain.usecase.GetPatientsUseCase
import com.zuari.health.domain.usecase.GetPrimaryContactUseCase
import com.zuari.health.domain.usecase.PreviewImportUseCase
import com.zuari.health.domain.usecase.RunInitialAnalysisUseCase
import com.zuari.health.domain.usecase.SaveVitalsUseCase
import com.zuari.health.domain.usecase.UpdateContactUseCase
import com.zuari.health.domain.usecase.UpdateMedicalTestUseCase
import com.zuari.health.domain.usecase.UpdatePatientUseCase
import com.zuari.health.domain.usecase.UploadPatientPhotoUseCase
import com.zuari.health.presentation.aianalysis.PatientAiAnalysisScreenModel
import com.zuari.health.presentation.doctors.OrganDoctorsScreenModel
import com.zuari.health.presentation.healthstatus.PatientHealthStatusScreenModel
import com.zuari.health.presentation.importtests.ImportMedicalTestsScreenModel
import com.zuari.health.presentation.medicaltests.PatientMedicalTestsScreenModel
import com.zuari.health.presentation.organcomparison.OrganComparisonScreenModel
import com.zuari.health.presentation.patients.detail.PatientDetailScreenModel
import com.zuari.health.presentation.patients.intake.PatientIntakeScreenModel
import com.zuari.health.presentation.patients.list.PatientListScreenModel
import com.zuari.health.presentation.settings.SettingsScreenModel
import com.zuari.health.core.BuildConfig
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val appModule = module {
    single { ApiClient(baseUrl = BuildConfig.API_BASE_URL) }
    single { AppSettings(get()) }

    // PatientRepository and PatientLocalDataSource are registered per-platform
    // (nonWasmMain registers offline-first; wasmJsMain registers network-only)

    // Remote data sources
    singleOf(::PatientRemoteDataSource)
    singleOf(::VitalsRemoteDataSource)
    singleOf(::MedicalTestRemoteDataSource)
    singleOf(::AiAnalysisRemoteDataSource)
    singleOf(::EncounterRemoteDataSource)

    // Repositories (not Patient — registered in platform modules)
    singleOf(::VitalsRepository) bind VitalsRepositoryContract::class
    singleOf(::MedicalTestRepository) bind MedicalTestRepositoryContract::class
    singleOf(::AiAnalysisRepository) bind AiAnalysisRepositoryContract::class

    // Use cases — all singleton (stateless)
    singleOf(::GetPatientsUseCase)
    singleOf(::GetPatientUseCase)
    singleOf(::CreatePatientUseCase)
    singleOf(::UpdatePatientUseCase)
    singleOf(::DeletePatientUseCase)
    singleOf(::UploadPatientPhotoUseCase)
    singleOf(::GetPrimaryContactUseCase)
    singleOf(::UpdateContactUseCase)
    singleOf(::GetLatestVitalsUseCase)
    singleOf(::SaveVitalsUseCase)
    singleOf(::GetMedicalTestsUseCase)
    singleOf(::CreateMedicalTestUseCase)
    singleOf(::UpdateMedicalTestUseCase)
    singleOf(::DeleteMedicalTestUseCase)
    singleOf(::PreviewImportUseCase)
    singleOf(::ConfirmImportUseCase)
    singleOf(::RunInitialAnalysisUseCase)
    singleOf(::GetHealthStatusUseCase)
    singleOf(::GetOrganComparisonUseCase)
    singleOf(::GetAiDoctorsUseCase)

    // ScreenModels
    factoryOf(::PatientListScreenModel)
    factory { (id: String) ->
        PatientDetailScreenModel(id, get(), get(), get(), get())
    }
    factoryOf(::PatientIntakeScreenModel)
    factory { (id: String) ->
        PatientMedicalTestsScreenModel(id, get(), get(), get(), get())
    }
    factory { (id: String) ->
        PatientHealthStatusScreenModel(id, get())
    }
    factory { (id: String) ->
        PatientAiAnalysisScreenModel(id, get())
    }
    factory { (patientId: String, organ: String) ->
        OrganComparisonScreenModel(patientId, organ, get())
    }
    factory { (organ: String) ->
        OrganDoctorsScreenModel(organ, get())
    }
    factory { (id: String) ->
        ImportMedicalTestsScreenModel(id, get(), get())
    }
    factoryOf(::SettingsScreenModel)
}

val commonModules get() = listOf(appModule)
