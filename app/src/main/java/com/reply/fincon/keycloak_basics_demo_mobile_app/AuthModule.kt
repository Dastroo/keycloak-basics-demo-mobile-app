package com.reply.fincon.keycloak_basics_demo_mobile_app

import android.content.Context
import android.net.Uri
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import javax.inject.Singleton
import androidx.core.net.toUri
import net.openid.appauth.AppAuthConfiguration
import net.openid.appauth.connectivity.ConnectionBuilder
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import javax.net.ssl.HttpsURLConnection

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideAuthorizationService(
        @ApplicationContext context: Context
    ): AuthorizationService {
        val appAuthConfig: AppAuthConfiguration = AppAuthConfiguration.Builder()
            .setSkipIssuerHttpsCheck(true)
            .setConnectionBuilder { uri -> URL(uri.toString()).openConnection() as HttpURLConnection }
            .build()
        return AuthorizationService(context, appAuthConfig)
    }

    @Provides
    @Singleton
    fun provideAuthServiceConfiguration(): AuthorizationServiceConfiguration {
        return AuthorizationServiceConfiguration(
            "http://10.0.2.2:8080/realms/keycloak-basics/protocol/openid-connect/auth".toUri(),
            "http://10.0.2.2:8080/realms/keycloak-basics/protocol/openid-connect/token".toUri(),
            "http://10.0.2.2:8080/realms/keycloak-basics/protocol/openid-connect/logout".toUri()
        )
    }
}