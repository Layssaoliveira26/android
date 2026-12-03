/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.utils.extensions

import android.content.Context
import androidx.core.view.isVisible
import com.nextcloud.android.common.ui.theme.utils.ColorRole
import com.nextcloud.utils.thumbnail.ThumbnailArguments
import com.nextcloud.utils.thumbnail.ThumbnailGenerator
import com.owncloud.android.R
import com.owncloud.android.databinding.FileActionsBottomSheetBinding
import com.owncloud.android.datamodel.OCFile
import com.owncloud.android.utils.theme.ViewThemeUtils

fun FileActionsBottomSheetBinding.showHeaderOrLoading(isLoading: Boolean, viewThemeUtils: ViewThemeUtils) {
    bottomSheetLoading.isVisible = isLoading
    bottomSheetHeader.isVisible = !isLoading
    if (isLoading) {
        viewThemeUtils.platform.colorCircularProgressBar(bottomSheetLoading, ColorRole.PRIMARY)
    }
}

fun FileActionsBottomSheetBinding.showFileThumbnail(file: OCFile, thumbnailGenerator: ThumbnailGenerator) {
    thumbnailGenerator.setThumbnail(
        file,
        thumbnailLayout.thumbnail,
        ThumbnailArguments.withShimmer(thumbnailLayout.thumbnailShimmer)
    )
}

fun FileActionsBottomSheetBinding.showMultipleFilesThumbnail(context: Context, viewThemeUtils: ViewThemeUtils) {
    val drawable = viewThemeUtils.platform.tintDrawable(context, R.drawable.file_multiple, ColorRole.PRIMARY)
    thumbnailLayout.thumbnail.setImageDrawable(drawable)
}
