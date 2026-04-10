package com.example.nchat.utils

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

/**
 * Centralized runtime permission manager.
 * Call [registerWith] in onCreate before the activity is STARTED.
 */
class PermissionManager {

    companion object {

        /**
         * All permissions the app may request at runtime.
         */
        fun getRequiredPermissions(): Array<String> {
            val permissions = mutableListOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )

            // Media permissions (Android 13+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
                permissions.add(Manifest.permission.READ_MEDIA_VIDEO)
                permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }

            return permissions.toTypedArray()
        }

        /**
         * Check if a specific permission is granted.
         */
        fun isGranted(activity: AppCompatActivity, permission: String): Boolean {
            return ContextCompat.checkSelfPermission(
                activity, permission
            ) == PackageManager.PERMISSION_GRANTED
        }

        /**
         * Check if all critical permissions are granted.
         */
        fun hasNotificationPermission(activity: AppCompatActivity): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                isGranted(activity, Manifest.permission.POST_NOTIFICATIONS)
            } else true
        }

        fun hasCameraPermission(activity: AppCompatActivity): Boolean {
            return isGranted(activity, Manifest.permission.CAMERA)
        }

        fun hasMicrophonePermission(activity: AppCompatActivity): Boolean {
            return isGranted(activity, Manifest.permission.RECORD_AUDIO)
        }

        fun hasLocationPermission(activity: AppCompatActivity): Boolean {
            return isGranted(activity, Manifest.permission.ACCESS_FINE_LOCATION)
        }

        /**
         * Register a permission launcher in an Activity.
         * Must be called in onCreate() before the activity reaches STARTED state.
         */
        fun registerLauncher(
            activity: AppCompatActivity,
            onResult: (Map<String, Boolean>) -> Unit
        ): ActivityResultLauncher<Array<String>> {
            return activity.registerForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions(),
                onResult
            )
        }

        /**
         * Register a permission launcher in a Fragment.
         */
        fun registerLauncher(
            fragment: Fragment,
            onResult: (Map<String, Boolean>) -> Unit
        ): ActivityResultLauncher<Array<String>> {
            return fragment.registerForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions(),
                onResult
            )
        }

        /**
         * Filter out already-granted permissions before requesting.
         */
        fun getMissingPermissions(
            activity: AppCompatActivity,
            permissions: Array<String>
        ): Array<String> {
            return permissions.filter {
                ContextCompat.checkSelfPermission(activity, it) != PackageManager.PERMISSION_GRANTED
            }.toTypedArray()
        }
    }
}
