package com.example.aidlserver

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.Process
import android.util.Log

class RemoteService : Service() {
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate")
    }

    override fun onBind(intent: Intent): IBinder {
        Log.d(TAG, "onBind")
        return binder
    }

    private val binder = object : IRemoteService.Stub() {
        override fun basicTypes(
            anInt: Int,
            aLong: Long,
            aBoolean: Boolean,
            aFloat: Float,
            aDouble: Double,
            aString: String?
        ) {
            Log.d(TAG, "basicTypes")
        }

        override fun getPid(): Int {
            return Process.myPid()
        }

        override fun sum(a: Int, b: Int): Int {
            return a + b
        }


    }

    companion object {
        const val TAG = "RemoteService"
    }
}