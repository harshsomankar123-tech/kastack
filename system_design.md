# System Design: Private On-Device AI Assistant Migration

This document outlines the architecture, security approach, and step-by-step restoration flow to seamlessly migrate a user's local-first AI assistant history, persona, and settings to a new device without exposing private data to third-party servers.

---

## Architecture Overview

Since all user data is stored on-device (Room Database + Preferences DataStore), the migration utilizes a user-controlled, securely encrypted backup package. The backup package is represented as a single compressed and encrypted archive file (`kastack_backup.enc`).

### System Migration Workflow

```
[Old Device]                                                       [New Device]
  |                                                                      |
  |-- 1. Package Room DB & DataStore                                     |
  |-- 2. Encrypt using derived AES key (PBKDF2)                          |
  |-- 3. Export "kastack_backup.enc"                                    |
  |                                                                      |
  |===============> 4. User Transfers Backup File ================>     |
  |                  (Wi-Fi Direct, Cable, or Cloud)                     |
  |                                                                      |
  |                                                                      |-- 5. Import Backup File
  |                                                                      |-- 6. Decrypt via Passphrase
  |                                                                      |-- 7. Restore Room DB & DataStore
  |                                                                      |-- 8. Launch HomeScreen
```

---

## 1. What is Backed Up and Where

The backup file gathers three critical data layers from the app's private sandboxed directories:

| Data Type | Description | Local Source Path | Target inside Backup |
| :--- | :--- | :--- | :--- |
| **Room Database** | Full message history, metadata, and reminders. | `/databases/assistant_database` | `/database.db` |
| **DataStore Prefs** | UserProfile settings, selected traits, onboarding status. | `/files/datastore/user_preferences.preferences_pb` | `/preferences.json` |
| **Local Cache** | Locally cached metadata (e.g., custom user avatars). | `/cache/avatars/*` | `/cache/` |

---

## 2. File Format and Encryption Approach

To guarantee zero-knowledge privacy:

1. **Serialization Format**: The files are compiled into a flat directory structure, compressed using `GZIP`, and output as a byte stream.
2. **Key Derivation (PBKDF2)**: 
   - During setup, the app generates a human-readable **12-word mnemonic phrase** (BIP-39 standard).
   - When exporting, the app applies **PBKDF2 with SHA-256** (10,000 iterations, using a secure random salt) to stretch this 12-word passphrase into a 256-bit symmetric key.
3. **Encryption Standard (AES-GCM)**:
   - The compressed byte stream is encrypted using **AES-256-GCM** (Galois/Counter Mode).
   - GCM provides both confidentiality and built-in **authenticity (integrity checksum)** via an authentication tag. This prevents restoration of corrupted or maliciously modified backup files.
   - A unique 12-byte initialization vector (IV) is prepended to the ciphertext.

---

## 3. Step-by-Step Restoration Flow

1. **Fresh Installation**: The user installs the KaStack Assistant on the new device.
2. **Onboarding Option**: During onboarding (Step 1), the user sees a "Restore Backup" option.
3. **File Selection**: Clicking the button opens the Android **Storage Access Framework (SAF)** file picker. The user selects the local `kastack_backup.enc` file.
4. **Passphrase Verification**: The user enters their 12-word mnemonic phrase.
5. **Decryption and Verification**:
   - The app extracts the salt and IV from the backup header.
   - It derives the AES key from the user's input.
   - It runs the AES-GCM decryption. If the authentication tag matches, decryption succeeds. If it fails (wrong passphrase or altered file), the app displays an error and refuses to restore.
6. **Data Injection**:
   - The app shuts down any active Room database connections.
   - It extracts `database.db` directly into the app's databases folder on the new phone.
   - It parses `preferences.json` and updates the DataStore.
7. **Cold Restart**: The app performs a clean cold restart and directly launches the `HomeScreen`, fully restoring the user's state.

---

## 4. What is Intentionally Left Out (and Why)

* **Local AI Model Weights (LLM/LLaMA weights)**:
  * *Reason*: Model weights are extremely large (usually 1.5GB to 4GB). Backing them up would create massive files that are difficult to transfer locally. Model files are static, non-personal assets and can be securely re-downloaded from our CDN upon fresh installation.
* **WorkManager Sync Queue Status**:
  * *Reason*: The state of currently queued background sync jobs is device-specific. It is safer to re-enqueue a fresh WorkManager job on the new device rather than copy unfinished background threads.
* **Android Keystore System Keys**:
  * *Reason*: Keystore keys are hardware-bound and physically locked to the old device's Secure Enclave. They cannot be copied. Decryption relies entirely on the passphrase-derived key.
