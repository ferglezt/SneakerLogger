package com.fernando.gonzalez.upiicsa.sneakerlogger.di

import app.cash.sqldelight.db.SqlDriver
import com.fernando.gonzalez.upiicsa.sneakerlogger.data.db.DriverFactory
import com.fernando.gonzalez.upiicsa.sneakerlogger.data.repository.SneakerRepositoryImpl
import com.fernando.gonzalez.upiicsa.sneakerlogger.db.SneakerDatabase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.repository.SneakerRepository
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.AddSneakerUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.AddWearUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.DeleteSneakerUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.DeleteWearUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ExportCollectionUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.GetSortOptionUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.HasExistingCollectionUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ImportCollectionUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ObserveSneakerDetailUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.ObserveSneakersUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.SetSortOptionUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.UpdateSneakerImageUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.usecase.UpdateSneakerNameUseCase
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.addsneaker.AddSneakerViewModel
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.addwear.AddWearViewModel
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.detail.SneakerDetailViewModel
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.list.SneakerListViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val commonModule = module {
    single<SqlDriver> { get<DriverFactory>().createDriver() }
    single { SneakerDatabase(get()) }
    single<SneakerRepository> { SneakerRepositoryImpl(get()) }

    factory { ObserveSneakersUseCase(get()) }
    factory { ObserveSneakerDetailUseCase(get()) }
    factory { AddSneakerUseCase(get(), get()) }
    factory { AddWearUseCase(get()) }
    factory { DeleteSneakerUseCase(get()) }
    factory { DeleteWearUseCase(get()) }
    factory { UpdateSneakerImageUseCase(get(), get()) }
    factory { UpdateSneakerNameUseCase(get()) }
    factory { GetSortOptionUseCase(get()) }
    factory { SetSortOptionUseCase(get()) }
    factory { ExportCollectionUseCase(get(), get()) }
    factory { ImportCollectionUseCase(get(), get()) }
    factory { HasExistingCollectionUseCase(get()) }

    viewModel { SneakerListViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { AddSneakerViewModel(get()) }
    viewModel { (sneakerId: Long) -> SneakerDetailViewModel(sneakerId, get(), get(), get(), get()) }
    viewModel { (sneakerId: Long) -> AddWearViewModel(sneakerId, get()) }
}

expect val platformModule: Module
