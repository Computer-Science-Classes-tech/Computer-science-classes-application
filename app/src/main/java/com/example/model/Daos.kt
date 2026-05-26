package com.example.model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE userId = :id")
    suspend fun getUser(id: String): User?

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("UPDATE users SET deviceId = :deviceId WHERE userId = :id")
    suspend fun bindDevice(id: String, deviceId: String)
}

@Dao
interface MaterialDao {
    @Query("SELECT * FROM materials ORDER BY timestamp DESC")
    fun getAllMaterials(): Flow<List<MaterialFile>>

    @Query("SELECT * FROM materials WHERE subject = :subject ORDER BY timestamp DESC")
    fun getMaterialsBySubject(subject: String): Flow<List<MaterialFile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterial(material: MaterialFile)

    @Delete
    suspend fun deleteMaterial(material: MaterialFile)
}

@Dao
interface AppConfigDao {
    @Query("SELECT value FROM app_config WHERE configKey = :key")
    suspend fun getConfig(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setConfig(config: AppConfig)
}
