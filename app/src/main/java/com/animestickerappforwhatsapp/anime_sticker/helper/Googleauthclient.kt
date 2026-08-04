package com.animestickerappforwhatsapp.anime_sticker.helper

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

private const val GOOGLE_SERVER_CLIENT_ID = "444563118830-3o6jl1sjvu5jss5m55ealbmdov588b72.apps.googleusercontent.com"

class GoogleAuthClient(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    suspend fun signIn(context: Context): Result<GoogleIdTokenCredential> {
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(GOOGLE_SERVER_CLIENT_ID)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(context)
            val response = credentialManager.getCredential(context, request)

            val googleIdTokenCredential = GoogleIdTokenCredential
                .createFrom(response.credential.data)

            val firebaseCredential = GoogleAuthProvider.getCredential(
                googleIdTokenCredential.idToken, null
            )
            firebaseAuth.signInWithCredential(firebaseCredential).await()

            Result.success(googleIdTokenCredential)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}