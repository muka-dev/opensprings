package de.opensprings.app.android

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.room3.Room
import de.connect2x.sqlitenity.encrypted.driver.EncryptedSQLiteDriver
import de.connect2x.sqlitenity.encrypted.driver.EncryptionKey
import de.connect2x.trixnity.client.MediaStoreModule
import de.connect2x.trixnity.client.RepositoriesModule
import de.connect2x.trixnity.client.media.inMemory
import de.connect2x.trixnity.client.store.repository.room.TrixnityRoomDatabase
import de.connect2x.trixnity.client.store.repository.room.room
import de.opensprings.app.Storage
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val DATABASE = "spring.db"
private const val KEY_FILE = "spring.key"
private const val KEYSTORE_ALIAS = "opensprings-database"
private const val AES_GCM = "AES/GCM/NoPadding"

/**
 * Ablage auf dem Gerät: Sitzung, Schlüssel und Verlauf liegen in einer verschlüsselten Datenbank.
 * Das Passwort wird nie gespeichert, nur das Zugangszeichen des Brunnens, und das liegt in dieser Datenbank.
 */
fun deviceStorage(context: Context) = Storage(
    RepositoriesModule.room(
        Room.databaseBuilder<TrixnityRoomDatabase>(context, DATABASE)
            .setDriver(EncryptedSQLiteDriver(EncryptionKey(databaseKey(context))))
    ),
    MediaStoreModule.inMemory(),
)

/** Löscht Datenbank und Datenbankschlüssel, zum Beispiel beim Abmelden. */
fun forgetDevice(context: Context) {
    context.deleteDatabase(DATABASE)
    File(context.filesDir, KEY_FILE).delete()
}

/**
 * Der Schlüssel der Datenbank: 32 Zufallsbytes. Auf der Platte liegt er nur verschlüsselt,
 * und zwar mit einem Schlüssel aus dem Android Keystore, der das Gerät nicht verlassen kann.
 */
private fun databaseKey(context: Context): ByteArray {
    val file = File(context.filesDir, KEY_FILE)
    val wrapping = keystoreKey()
    if (file.exists()) {
        runCatching {
            val stored = file.readBytes()
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.DECRYPT_MODE, wrapping, GCMParameterSpec(128, stored, 0, 12))
            return cipher.doFinal(stored, 12, stored.size - 12)
        }
    }
    // Kein oder kein lesbarer Schlüssel: Eine alte Datenbank wäre damit nicht mehr zu öffnen, also neu anfangen.
    context.deleteDatabase(DATABASE)
    val key = ByteArray(EncryptionKey.EncryptedHeader.SIZE).also { SecureRandom().nextBytes(it) }
    val cipher = Cipher.getInstance(AES_GCM)
    cipher.init(Cipher.ENCRYPT_MODE, wrapping)
    file.writeBytes(cipher.iv + cipher.doFinal(key))
    return key
}

private fun keystoreKey(): SecretKey {
    val keystore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    (keystore.getKey(KEYSTORE_ALIAS, null) as? SecretKey)?.let { return it }
    return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
        init(
            KeyGenParameterSpec.Builder(KEYSTORE_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        generateKey()
    }
}
