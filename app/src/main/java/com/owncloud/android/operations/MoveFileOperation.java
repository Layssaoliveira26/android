/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2021 Tobias Kaminsky <tobias@kaminsky.me>
 * SPDX-FileCopyrightText: 2019 Andy Scherzinger <info@andy-scherzinger.de>
 * SPDX-FileCopyrightText: 2015 ownCloud Inc.
 * SPDX-FileCopyrightText: 2015 María Asensio Valverde <masensio@solidgear.es>
 * SPDX-FileCopyrightText: 2014 David A. Velasco <dvelasco@solidgear.es>
 * SPDX-License-Identifier: GPL-2.0-only AND (AGPL-3.0-or-later OR GPL-2.0-only)
 */
package com.owncloud.android.operations;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.datamodel.OCFile;
import com.owncloud.android.lib.common.OwnCloudClient;
import com.owncloud.android.lib.common.operations.RemoteOperationResult;
import com.owncloud.android.lib.common.operations.RemoteOperationResult.ResultCode;
import com.owncloud.android.lib.resources.files.MoveFileRemoteOperation;

/**
 * Operation moving an {@link OCFile} to a different folder.
 */
public class MoveFileOperation extends RelocateFileOperation {

    /**
     * Constructor
     *
     * @param srcPath          Remote path of the {@link OCFile} to move.
     * @param targetParentPath Path to the folder where the file will be moved into.
     */
    public MoveFileOperation(String srcPath, String targetParentPath, FileDataStorageManager storageManager) {
        super(srcPath, targetParentPath, storageManager);
    }

    @Override
    protected ResultCode getIntoDescendantResultCode() {
        return ResultCode.INVALID_MOVE_INTO_DESCENDANT;
    }

    @Override
    protected RemoteOperationResult executeRemote(OwnCloudClient client, String targetPath) {
        return new MoveFileRemoteOperation(srcPath, targetPath, false).execute(client);
    }

    // TODO handle ResultCode.PARTIAL_MOVE_DONE in client Activity, for the moment
    @Override
    protected void applyLocally(OCFile file, String targetPath) {
        getStorageManager().moveLocalFile(file, targetPath, targetParentPath);
    }
}
