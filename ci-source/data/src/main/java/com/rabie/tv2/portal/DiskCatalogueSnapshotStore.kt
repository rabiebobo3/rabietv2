package com.rabie.tv2.portal

import com.google.gson.JsonParser;
import java.io.*;
import java.security.MessageDigest;

/** Persistent catalogue snapshots only. File names are hashes, never MAC/URLs/tokens.
 * Download/assembly failure never invokes commit. A failed write preserves the old file. */
class DiskCatalogueSnapshotStore(private val directory: File) : CatalogueSnapshotStore() {
    private val loaded = HashSet<CatalogueCacheKey>()
    private fun file(key: CatalogueCacheKey): File {
        val raw = ByteArrayOutputStream()
        DataOutputStream(raw).use { out ->
            for (s in listOf(key.session.source,key.session.api,key.session.mac,key.route.branch.name,key.route.group,key.route.movie,key.route.season)) {
                val bytes=s.toByteArray(Charsets.UTF_8);out.writeInt(bytes.size);out.write(bytes)
            }
        }
        val hash=MessageDigest.getInstance("SHA-256").digest(raw.toByteArray()).joinToString(""){"%02x".format(it.toInt() and 255)}
        return File(directory,"$hash.snapshot")
    }
    private fun load(key: CatalogueCacheKey) {
        if (!loaded.add(key)) return
        val target=file(key);val backup=File(target.path+".bak")
        if (!target.exists() && backup.exists()) backup.renameTo(target)
        try {
            require(target.isFile && target.length() <= 17_000_000)
            DataInputStream(BufferedInputStream(FileInputStream(target))).use { input ->
                require(input.readUTF()=="PORTAL_CATALOGUE_1")
                val time=input.readLong();require(time>=0)
                val count=input.readInt();require(count in 0..100000)
                val records=ArrayList<String>();var bytes=0L
                repeat(count) {
                    val size=input.readInt();require(size in 0..16_000_000);bytes+=size;require(bytes<=16_000_000)
                    val buffer=ByteArray(size);input.readFully(buffer)
                    val record=String(buffer,Charsets.UTF_8);require(JsonParser.parseString(record).isJsonObject);records.add(record)
                }
                require(input.read()==-1)
                super.commit(CatalogueSnapshot(key,time,records))
            }
        } catch (_: Exception) { /* invalid/missing file is a miss, not a successful empty snapshot */ }
    }
    @Synchronized override fun previous(key: CatalogueCacheKey): CatalogueSnapshot? { load(key);return super.previous(key) }
    @Synchronized override fun fresh(key: CatalogueCacheKey, now: Long, ttl: Long): CatalogueSnapshot? { load(key);return super.fresh(key,now,ttl) }
    @Synchronized override fun commit(snapshot: CatalogueSnapshot) {
        require(snapshot.savedAt>=0 && snapshot.records.size<=100000)
        require(directory.isDirectory || directory.mkdirs())
        val target=file(snapshot.key);val backup=File(target.path+".bak")
        val temp=File.createTempFile("snapshot-",".part",directory)
        try {
            FileOutputStream(temp).use { stream ->
                val out=DataOutputStream(BufferedOutputStream(stream))
                out.writeUTF("PORTAL_CATALOGUE_1");out.writeLong(snapshot.savedAt);out.writeInt(snapshot.records.size)
                var total=0L
                for (record in snapshot.records) {
                    require(JsonParser.parseString(record).isJsonObject)
                    val bytes=record.toByteArray(Charsets.UTF_8);total+=bytes.size;require(total<=16_000_000)
                    out.writeInt(bytes.size);out.write(bytes)
                }
                out.flush();stream.fd.sync()
            }
            if (!target.exists() && backup.exists() && !backup.renameTo(target)) throw IOException("Recovery failed")
            if (backup.exists() && !backup.delete()) throw IOException("Backup cleanup failed")
            if (target.exists() && !target.renameTo(backup)) throw IOException("Backup failed")
            if (!temp.renameTo(target)) { backup.renameTo(target);throw IOException("Commit failed") }
            backup.delete();loaded.add(snapshot.key);super.commit(snapshot)
        } finally { temp.delete() }
    }
}
