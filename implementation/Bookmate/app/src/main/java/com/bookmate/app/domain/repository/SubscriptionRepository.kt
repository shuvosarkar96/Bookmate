package com.bookmate.app.domain.repository

import com.bookmate.app.domain.model.CodeRequestResult
import com.bookmate.app.domain.model.Plan
import com.bookmate.app.domain.model.Subscription

interface SubscriptionRepository {
    /** The plan from config/plan, or null if it does not exist. */
    suspend fun getPlan(): Result<Plan?>

    /** The signed-in Member's subscription, or null if they never subscribed. */
    suspend fun getMySubscription(): Result<Subscription?>

    /**
     * Redeems a code for the signed-in Member: creates or extends their subscription.
     * A code that cannot be used fails with a [com.bookmate.app.domain.model.RedeemException].
     */
    suspend fun redeemCode(code: String): Result<Subscription>

    /** Asks the owners for a redeem code. There is one open request per account. */
    suspend fun requestCode(): Result<CodeRequestResult>

    /**
     * Ends the signed-in Member's own subscription now. Premium access stops at once.
     * The Member can subscribe again later with a new redeem code.
     */
    suspend fun cancelSubscription(): Result<Subscription>
}