package com.example.model

import kotlinx.coroutines.flow.Flow

class AppRepository(private val database: AppDatabase) {
    val allMaterials: Flow<List<MaterialFile>> = database.materialDao().getAllMaterials()
    val allUsers: Flow<List<User>> = database.userDao().getAllUsers()

    suspend fun getUser(id: String): User? = database.userDao().getUser(id)
    suspend fun insertUser(user: User) = database.userDao().insertUser(user)
    suspend fun bindDevice(id: String, deviceId: String) = database.userDao().bindDevice(id, deviceId)

    suspend fun insertMaterial(material: MaterialFile) = database.materialDao().insertMaterial(material)
    suspend fun deleteMaterial(material: MaterialFile) = database.materialDao().deleteMaterial(material)

    suspend fun isAdminSetupComplete(): Boolean {
        return database.appConfigDao().getConfig("admin_setup") == "true"
    }

    suspend fun completeAdminSetup(password: String) {
        database.appConfigDao().setConfig(AppConfig("admin_setup", "true"))
        database.appConfigDao().setConfig(AppConfig("admin_password", password))
    }

    suspend fun verifyAdminPassword(password: String): Boolean {
        return database.appConfigDao().getConfig("admin_password") == password
    }
}
