package io.appfactory.ironrack.platform

import android.app.Activity

interface InAppReviewHelper {
    fun requestReviewIfEligible(activity: Activity)
}
