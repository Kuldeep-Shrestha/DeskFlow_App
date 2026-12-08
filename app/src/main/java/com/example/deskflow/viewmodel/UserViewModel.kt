package com.example.deskflow.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.deskflow.model.UserModel
import com.example.deskflow.repo.UserRepo

class UserViewModel(private val userRepo: UserRepo) : ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> get() = _loading

    private val _users = MutableLiveData<UserModel?>()
    val users: LiveData<UserModel?> get() = _users

    private val _allUsers = MutableLiveData<List<UserModel>?>()
    val allUsers: LiveData<List<UserModel>?> get() = _allUsers

    fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.login(email, password) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.register(email, password) { success, msg, userId ->
            _loading.postValue(false)
            callback(success, msg, userId)
        }
    }

    fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.addUserToDatabase(id, model) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun editProfile(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.editProfile(userId, model) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun deleteUser(
        userId: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.deleteUser(userId) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.getUserById(id) { success, msg, user ->
            _loading.postValue(false)
            _users.postValue(user)
            callback(success, msg, user)
        }
    }

    fun getAllUser() {
        _loading.postValue(true)
        userRepo.getAllUser { _, _, users ->
            _loading.postValue(false)
            _allUsers.postValue(users)
        }
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        userRepo.logout { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun forgotPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.forgotPassword(email) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }
}
