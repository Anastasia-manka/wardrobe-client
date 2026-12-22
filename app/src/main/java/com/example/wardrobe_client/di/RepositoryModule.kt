package com.example.wardrobe_client.di

import com.example.wardrobe_client.domain.repository.GalleryRepository
import com.example.wardrobe_client.data.gallery.GalleryRepositoryImpl
import com.example.wardrobe_client.domain.repository.NetworkStatusRepository
import com.example.wardrobe_client.data.network.NetworkStatusRepositoryImpl
import com.example.wardrobe_client.domain.repository.SessionRepository
import com.example.wardrobe_client.data.session.SessionRepositoryImpl
import com.example.wardrobe_client.data.remote.api.VisualSearchApi
import com.example.wardrobe_client.data.repository.AuthRepositoryImpl
import com.example.wardrobe_client.data.repository.ClothingItemRepositoryImpl
import com.example.wardrobe_client.data.repository.OutfitRepositoryImpl
import com.example.wardrobe_client.data.repository.ProfileRepositoryImpl
import com.example.wardrobe_client.data.repository.ReferenceRepositoryImpl
import com.example.wardrobe_client.data.repository.TripRepositoryImpl
import com.example.wardrobe_client.data.repository.VisualSearchRepositoryImpl
import com.example.wardrobe_client.domain.repository.AuthRepository
import com.example.wardrobe_client.domain.repository.ClothingItemRepository
import com.example.wardrobe_client.domain.repository.OutfitRepository
import com.example.wardrobe_client.domain.repository.ProfileRepository
import com.example.wardrobe_client.domain.repository.ReferenceRepository
import com.example.wardrobe_client.domain.repository.TripRepository
import com.example.wardrobe_client.domain.repository.VisualSearchRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindReferenceRepository(impl: ReferenceRepositoryImpl): ReferenceRepository

    @Binds
    @Singleton
    abstract fun bindClothingItemRepository(impl: ClothingItemRepositoryImpl): ClothingItemRepository

    @Binds
    @Singleton
    abstract fun bindOutfitRepository(impl: OutfitRepositoryImpl): OutfitRepository

    @Binds
    @Singleton
    abstract fun bindTripRepository(impl: TripRepositoryImpl): TripRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindVisualSearchRepository(impl: VisualSearchRepositoryImpl): VisualSearchRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    @Singleton
    abstract fun bindNetworkStatusRepository(impl: NetworkStatusRepositoryImpl): NetworkStatusRepository

    @Binds
    @Singleton
    abstract fun bindGalleryRepository(impl: GalleryRepositoryImpl): GalleryRepository
}
