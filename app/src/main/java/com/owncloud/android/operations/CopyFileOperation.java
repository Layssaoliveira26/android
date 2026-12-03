/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2021 Tobias Kaminsky <tobias@kaminsky.me>
 * SPDX-FileCopyrightText: 2019 Andy Scherzinger <info@andy-scherzinger.de>
 * SPDX-FileCopyrightText: 2012-2014 ownCloud Inc.
 * SPDX-FileCopyrightText: 2014 Jorge Antonio Diaz-Benito Soriano <jorge.diazbenitosoriano@gmail.com>
 * SPDX-License-Identifier: GPL-2.0-only AND (AGPL-3.0-or-later OR GPL-2.0-only)
 */
package com.owncloud.android.operations;

import com.owncloud.android.datamodel.FileDataStorageManager;
import com.owncloud.android.datamodel.OCFile;
import com.owncloud.android.lib.common.OwnCloudClient;
import com.owncloud.android.lib.common.operations.RemoteOperationResult;
import com.owncloud.android.lib.common.operations.RemoteOperationResult.ResultCode;
import com.owncloud.android.lib.resources.files.CopyFileRemoteOperation;

/**
 * Operation copying an {@link OCFile} to a different folder.
 *
 * @author David A. Velasco
 */
public class CopyFileOperation extends RelocateFileOperation {

    /**
     * Constructor
     *
     * @param srcPath          Remote path of the {@link OCFile} to move.
     * @param targetParentPath Path to the folder where the file will be copied into.
     */
    public CopyFileOperation(String srcPath, String targetParentPath, FileDataStorageManager storageManager) {
        super(srcPath, targetParentPath, storageManager);
    }

    @Override
    protected ResultCode getIntoDescendantResultCode() {
        return ResultCode.INVALID_COPY_INTO_DESCENDANT;
    }

    /**
     * Auto renames the copy when it would replace the source, to allow copying a file into its own folder.
     */
    @Override
    protected String resolveTargetPath(OwnCloudClient client, OCFile file, String targetPath) {
        if (!targetPath.equals(srcPath)) {
            return targetPath;
        }

        String renamedPath = targetPath;
        if (file.isFolder()) {
            renamedPath = targetParentPath + file.getFileName();
        }
        renamedPath = UploadFileOperation.getNewAvailableRemotePath(client, renamedPath, null, false);

        if (file.isFolder()) {
            renamedPath += OCFile.PATH_SEPARATOR;
        }
        return renamedPath;
    }

    @Override
    protected RemoteOperationResult executeRemote(OwnCloudClient client, String targetPath) {
        return new CopyFileRemoteOperation(srcPath, targetPath, false).execute(client);
    }

    // TODO handle ResultCode.PARTIAL_COPY_DONE in client Activity, for the moment
    @Override
    protected void applyLocally(OCFile file, String targetPath) {
        getStorageManager().copyLocalFile(file, targetPath);
    }
}
