package com.example.dsy1105_005d.data.repository

import com.example.dsy1105_005d.data.local.dao.UserDao
import com.example.dsy1105_005d.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()

    suspend fun saveUser(user: UserEntity) {
        if (user.id == 0L) {
            userDao.insertUser(user)
        } else {
            userDao.updateUser(user)
        }
    }

    suspend fun deleteUser(user: UserEntity) {
        userDao.deleteUser(user)
    }
}
