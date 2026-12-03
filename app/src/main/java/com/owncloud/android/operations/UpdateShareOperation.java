/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.operations;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.lib.common.OwnCloudClient;
import com.owncloud.android.lib.common.operations.RemoteOperationResult;
import com.owncloud.android.lib.resources.shares.GetShareRemoteOperation;
import com.owncloud.android.lib.resources.shares.OCShare;
import com.owncloud.android.lib.resources.shares.UpdateShareRemoteOperation;
import com.owncloud.android.operations.common.SyncOperation;

/**
 * Base for operations that change an existing share on the server and then read it back.
 * <p>
 * Subclasses choose which fields are sent in {@link #configureUpdate(UpdateShareRemoteOperation)} and how the
 * share returned by the server is stored in {@link #onShareUpdated(OCShare)}.
 */
public abstract class UpdateShareOperation extends SyncOperation {

    protected UpdateShareOperation(FileDataStorageManager storageManager) {
        super(storageManager);
    }

    /**
     * Sends the update for the given share and, when it succeeds, fetches the updated share from the server.
     *
     * @return the result of the update when it fails, otherwise the result of the fetch
     */
    protected RemoteOperationResult updateRemoteShare(OwnCloudClient client, OCShare share) {
        UpdateShareRemoteOperation updateOperation = new UpdateShareRemoteOperation(share.getRemoteId());
        configureUpdate(updateOperation);
        RemoteOperationResult result = updateOperation.execute(client);

        if (!result.isSuccess()) {
            return result;
        }

        result = new GetShareRemoteOperation(share.getRemoteId()).execute(client);
        if (result.isSuccess()) {
            onShareUpdated((OCShare) result.getData().get(0));
        }

        return result;
    }

    protected abstract void configureUpdate(UpdateShareRemoteOperation updateOperation);

    protected abstract void onShareUpdated(OCShare updatedShare);
}
