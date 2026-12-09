package com.jmore.proyecto_final_2750.data.local

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

data class GoogleUserProfile(
    val correo: String,
    val nombre: String
)

object GoogleAuthHelper {

    const val WEB_CLIENT_ID = "476568764017-6q1ccn6qknpuf1e3aj8ell1disjomu2s.apps.googleusercontent.com"

    suspend fun iniciarConGoogle(context: Context): Result<GoogleUserProfile> {
        val activity = context.findActivity()
            ?: return Result.failure(Exception("No se pudo obtener la ventana activa"))

        return try {
            val credentialManager = CredentialManager.create(activity)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(WEB_CLIENT_ID)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = activity
            )

            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                val correo = googleToken.id.trim().lowercase()
                val nombre = googleToken.displayName?.trim().takeUnless { it.isNullOrBlank() }
                    ?: correo.substringBefore("@").replaceFirstChar { it.uppercase() }

                Result.success(GoogleUserProfile(correo = correo, nombre = nombre))
            } else {
                Result.failure(Exception("Credencial de Google no reconocida"))
            }
        } catch (_: GetCredentialCancellationException) {
            Result.failure(Exception("Inicio con Google cancelado"))
        } catch (_: NoCredentialException) {
            Result.failure(Exception("Agrega una cuenta de Google en los ajustes del teléfono/emulador"))
        } catch (e: GoogleIdTokenParsingException) {
            Result.failure(Exception("Error al leer los datos de Google: ${e.message}"))
        } catch (e: GetCredentialException) {
            Result.failure(Exception(e.message ?: "No se pudo iniciar sesión con Google"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Error inesperado con Google"))
        }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}