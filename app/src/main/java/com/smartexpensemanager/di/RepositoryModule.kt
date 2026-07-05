package com.smartexpensemanager.di

import com.smartexpensemanager.data.repository.OfflineFirstExpenseRepository
import com.smartexpensemanager.domain.repository.ExpenseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindExpenseRepository(repository: OfflineFirstExpenseRepository): ExpenseRepository
}
