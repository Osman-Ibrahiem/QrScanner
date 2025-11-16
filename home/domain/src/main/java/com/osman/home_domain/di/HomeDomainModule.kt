package com.osman.home_domain.di

import com.osman.home_domain.use_case.HasCameraPermissionUseCase
import com.osman.home_domain.use_case.HasCameraPermissionUseCaseImp
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class HomeDomainModule {

    @Binds
    @ViewModelScoped
    abstract fun bindHasCameraPermissionUseCase(
        hasCameraPermissionUseCaseImp: HasCameraPermissionUseCaseImp
    ): HasCameraPermissionUseCase


}