package com.example.aidlclient

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.os.RemoteException
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.aidlclient.ui.theme.AIDLSampleTheme
import com.example.aidlserver.IRemoteService
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIDLSampleTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Button(
                        onClick = {
                            if (isBound) {
                                unbindRemoteService()
                            } else {
                                bindRemoteService()
                            }
                        },
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        val str = if (isBound) {
                            "Unbind Service"
                        } else {
                            "Bind Service"
                        }
                        Text(text = str)
                    }
                }
            }
        }
    }

    private fun bindRemoteService() {
        val intent = Intent().apply {
            action = "com.example.aidlserver.RemoteService"
            `package` = "com.example.aidlserver"
        }
        bindService(intent, mConnection, BIND_AUTO_CREATE)
    }

    private fun unbindRemoteService() {
        unbindService(mConnection)
        iRemoteService = null
        isBound = false
    }


    private var iRemoteService: IRemoteService? = null

    private var isBound by mutableStateOf(false)

    private val mConnection = object : ServiceConnection {
        override fun onServiceConnected(
            name: ComponentName?,
            service: IBinder?
        ) {
            Log.d(TAG, "onServiceConnected")
            iRemoteService = IRemoteService.Stub.asInterface(service)
            try {
                val a = Random.nextInt(1, 10)
                val b = Random.nextInt(1, 10)
                val res = iRemoteService?.sum(a, b)
                val log = "a = $a , b = $b , res = $res"
                Log.d(TAG, log)
                Toast.makeText(this@MainActivity, log, Toast.LENGTH_SHORT).show()
                isBound = true
            } catch (e: RemoteException) {
                e.printStackTrace()
            }

        }

        // unbindService 后该回调不会执行，除非 Service crash 或被 kill 了
        override fun onServiceDisconnected(name: ComponentName?) {
            Log.d(TAG, "onServiceDisconnected")
            iRemoteService = null
            isBound = false
        }

    }

    companion object {
        const val TAG = "ClientActivity"
    }
}
