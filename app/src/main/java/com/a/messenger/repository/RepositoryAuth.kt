package com.a.messenger.repository

import com.a.messenger.extension.capitalizeEachWord
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await

sealed class ResponseAuth {
    data class Success(val successMessage: String): ResponseAuth()
    data class Failed(val failedMessage: String): ResponseAuth()
}

class RepositoryAuth {
    private val firebaseAuth = FirebaseAuth.getInstance()

    fun getUserAuth(): Flow<FirebaseUser?> {
        return callbackFlow {
            val userAuthListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                trySend(firebaseAuth.currentUser)
            }

            firebaseAuth.addAuthStateListener(userAuthListener)

            awaitClose { firebaseAuth.removeAuthStateListener(userAuthListener) }
        }.flowOn(Dispatchers.IO)
    }

    fun signIn(
        email: String,
        password: String
    ): Flow<ResponseAuth> {
        return flow {
            try {
                if (email.isBlank() || password.isBlank()) {
                    emit(ResponseAuth.Failed("Please Fill All Text Field"))
                    return@flow
                }

                val signInResult = firebaseAuth
                    .signInWithEmailAndPassword(email, password)
                    .await()

                if (signInResult.user != null) {
                    emit(ResponseAuth.Success("Sign In Successful"))
                } else {
                    emit(ResponseAuth.Failed("Email Or Password Incorrect"))
                }
            } catch (e: Exception) {
                emit(ResponseAuth.Failed(e.message.toString().capitalizeEachWord()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun signUp(
        email: String,
        password: String,
        retypePassword: String
    ): Flow<ResponseAuth> {
        return flow {
            try {
                if (email.isBlank() || password.isBlank() || retypePassword.isBlank()) {
                    emit(ResponseAuth.Failed("Please Fill All Text Field"))
                    return@flow
                }

                if (password != retypePassword) {
                    emit(ResponseAuth.Failed("Password Not Match"))
                    return@flow
                }

                val signUpResult = firebaseAuth
                    .createUserWithEmailAndPassword(email, password)
                    .await()

                val userAuth = signUpResult.user

                if (userAuth != null) {
                    val firebaseFirestore = FirebaseFirestore.getInstance()

                    val updatedUserId = hashMapOf(
                        "userId" to userAuth.uid
                    )

                    firebaseFirestore
                        .collection("userCollection")
                        .document(userAuth.uid)
                        .set(updatedUserId, SetOptions.merge())
                        .await()

                    emit(ResponseAuth.Success("Sign Up Successful"))
                } else {
                    emit(ResponseAuth.Failed("Fail To Create Account"))
                }
            } catch (e: Exception) {
                emit(ResponseAuth.Failed(e.message.toString().capitalizeEachWord()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun signOut(): Flow<ResponseAuth> {
        return flow {
            try {
                firebaseAuth.signOut()
                emit(ResponseAuth.Success("Sign Out Successful"))
            } catch (e: Exception) {
                emit(ResponseAuth.Failed(e.message.toString().capitalizeEachWord()))
            }
        }.flowOn(Dispatchers.IO)
    }
}