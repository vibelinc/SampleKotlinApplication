package com.vibelinc.samplekotlinapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.vibelinc.credencesdk.CredenceSDK

/**
 * MainActivity demonstrates how to safely initialize the CredenceSDK.
 *
 * The flow ensures:
 * 1. SMS permission is checked and requested if needed.
 * 2. SDK initialization only occurs after permission is granted.
 * 3. All SDK initialization parameters are clearly defined.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        // Request code for SMS permission
        private const val REQ_SMS = 1234

        // Tag for logging
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Entry point(Autostart feature)
        CredenceSDK.start(this)

        // Check if SMS permission is granted before initializing SDK
        checkPermission()
    }

    /**
     * Checks if the app has permission to read SMS messages.
     * If not, requests permission from the user.
     * If permission is already granted, proceeds to initialize the SDK.
     */
    private fun checkPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            // Permission not granted: request it from the user
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_SMS),
                REQ_SMS
            )
        } else {
            // Permission already granted: start the SDK
            startSdk()
        }
    }

    /**
     * Handles the result of permission requests.
     *
     * @param requestCode Identifier of the permission request
     * @param permissions Array of permissions requested
     * @param grantResults Array of results corresponding to each permission
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQ_SMS && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            // Permission granted: start the SDK
            startSdk()
        } else {
            // Permission denied: log the event and SDK cannot start
            Log.e(TAG, "SMS permission denied — SDK cannot start")
        }
    }

    /**
     * Initializes the CredenceSDK with required client information.
     *
     * This should only be called once when all preconditions (e.g., SMS permission)
     * are satisfied. The SDK will handle internal state and periodic operations.
     */
    private fun startSdk() {
        val org = "org1"                  // Organization key for authentication
        val name = "John Doe"             // Client name
        val email = "john@example.com"    // Client email
        val phone = "+254700000000"       // Client phone number
        val extId = "test-123"            // External identifier for the client

        CredenceSDK.init(
            context = this,
            orgKey = org,
            name = name,
            email = email,
            phone = phone,
            externalId = extId,
            consentDialog = null           // Optional: pass a custom consent dialog if needed
        ) { success, error ->
            if (success) Log.d(TAG, "SDK ready")
            else Log.e(TAG, "SDK initialization failed: $error")
        }
    }
}