package com.example.dsy1105_005d

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.dsy1105_005d.data.local.AppDatabase
import com.example.dsy1105_005d.data.local.dao.UserDao
import com.example.dsy1105_005d.data.local.entity.UserEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UserDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var userDao: UserDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        userDao = db.userDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun writeUserAndReadInList() = runBlocking {
        val user = UserEntity(username = "testuser", password = "123", nombreCompleto = "Test User", role = "CLIENTE")
        userDao.insertUser(user)

        val retrieved = userDao.getUserByUsername("testuser")
        assertNotNull(retrieved)
        assertEquals("Test User", retrieved?.nombreCompleto)
    }
}
