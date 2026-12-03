/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2020-2021 Tobias Kaminsky <tobias@kaminsky.me>
 * SPDX-FileCopyrightText: 2015 ownCloud Inc.
 * SPDX-FileCopyrightText: 2015 David A. Velasco <dvelasco@solidgear.es>
 * SPDX-License-Identifier: GPL-2.0-only AND (AGPL-3.0-or-later OR GPL-2.0-only)
 */
package com.owncloud.android.operations;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.lib.common.OwnCloudClient;
import com.owncloud.android.lib.common.operations.RemoteOperationResult;
import com.owncloud.android.lib.resources.shares.OCShare;
import com.owncloud.android.lib.resources.shares.UpdateShareRemoteOperation;

/**
 * Updates an existing public share for a given file
 */
public class UpdateShareViaLinkOperation extends UpdateShareOperation {
    private String password;
    private Boolean hideFileDownload;
    private long expirationDateInMillis;
    private final long shareId;
    private String label;

    public UpdateShareViaLinkOperation(long shareId, FileDataStorageManager storageManager) {
        super(storageManager);

        expirationDateInMillis = 0;
        this.shareId = shareId;
    }

    @Override
    protected RemoteOperationResult run(OwnCloudClient client) {
        OCShare publicShare = getStorageManager().getShareById(shareId);
        return updateRemoteShare(client, publicShare);
    }

    @Override
    protected void configureUpdate(UpdateShareRemoteOperation updateOp) {
        updateOp.setPassword(password);
        updateOp.setExpirationDate(expirationDateInMillis);
        updateOp.setHideFileDownload(hideFileDownload);
        updateOp.setLabel(label);
    }

    @Override
    protected void onShareUpdated(OCShare updatedShare) {
        // the share is read back from the server because the password must not be saved locally
        getStorageManager().saveShare(updatedShare);
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setHideFileDownload(Boolean hideFileDownload) {
        this.hideFileDownload = hideFileDownload;
    }

    public void setExpirationDateInMillis(long expirationDateInMillis) {
        this.expirationDateInMillis = expirationDateInMillis;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
