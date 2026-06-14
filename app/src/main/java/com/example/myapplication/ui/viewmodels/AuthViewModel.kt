package com.example.myapplication.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = Firebase.auth
    private val db = Firebase.firestore
    
    private val _currentUser = MutableStateFlow(auth.currentUser)
    val currentUser: StateFlow<com.google.firebase.auth.FirebaseUser?> = _currentUser

    private val _profileImageUri = MutableStateFlow<android.net.Uri?>(null)
    val profileImageUri: StateFlow<android.net.Uri?> = _profileImageUri

    init {
        // Correctly initialize from existing user photo
        _profileImageUri.value = auth.currentUser?.photoUrl
        
        // Listen for user changes to keep UI synced
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            _currentUser.value = user
            if (user?.photoUrl != null) {
                _profileImageUri.value = user.photoUrl
            }
        }
    }

    fun setProfileImage(uri: android.net.Uri?) {
        _profileImageUri.value = uri
        val user = auth.currentUser
        if (user != null) {
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setPhotoUri(uri)
                .build()
            
            user.updateProfile(profileUpdates).addOnCompleteListener {
                _currentUser.value = auth.currentUser
                _profileImageUri.value = auth.currentUser?.photoUrl
            }
            
            // Update in Firestore
            db.collection("users").document(user.uid).update("photoUrl", uri?.toString())
        }
    }

    fun removeProfileImage() {
        setProfileImage(null)
    }

    fun signIn(email: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _currentUser.value = auth.currentUser
                    onResult(true, null)
                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }

    fun signUp(email: String, pass: String, username: String, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(username)
                        .build()
                    
                    user?.updateProfile(profileUpdates)
                        ?.addOnCompleteListener { profileTask ->
                            if (profileTask.isSuccessful) {
                                // Save to Firestore for uniqueness check
                                val userData = hashMapOf(
                                    "username" to username,
                                    "email" to email
                                )
                                db.collection("users").document(user.uid).set(userData)
                                
                                _currentUser.value = auth.currentUser
                                onResult(true, null)
                            } else {
                                onResult(true, "Profile update failed")
                            }
                        }
                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }

    fun checkUsernameUnique(username: String, onResult: (Boolean) -> Unit) {
        db.collection("users")
            .whereEqualTo("username", username)
            .get()
            .addOnSuccessListener { documents ->
                onResult(documents.isEmpty)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    fun signOut() {
        auth.signOut()
        _currentUser.value = null
    }
}
