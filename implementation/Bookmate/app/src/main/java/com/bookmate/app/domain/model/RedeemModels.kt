package com.bookmate.app.domain.model

/** Why a redeem code could not be used. */
enum class RedeemError { INVALID, USED, EXPIRED }

/** Carried in a failed Result when a redeem code cannot be used. */
class RedeemException(val error: RedeemError) : Exception(error.name)

/** What happened when a Member asked the owners for a code. */
enum class CodeRequestResult { SENT, ALREADY_PENDING }
