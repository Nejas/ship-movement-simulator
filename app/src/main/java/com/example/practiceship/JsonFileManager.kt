package com.example.practiceship

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class JsonFileManager(private val activity: AppCompatActivity) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private var dataToSave: Any? = null

    // Контракты для сохранения
    private val createFileLauncher = activity.registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { saveToUri(it) } }

    private val folderPickerLauncher = activity.registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri -> uri?.let { saveToFolder(it) } }

    private val requestPermissionLauncher = activity.registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) saveData(dataToSave ?: return@registerForActivityResult)
        else showPermissionDeniedMessage()
    }

    fun saveData(data: Any) {
        dataToSave = data
        showSaveDialog()
    }

    private fun showSaveDialog() {
        AlertDialog.Builder(activity)
            .setTitle(activity.getString(R.string.save_method))
            .setItems(arrayOf(
                activity.getString(R.string.select_folder),
                activity.getString(R.string.specify_filename),
                activity.getString(R.string.save_to_downloads))
            ) { _, which ->
                when (which) {
                    0 -> openFolderPicker()
                    1 -> createFileWithName()
                    2 -> saveToDownloads()
                }
            }
            .show()
    }

    private fun saveToDownloads() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> saveToDownloadsApi29Plus()
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> saveToDownloadsLegacy()
            else -> saveToDownloadsPreMarshmallow()
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveToDownloadsApi29Plus() {
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, generateFilename())
            put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

        try {
            val uri = activity.contentResolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                contentValues
            )
            uri?.let { saveToUri(it) }
        } catch (e: Exception) {
            showErrorToast(e)
            saveToInternalStorage()
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun saveToDownloadsLegacy() {
        if (hasLegacyStorageAccess()) {
            saveToDownloadsPreMarshmallow()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    @SuppressLint("ObsoleteSdkInt")
    private fun saveToDownloadsPreMarshmallow() {
        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
            )
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val file = File(downloadsDir, generateFilename())
            file.writeText(gson.toJson(dataToSave))
            makeFilePublic(file)

            Toast.makeText(
                activity,
                activity.getString(R.string.file_saved_to_downloads, file.name),
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            showErrorToast(e)
            saveToInternalStorage()
        }
    }

    private fun saveToInternalStorage() {
        try {
            val file = File(activity.filesDir, generateFilename())
            file.writeText(gson.toJson(dataToSave))

            Toast.makeText(
                activity,
                activity.getString(R.string.file_saved_internal, file.absolutePath),
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            showErrorToast(e)
        }
    }

    private fun saveToUri(uri: Uri) {
        try {
            activity.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(gson.toJson(dataToSave).toString().toByteArray())
                Toast.makeText(
                    activity,
                    activity.getString(R.string.file_saved_success),
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            showErrorToast(e)
            saveToInternalStorage()
        }
    }

    private fun saveToFolder(treeUri: Uri) {
        val fileName = generateFilename()
        try {
            val docFile = DocumentFile.fromTreeUri(activity, treeUri)
            val file = docFile?.createFile("application/json", fileName)
            file?.let { saveToUri(it.uri) }
        } catch (e: Exception) {
            showErrorToast(e)
            saveToInternalStorage()
        }
    }

    private fun openFolderPicker() {
        try {
            folderPickerLauncher.launch(null)
        } catch (e: Exception) {
            showErrorToast(e)
            saveToInternalStorage()
        }
    }

    private fun createFileWithName() {
        try {
            createFileLauncher.launch(generateFilename())
        } catch (e: Exception) {
            showErrorToast(e)
            saveToInternalStorage()
        }
    }

    private fun generateFilename(): String {
        return "ship_data_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"
    }

    private fun makeFilePublic(file: File) {
        val uri = FileProvider.getUriForFile(
            activity,
            "${activity.packageName}.provider",
            file
        )
        makeFilePublic(uri)
    }

    private fun makeFilePublic(uri: Uri) {
        val intent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri)
        activity.sendBroadcast(intent)
    }

    private fun hasLegacyStorageAccess(): Boolean =
        ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED

    private fun showErrorToast(e: Exception) {
        Toast.makeText(
            activity,
            activity.getString(R.string.save_error, e.localizedMessage ?: activity.getString(R.string.unknown_error)),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showPermissionDeniedMessage() {
        Toast.makeText(
            activity,
            activity.getString(R.string.storage_permission_required),
            Toast.LENGTH_LONG
        ).show()
    }

}
