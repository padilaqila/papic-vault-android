package com.papic.vault

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.papic.vault.core.crypto.Bip39MnemonicEngine
import com.papic.vault.core.crypto.EncryptedBlobStore
import com.papic.vault.core.datastore.VaultHeaderStore
import com.papic.vault.core.session.VaultSessionManager

class PapicVaultApplication : Application() {

    lateinit var sessionManager: VaultSessionManager
        private set

    override fun onCreate() {
        super.onCreate()
        val headerStore = VaultHeaderStore(this)
        val bip39 = Bip39MnemonicEngine.fromContext(this)
        val blobStore = EncryptedBlobStore(this)

        sessionManager = VaultSessionManager(
            context = this,
            headerStore = headerStore,
            bip39 = bip39,
            blobStore = blobStore
        )

        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) {
                sessionManager.onAppBackgrounded()
            }
        })
    }
}
