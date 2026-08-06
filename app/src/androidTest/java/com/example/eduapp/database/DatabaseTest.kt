package com.example.eduapp.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: AppDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = db.appDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun writeUserAndReadInList() = runBlocking {
        val user = User(username = "testuser", level = "2", score = 50)
        dao.insert(user)
        val allUsers = dao.getAllUsers().first()
        assertEquals(allUsers[0].username, "testuser")
        assertEquals(allUsers[0].score, 50)
    }

    @Test
    @Throws(Exception::class)
    fun deleteAllUsers() = runBlocking {
        val user1 = User(username = "user1", level = "1", score = 10)
        val user2 = User(username = "user2", level = "2", score = 20)
        dao.insert(user1)
        dao.insert(user2)
        dao.deleteAll()
        val allUsers = dao.getAllUsers().first()
        assertEquals(allUsers.size, 0)
    }
}
