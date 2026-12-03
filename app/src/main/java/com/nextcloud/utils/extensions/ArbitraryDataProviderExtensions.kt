/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.utils.extensions

import com.nextcloud.client.account.User
import com.owncloud.android.datamodel.ArbitraryDataProvider
import com.owncloud.android.utils.EncryptionUtils

/**
 * True when both the end-to-end encryption certificate and private key of [user] are stored on this device.
 */
fun ArbitraryDataProvider.hasEndToEndEncryptionKeys(user: User?): Boolean =
    getValue(user, EncryptionUtils.CERTIFICATE).isNotEmpty() &&
        getValue(user, EncryptionUtils.PRIVATE_KEY).isNotEmpty()
