package com.example.deskflow.model

data class UserModel(
    val id: String = "",
    val email: String = "",
    val password: String = "",
    val fName: String = "",
    val lName: String = "",
    val contact: String = "",
    val role: String = "user"
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "fName" to fName,
            "lName" to lName,
            "contact" to contact
        )
    }
}
