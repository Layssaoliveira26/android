/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.operations;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.datamodel.OCFile;
import com.owncloud.android.lib.common.OwnCloudClient;
import com.owncloud.android.lib.common.operations.RemoteOperationResult;
import com.owncloud.android.lib.common.operations.RemoteOperationResult.ResultCode;
import com.owncloud.android.operations.common.SyncOperation;

/**
 * Base for operations that place an {@link OCFile} into another folder on the server and then mirror the change in
 * the local database.
 * <p>
 * The validation of the target folder, the lookup of the source file and the computation of the target path are
 * shared; subclasses provide the remote call and the local update.
 */
public abstract class RelocateFileOperation extends SyncOperation {

    protected final String srcPath;
    protected final String targetParentPath;

    /**
     * @param srcPath          Remote path of the {@link OCFile} to relocate.
     * @param targetParentPath Path to the folder where the file will be placed.
     */
    protected RelocateFileOperation(String srcPath, String targetParentPath, FileDataStorageManager storageManager) {
        super(storageManager);

        this.srcPath = srcPath;
        this.targetParentPath = targetParentPath.endsWith(OCFile.PATH_SEPARATOR)
            ? targetParentPath
            : targetParentPath + OCFile.PATH_SEPARATOR;
    }

    @Override
    protected RemoteOperationResult run(OwnCloudClient client) {
        if (targetParentPath.startsWith(srcPath)) {
            return new RemoteOperationResult(getIntoDescendantResultCode());
        }
        OCFile file = getStorageManager().getFileByPath(srcPath);
        if (file == null) {
            return new RemoteOperationResult(ResultCode.FILE_NOT_FOUND);
        }

        String targetPath = resolveTargetPath(client, file, buildTargetPath(file));
        RemoteOperationResult result = executeRemote(client, targetPath);

        if (result.isSuccess()) {
            applyLocally(file, targetPath);
        }

        return result;
    }

    /**
     * Path of the file inside the target folder; folders end with {@link OCFile#PATH_SEPARATOR}.
     */
    protected String buildTargetPath(OCFile file) {
        String targetPath = targetParentPath + file.getFileName();
        if (file.isFolder()) {
            targetPath += OCFile.PATH_SEPARATOR;
        }
        return targetPath;
    }

    /**
     * Hook to adjust the target path before the remote call. Keeps it unchanged by default.
     */
    protected String resolveTargetPath(OwnCloudClient client, OCFile file, String targetPath) {
        return targetPath;
    }

    /**
     * Result code returned when the target folder is the source folder itself or one of its descendants.
     */
    protected abstract ResultCode getIntoDescendantResultCode();

    protected abstract RemoteOperationResult executeRemote(OwnCloudClient client, String targetPath);

    protected abstract void applyLocally(OCFile file, String targetPath);
}
