package com.a.messenger.repository

import com.a.messenger.extension.capitalizeEachWord
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import java.util.Date

data class DataClassMessageRoom(
    val messageRoomId: String? = null,
    val messageRoomSender: DataClassUser? = null,
    val messageRoomParticipant: List<String> = emptyList(),
    val messageRoomText: String? = null,
    val messageRoomTimeStamp: Date? = null,
)

data class DataClassMessageBubble(
    val messageBubbleId: String? = null,
    val messageBubbleOwner: String? = null,
    val messageBubbleImage: String? = null,
    val messageBubbleText: String? = null,
    @ServerTimestamp
    val messageBubbleTimeStamp: Date? = null,
    val messageBubbleRead: Boolean = false
)

sealed class ResponseMessage {
    data class Success(
        val successMessage: String,
        val messageRoomList: List<DataClassMessageRoom> = emptyList(),
        val messageBubbleList: List<DataClassMessageBubble> = emptyList()
    ): ResponseMessage()
    data class Failed(val failedMessage: String): ResponseMessage()
}

class RepositoryMessage {
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val firebaseFirestore = FirebaseFirestore.getInstance()
    private val messageRoomCollection = "messageRoomCollection"
    private val messageBubbleCollection = "messageBubbleCollection"

    fun createMessageRoom(targetParticipant: String): Flow<ResponseMessage> = flow {
        try {
            val currentUser = firebaseAuth.currentUser

            if (currentUser != null) {
                val messageRoomExistenceResult = firebaseFirestore
                    .collection(messageRoomCollection)
                    .whereArrayContains("messageRoomParticipant", currentUser.uid)
                    .limit(1)
                    .get()
                    .await()

                if (messageRoomExistenceResult.isEmpty) {
                    val messageRoomId = firebaseFirestore
                        .collection(messageRoomCollection)
                        .document()
                        .id

                    val messageData = hashMapOf(
                        "messageRoomId" to messageRoomId,
                        "messageRoomParticipant" to listOf(currentUser.uid, targetParticipant)
                    )

                    firebaseFirestore
                        .collection(messageRoomCollection)
                        .document(messageRoomId)
                        .set(messageData, SetOptions.merge())
                        .await()

                    emit(ResponseMessage.Success("Message Room Successfully Created"))
                }
            } else {
                emit(ResponseMessage.Failed("Invalid Session"))
            }
        } catch (e: Exception) {
            emit(ResponseMessage.Failed(e.message.toString().capitalizeEachWord()))
        }
    }.flowOn(Dispatchers.IO)

    fun getMessageRoom(): Flow<ResponseMessage> = callbackFlow {
        val currentUser = firebaseAuth.currentUser

        if (currentUser != null) {
            val messageRoomListener = firebaseFirestore
                .collection(messageRoomCollection)
                .whereArrayContains("messageRoomParticipant", currentUser.uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(ResponseMessage.Failed(error.message.toString().capitalizeEachWord()))
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val messageRoomList = snapshot.documents.mapNotNull { messageRoomSnapshot ->
                            messageRoomSnapshot.toObject(DataClassMessageRoom::class.java)
                        }
                        trySend(ResponseMessage.Success(
                            successMessage = "Success",
                            messageRoomList = messageRoomList
                        ))
                    }
                }

            awaitClose { messageRoomListener.remove() }
        } else {
            trySend(ResponseMessage.Failed("Invalid Session"))
            return@callbackFlow
        }
    }.flowOn(Dispatchers.IO)

    fun getMessageBubble(messageRoomId: String): Flow<ResponseMessage> = callbackFlow {
        val messageBubbleListener = firebaseFirestore
            .collection(messageRoomCollection)
            .document(messageRoomId)
            .collection(messageBubbleCollection)
            .orderBy("messageBubbleTimeStamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(ResponseMessage.Failed(error.message.toString().capitalizeEachWord()))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val messageBubbleList = snapshot.documents.mapNotNull { messageBubbleSnapshot ->
                        messageBubbleSnapshot.toObject(DataClassMessageBubble::class.java)
                    }
                    trySend(ResponseMessage.Success(
                        successMessage = "Success",
                        messageBubbleList = messageBubbleList
                    ))
                }
            }

        awaitClose { messageBubbleListener.remove() }
    }.flowOn(Dispatchers.IO)

    fun sendMessageBubble(
        messageRoomId: String,
        messageBubbleImage: String?,
        messageBubbleText: String
    ): Flow<ResponseMessage> = flow {
        try {
            val currentUser = firebaseAuth.currentUser

            if (messageBubbleText.isBlank()) {
                emit(ResponseMessage.Failed("Message Cannot Be Empty"))
                return@flow
            }

            if (currentUser != null) {
                val messageBubbleId = firebaseFirestore
                    .collection(messageRoomCollection)
                    .document(messageRoomId)
                    .collection(messageBubbleCollection)
                    .document()
                    .id

                val messageBubbleData = DataClassMessageBubble(
                    messageBubbleId = messageBubbleId,
                    messageBubbleOwner = currentUser.uid,
                    messageBubbleImage = messageBubbleImage,
                    messageBubbleText = messageBubbleText,
                    messageBubbleTimeStamp = null
                )

                firebaseFirestore
                    .collection(messageRoomCollection)
                    .document(messageRoomId)
                    .collection(messageBubbleCollection)
                    .document(messageBubbleId)
                    .set(messageBubbleData)
                    .await()

                val messageRoomData = hashMapOf(
                    "messageRoomText" to messageBubbleText,
                    "messageRoomTimeStamp" to FieldValue.serverTimestamp()
                )

                firebaseFirestore
                    .collection(messageRoomCollection)
                    .document(messageRoomId)
                    .set(messageRoomData, SetOptions.merge())
                    .await()

                emit(ResponseMessage.Success("Message Has Been Sent"))
            }
        } catch (e: Exception) {
            emit(ResponseMessage.Failed(e.message.toString().capitalizeEachWord()))
        }
    }.flowOn(Dispatchers.IO)
}