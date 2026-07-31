package app.vidown.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import app.vidown.data.db.DownloadDao
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var downloadDao: DownloadDao

    @Inject
    lateinit var dataStore: DataStore<Preferences>

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val autoResumeBoot = dataStore.data.map { preferences ->
                    preferences[booleanPreferencesKey("auto_resume_boot")] ?: true
                }.first()

                if (autoResumeBoot) {
                    val activeDownloads = downloadDao.getActiveDownloads().first()
                    val hasPending = activeDownloads.any {
                        it.status == app.vidown.data.model.DownloadStatus.QUEUED ||
                        it.status == app.vidown.data.model.DownloadStatus.PAUSED
                    }

                    if (hasPending) {
                        val serviceIntent = Intent(context, DownloadService::class.java)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startForegroundService(serviceIntent)
                        } else {
                            context.startService(serviceIntent)
                        }
                    }
                }
            } catch (ignored: Exception) {
            } finally {
                pendingResult.finish()
            }
        }
    }
}
