/*
 * This file is part of Proton Core and is licensed under the GNU General Public License,
 * either version 3 of the License or (at your option) any later version.
 */
package me.proton.core.drive.documentsprovider.domain.usecase

internal suspend fun readStreamingVideoRange(
    offset: Long,
    size: Int,
    length: Long,
    destination: ByteArray,
    read: suspend (Long, Int) -> ByteArray,
): Int {
    require(offset >= 0 && size in 0..destination.size && length >= 0) { "Invalid video read range" }
    if (offset >= length) return 0

    val count = minOf(size.toLong(), length - offset).toInt()
    var copied = 0
    while (copied < count) {
        val remaining = count - copied
        val bytes = read(offset + copied, remaining)
        check(bytes.size in 1..remaining) { "Invalid partial video read" }
        bytes.copyInto(destination, destinationOffset = copied)
        copied += bytes.size
    }
    return copied
}
