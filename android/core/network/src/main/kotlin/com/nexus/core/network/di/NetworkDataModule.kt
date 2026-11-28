package com.nexus.core.network.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Módulo Hilt reservado para bindings de rede e transporte (mDNS, TLS e sockets TCP).
 * O contrato [com.nexus.core.domain.repository.NexusOverviewRepository] passou a ser provido
 * pela camada persistente em `:core:database`.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkDataModule
