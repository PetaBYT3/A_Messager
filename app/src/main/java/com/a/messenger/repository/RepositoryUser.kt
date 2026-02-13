package com.a.messenger.repository

import androidx.compose.runtime.internal.composableLambdaInstance
import com.a.messenger.extension.capitalizeEachWord
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await

data class DataClassUser(
    val userId: String? = null,
    val userProfilePicture: String? = null,
    val userName: String? = null,
    val userDisplay: String? = null,
    val userBio: String? = null,
    val userFollowing: List<String> = emptyList()
)

sealed class ResponseUser {
    data class Success(val successMessage: String): ResponseUser()
    data class Failed(val failedMessage: String): ResponseUser()
}

class RepositoryUser {
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val firebaseFirestore = FirebaseFirestore.getInstance()
    private val userCollection = "userCollection"

    fun getUserById(
        userId: String
    ): Flow<DataClassUser?> {
        return callbackFlow {
            val userDataListener = firebaseFirestore
                .collection(userCollection)
                .document(userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    if (snapshot != null && snapshot.exists()) {
                        val userData = snapshot.toObject(DataClassUser::class.java)
                        trySend(userData)
                    } else {
                        trySend(null)
                    }
                }

            awaitClose { userDataListener.remove() }
        }.flowOn(Dispatchers.IO)
    }

    fun getUserByUserName(
        searchText: String
    ): Flow<List<DataClassUser>> {
        return flow {
            try {
                val searchUserResult = firebaseFirestore
                    .collection(userCollection)
                    .orderBy("userName")
                    .startAt(searchText.lowercase())
                    .endAt(searchText.lowercase() + "\uf8ff")
                    .get()
                    .await()

                emit(searchUserResult.toObjects(DataClassUser::class.java))
            } catch (e: Exception) {
                emit(emptyList())
            }
        }.flowOn(Dispatchers.IO)
    }

    fun setUserName(
        userName: String
    ): Flow<ResponseUser> {
        return flow {
            try {
                val currentUser = firebaseAuth.currentUser

                if (userName.isBlank()) {
                    emit(ResponseUser.Failed("User Name Cannot Be Empty"))
                    return@flow
                }

                if (currentUser != null) {
                    val isUserNameExist = firebaseFirestore
                        .collection(userCollection)
                        .whereEqualTo("userName", userName.trim().lowercase())
                        .limit(1)
                        .get()
                        .await()

                    if (isUserNameExist.isEmpty) {
                        val updatedUserName = hashMapOf(
                            "userName" to userName
                        )

                        firebaseFirestore
                            .collection(userCollection)
                            .document(currentUser.uid)
                            .set(updatedUserName, SetOptions.merge())

                        emit(ResponseUser.Success("User Name Successfully Changed"))
                    } else {
                        emit(ResponseUser.Failed("User Name Already Exist"))
                    }
                } else {
                    emit(ResponseUser.Failed("Invalid Session"))
                }
            } catch (e: Exception) {
                emit(ResponseUser.Failed(e.message.toString().capitalizeEachWord()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun setUserDisplay(
        userDisplay: String
    ): Flow<ResponseUser> {
        return flow {
            try {
                val currentUser = firebaseAuth.currentUser

                if (userDisplay.isBlank()) {
                    emit(ResponseUser.Failed("User Display Cannot Be Empty"))
                    return@flow
                }

                if (currentUser != null) {
                    val updatedDisplayName = hashMapOf(
                        "userDisplay" to userDisplay
                    )

                    firebaseFirestore
                        .collection(userCollection)
                        .document(currentUser.uid)
                        .set(updatedDisplayName, SetOptions.merge())
                        .await()

                    emit(ResponseUser.Success("User Display Successfully Changed"))
                } else {
                    emit(ResponseUser.Failed("Invalid Session"))
                }
            } catch (e: Exception) {
                emit(ResponseUser.Failed(e.message.toString().capitalizeEachWord()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun setUserBio(
        userBio: String
    ): Flow<ResponseUser> {
        return flow {
            try {
                val currentUser = firebaseAuth.currentUser

                if (userBio.length > 200) {
                    emit(ResponseUser.Failed("Character More Than 200"))
                    return@flow
                }

                if (currentUser != null) {
                    val updatedDisplayBio = hashMapOf(
                        "userBio" to userBio.ifBlank { null }
                    )

                    firebaseFirestore
                        .collection(userCollection)
                        .document(currentUser.uid)
                        .set(updatedDisplayBio, SetOptions.merge())
                        .await()

                    emit(ResponseUser.Success("User Bio Successfully Changed"))
                } else {
                    emit(ResponseUser.Failed("Invalid Session"))
                }
            } catch (e: Exception) {
                emit(ResponseUser.Failed(e.message.toString().capitalizeEachWord()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun setProfilePicture(
        userProfilePicture: String?
    ): Flow<ResponseUser> {
        return flow {
            try {
                val currentUser = firebaseAuth.currentUser

                if (currentUser != null) {
                    val updatedProfilePicture = hashMapOf(
                        "userProfilePicture" to userProfilePicture
                    )

                    firebaseFirestore
                        .collection(userCollection)
                        .document(currentUser.uid)
                        .set(updatedProfilePicture, SetOptions.merge())
                        .await()

                    emit(ResponseUser.Success("Profile Picture Successfully Changed"))
                } else {
                    emit(ResponseUser.Failed("Invalid Session"))
                }
            } catch (e: Exception) {
                emit(ResponseUser.Failed(e.message.toString().capitalizeEachWord()))
            }
        }.flowOn(Dispatchers.IO)
    }

    fun checkFollowing(
        userId: String
    ): Flow<Boolean?> = callbackFlow {
        val currentUser = firebaseAuth.currentUser

        if (currentUser != null) {
            val isAlreadyFollowedListener = firebaseFirestore
                .collection(userCollection)
                .whereEqualTo(FieldPath.documentId(), currentUser.uid)
                .whereArrayContains("userFollowing", userId)
                .limit(1)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(null)
                        close(error)
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val isFollowing = !snapshot.isEmpty
                        trySend(isFollowing)
                    }
                }

            awaitClose { isAlreadyFollowedListener.remove() }
        } else {
            trySend(null)
        }
    }.flowOn(Dispatchers.IO)

    fun setFollowing(
        userId: String
    ): Flow<ResponseUser> = flow {
        try {
            val currentUser = firebaseAuth.currentUser

            if (currentUser != null) {
                val getFollowedList = firebaseFirestore
                    .collection(userCollection)
                    .document(currentUser.uid)
                    .get()
                    .await()

                val followingList = getFollowedList.get("userFollowing") as? List<String> ?: emptyList()

                if (followingList.contains(userId)) {
                    firebaseFirestore
                        .collection(userCollection)
                        .document(currentUser.uid)
                        .update("userFollowing", FieldValue.arrayRemove(userId))
                        .await()
                } else {
                    firebaseFirestore
                        .collection(userCollection)
                        .document(currentUser.uid)
                        .update("userFollowing", FieldValue.arrayUnion(userId))
                        .await()
                }

                emit(ResponseUser.Success("Followed"))
            } else {
                emit(ResponseUser.Failed("Invalid Session"))
            }
        } catch (e: Exception) {
            emit(ResponseUser.Failed(e.message.toString().capitalizeEachWord()))
        }
    }.flowOn(Dispatchers.IO)
}