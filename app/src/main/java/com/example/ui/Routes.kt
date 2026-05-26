package com.example.ui

object Routes {
    const val Intro = "intro"
    const val AdminSetup = "admin_setup"
    const val AdminLogin = "admin_login"
    const val AdminDashboard = "admin_dashboard"
    const val UserLogin = "user_login"
    const val UserHome = "user_home"
    const val SecureViewer = "secure_viewer/{materialId}"
    
    fun createSecureViewerRoute(materialId: String) = "secure_viewer/$materialId"
}
