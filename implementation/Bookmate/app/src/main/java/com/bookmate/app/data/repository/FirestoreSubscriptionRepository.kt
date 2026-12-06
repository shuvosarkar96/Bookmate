package com.bookmate.app.data.repository

import com.bookmate.app.domain.model.CodeRequestResult
import com.bookmate.app.domain.model.Plan
import com.bookmate.app.domain.model.RedeemError
import com.bookmate.app.domain.model.RedeemException
import com.bookmate.app.domain.model.Subscription
import com.bookmate.app.domain.repository.SubscriptionRepository
import com.bookmate.app.util.endSubscription
import com.bookmate.app.util.isValidRedeemCode
import com.bookmate.app.util.nextEndDate
import com.bookmate.app.util.normalizeRedeemCode
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

@Singleton
class FirestoreSubscriptionRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : SubscriptionRepository {

    override suspend fun getPlan(): Result<Plan?> = safeCall {
        val doc = firestore.collection("config").document("plan").get().await()
        if (!doc.exists()) return@safeCall null
        Plan(
            name = doc.getString("name").orEmpty(),
            price = doc.getDouble("price") ?: 0.0,
            priceLabel = doc.getString("priceLabel").orEmpty(),
            periodDays = doc.getLong("periodDays")?.toInt() ?: 30
        )
    }

    override suspend fun getMySubscription(): Result<Subscription?> = safeCall {
        val uid = auth.currentUser?.uid ?: return@safeCall null
        readSubscription(uid)
    }

    override suspend fun redeemCode(code: String): Result<Subscription> = safeCall {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        val id = normalizeRedeemCode(code)
        if (!isValidRedeemCode(id)) throw RedeemException(RedeemError.INVALID)
        val codeRef = firestore.collection("redeemCodes").document(id)
        // The rules let a Member read only a code that belongs to their own account.
        // A missing code and someone else's code are both "permission denied": invalid.
        val codeDoc = try {
            codeRef.get().await()
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                throw RedeemException(RedeemError.INVALID)
            }
            throw e
        }
        if (!codeDoc.exists()) throw RedeemException(RedeemError.INVALID)
        if (codeDoc.getString("status") != "unused") throw RedeemException(RedeemError.USED)
        val now = System.currentTimeMillis()
        if (codeDoc.getTimestamp("expiresAt").toMillis() <= now) throw RedeemException(RedeemError.EXPIRED)
        val periodDays = codeDoc.getLong("periodDays")?.toInt()
            ?: throw RedeemException(RedeemError.INVALID)

        val current = readSubscription(uid)
        val endMillis = nextEndDate(current, periodDays, now)
        val startMillis = if (current != null && current.isActive(now)) current.startDate else now
        // One batched write: the rules accept the subscription only together with the used code.
        val batch = firestore.batch()
        batch.update(
            codeRef,
            mapOf(
                "status" to "used",
                "usedBy" to uid,
                "usedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            firestore.collection("subscriptions").document(uid),
            mapOf(
                "userId" to uid,
                "startDate" to Timestamp(Date(startMillis)),
                "endDate" to Timestamp(Date(endMillis)),
                "status" to Subscription.STATUS_ACTIVE,
                "startedBy" to "code",
                "codeId" to id,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        try {
            batch.commit().await()
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                throw RedeemException(RedeemError.INVALID)
            }
            throw e
        }
        Subscription(
            userId = uid,
            startDate = startMillis,
            endDate = endMillis,
            status = Subscription.STATUS_ACTIVE,
            startedBy = "code"
        )
    }

    override suspend fun requestCode(): Result<CodeRequestResult> = safeCall {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        val ref = firestore.collection("codeRequests").document(uid)
        val existing = ref.get().await()
        when {
            !existing.exists() -> {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "status" to "pending",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                CodeRequestResult.SENT
            }
            existing.getString("status") == "pending" -> CodeRequestResult.ALREADY_PENDING
            else -> {
                ref.update(
                    mapOf(
                        "status" to "pending",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                CodeRequestResult.SENT
            }
        }
    }

    override suspend fun cancelSubscription(): Result<Subscription> = safeCall {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        val current = readSubscription(uid) ?: error("No subscription to cancel")
        val ended = endSubscription(current)
        // The rules accept this update only from active to ended, with an end date that is not later.
        firestore.collection("subscriptions").document(uid).update(
            mapOf(
                "status" to ended.status,
                "endDate" to Timestamp(Date(ended.endDate)),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        ended
    }

    private suspend fun readSubscription(uid: String): Subscription? {
        val doc = firestore.collection("subscriptions").document(uid).get().await()
        if (!doc.exists()) return null
        return Subscription(
            userId = uid,
            startDate = doc.getTimestamp("startDate").toMillis(),
            endDate = doc.getTimestamp("endDate").toMillis(),
            status = doc.getString("status").orEmpty(),
            startedBy = doc.getString("startedBy").orEmpty()
        )
    }

    private fun Timestamp?.toMillis(): Long = this?.toDate()?.time ?: 0L

    private inline fun <T> safeCall(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
