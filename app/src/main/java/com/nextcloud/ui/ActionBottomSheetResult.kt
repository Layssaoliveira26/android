/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.ui

import androidx.annotation.IdRes
import androidx.core.os.bundleOf
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.LifecycleOwner

/**
 * Fragment result contract used by action bottom sheets to report the id of the action chosen by the user.
 *
 * A result is delivered at most once: the listener is cleared after the first action.
 */
object ActionBottomSheetResult {
    private const val REQUEST_KEY = "REQUEST_KEY_ACTION"
    private const val RESULT_KEY_ACTION_ID = "RESULT_KEY_ACTION_ID"
    private const val NO_ACTION_ID = -1

    fun listen(fragmentManager: FragmentManager, lifecycleOwner: LifecycleOwner, onAction: (actionId: Int) -> Unit) {
        fragmentManager.setFragmentResultListener(REQUEST_KEY, lifecycleOwner) { _, result ->
            @IdRes val actionId = result.getInt(RESULT_KEY_ACTION_ID, NO_ACTION_ID)
            if (actionId != NO_ACTION_ID) {
                onAction(actionId)
            }
        }
    }

    fun deliver(fragmentManager: FragmentManager, @IdRes actionId: Int) {
        fragmentManager.setFragmentResult(REQUEST_KEY, bundleOf(RESULT_KEY_ACTION_ID to actionId))
        fragmentManager.clearFragmentResultListener(REQUEST_KEY)
    }
}
