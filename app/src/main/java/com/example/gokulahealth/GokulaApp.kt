package com.example.gokulahealth

import android.app.Application
import com.example.gokulahealth.data.db.AppDatabase

class GokulaApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
}