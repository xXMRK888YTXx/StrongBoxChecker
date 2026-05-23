package com.xxmrk888ytxx.strongboxcheker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyInfo
import android.security.keystore.KeyProperties
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKeyFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Automatically detects if the system dark mode is enabled
            val darkTheme = isSystemInDarkTheme()

            val colorScheme = if (darkTheme) {
                darkColorScheme()
            } else {
                lightColorScheme()
            }

            MaterialTheme(colorScheme = colorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ExpressiveSecurityScreen(context = this)
                }
            }
        }
    }
}

data class SecurityStatus(
    val pmStrongBox: String = "Unknown",
    val standardKeyLevel: String = "Not Tested",
    val standardKeySecureHardware: String = "Not Tested",
    val strongBoxKeyLevel: String = "Not Tested",
    val strongBoxKeySecureHardware: String = "Not Tested"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveSecurityScreen(context: Context) {
    var status by remember { mutableStateOf(SecurityStatus()) }

    LaunchedEffect(Unit) {
        status = performSecurityCheck(context)
    }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Hardware Integrity",
                        fontWeight = FontWeight.Black
                    )
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // Welcome Expressive Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp), // Expressive extra-large rounding
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Security Attestation",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "This tool analyzes your device's isolated hardware components to verify cryptographic isolation boundaries.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            // Section 1: PackageManager Feature
            ExpressiveInfoCard(
                title = "System Manifest Check",
                description = "Queries the Android PackageManager to see if the device vendor officially declares StrongBox support."
            ) {
                ExpressiveRow(label = "PackageManager Feature", value = status.pmStrongBox)
            }

            // Section 2: Standard Key Generation Test
            ExpressiveInfoCard(
                title = "Standard Keystore Test",
                description = "Generates a real AES-256 key without specific hardware flags. Android will default to the highest environment available, usually TEE."
            ) {
                ExpressiveRow(label = "Hardware Environment", value = status.standardKeyLevel)
                ExpressiveRow(label = "Isolated Hardware", value = status.standardKeySecureHardware)
            }

            // Section 3: StrongBox Requested Test
            ExpressiveInfoCard(
                title = "StrongBox Isolation Test",
                description = "Explicitly requests key generation inside the dedicated, physically isolated StrongBox chip (EAL5+ equivalent)."
            ) {
                ExpressiveRow(label = "Hardware Environment", value = status.strongBoxKeyLevel)
                ExpressiveRow(label = "Isolated Hardware", value = status.strongBoxKeySecureHardware)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { status = performSecurityCheck(context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Refresh Diagnostics",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ExpressiveInfoCard(
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit
) {
    // Custom expressive shape: asymmetrical or highly rounded corners
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, bottomEnd = 28.dp, topEnd = 8.dp, bottomStart = 8.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            content()
        }
    }
}

@Composable
fun ExpressiveRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

fun performSecurityCheck(context: Context): SecurityStatus {
    val pm = context.packageManager

    val hasStrongBoxFeature = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        if (pm.hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE)) "Supported ✅" else "Missing ❌"
    } else {
        "Legacy API ❌"
    }

    val standardReport = testKeyGeneration(alias = "test_standard_key", requireStrongBox = false)

    val strongBoxReport = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
        pm.hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE)) {
        testKeyGeneration(alias = "test_strongbox_key", requireStrongBox = true)
    } else {
        KeyTestReport(level = "Skipped", isSecureHardware = "No Hardware")
    }

    return SecurityStatus(
        pmStrongBox = hasStrongBoxFeature,
        standardKeyLevel = standardReport.level,
        standardKeySecureHardware = standardReport.isSecureHardware,
        strongBoxKeyLevel = strongBoxReport.level,
        strongBoxKeySecureHardware = strongBoxReport.isSecureHardware
    )
}

data class KeyTestReport(val level: String, val isSecureHardware: String)

fun testKeyGeneration(alias: String, requireStrongBox: Boolean): KeyTestReport {
    return try {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (keyStore.containsAlias(alias)) {
            keyStore.deleteEntry(alias)
        }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val specBuilder = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)

        if (requireStrongBox && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            specBuilder.setIsStrongBoxBacked(true)
        }

        keyGenerator.init(specBuilder.build())
        val secretKey = keyGenerator.generateKey()

        val factory = SecretKeyFactory.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val keyInfo = factory.getKeySpec(secretKey, KeyInfo::class.java) as KeyInfo

        val level: String
        val isHardware: String

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val securityLevel = keyInfo.securityLevel
            level = when (securityLevel) {
                KeyProperties.SECURITY_LEVEL_STRONGBOX -> "StrongBox 💎"
                KeyProperties.SECURITY_LEVEL_TRUSTED_ENVIRONMENT -> "TEE 🛡️"
                KeyProperties.SECURITY_LEVEL_SOFTWARE -> "Software 💻"
                else -> "Unknown ❓"
            }
            isHardware = if (securityLevel == KeyProperties.SECURITY_LEVEL_STRONGBOX ||
                securityLevel == KeyProperties.SECURITY_LEVEL_TRUSTED_ENVIRONMENT) {
                "Hardware Guarded ✅"
            } else {
                "Software Emulated ❌"
            }
        } else {
            @Suppress("DEPRECATION")
            val isHwBacked = keyInfo.isInsideSecureHardware
            isHardware = if (isHwBacked) "Hardware Guarded ✅" else "Software Emulated ❌"
            level = if (isHwBacked) "Legacy Hardware 🛡️" else "Software 💻"
        }

        KeyTestReport(level, isHardware)
    } catch (e: Exception) {
        KeyTestReport("Error", "Execution Failed ❌")
    }
}