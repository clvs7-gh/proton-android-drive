/*
 * This file is part of Proton Core and is licensed under the GNU General Public License,
 * either version 3 of the License or (at your option) any later version.
 */
package me.proton.core.drive.documentsprovider.domain.usecase

import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import android.os.ParcelFileDescriptor
import android.os.ProxyFileDescriptorCallback
import android.os.storage.StorageManager
import android.system.ErrnoException
import android.system.OsConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import me.proton.core.drive.documentsprovider.domain.entity.DocumentId
import me.proton.core.drive.link.domain.extension.revisionUid
import me.proton.core.drive.link.domain.provider.ProtonSdkClientProvider
import me.proton.core.drive.volume.domain.entity.Volume
import me.proton.drive.sdk.FileDownloader
import me.proton.drive.sdk.ProtonDriveClient
import me.proton.drive.sdk.entity.FileDownloaderRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenStreamingVideo @Inject constructor(
    @ApplicationContext private val context: Context,
    private val withDriveLinkFile: WithDriveLinkFile,
    private val clients: ProtonSdkClientProvider,
) {
    suspend operator fun invoke(documentId: DocumentId, mode: String): ParcelFileDescriptor =
        withDriveLinkFile(documentId) { userId, file ->
            require(mode == "r" && file.volumeType == Volume.Type.REGULAR && file.mimeType.startsWith("video/"))
            val client = clients.getOrCreate(userId, file.volumeType).getOrThrow() as ProtonDriveClient
            val revision = file.link.revisionUid(file.volumeId)
            val downloader = client.downloader(FileDownloaderRequest(revisionUid = revision, noWaiting = true)) as FileDownloader
            val readThread = HandlerThread("DriveVideoRead")

            try {
                val length = withTimeout(ReadTimeoutMs) { downloader.rangeLength() }
                val callback = object : ProxyFileDescriptorCallback() {
                    override fun onGetSize(): Long = length

                    override fun onRead(offset: Long, size: Int, data: ByteArray): Int {
                        return try {
                            runBlocking(Dispatchers.IO) {
                                withTimeout(ReadTimeoutMs) {
                                    readStreamingVideoRange(offset, size, length, data, downloader::readRange)
                                }
                            }
                        } catch (error: Exception) {
                            throw ErrnoException("read", OsConstants.EIO, error)
                        }
                    }

                    override fun onRelease() {
                        try {
                            downloader.close()
                        } finally {
                            readThread.quitSafely()
                        }
                    }
                }
                readThread.start()
                requireNotNull(context.getSystemService(StorageManager::class.java))
                    .openProxyFileDescriptor(ParcelFileDescriptor.MODE_READ_ONLY, callback, Handler(readThread.looper))
            } catch (error: Throwable) {
                readThread.quitSafely()
                try {
                    downloader.close()
                } catch (closeError: Exception) {
                    error.addSuppressed(closeError)
                }
                throw error
            }
        }

    companion object {
        const val StreamQueryParameter = "streamVideo"
        private const val ReadTimeoutMs = 60_000L
    }
}
