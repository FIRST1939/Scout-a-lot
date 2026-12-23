package com.frcteam1939.scouting2026.android.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.drawable.Drawable
import android.media.ExifInterface
import androidx.core.content.ContextCompat
import com.frcteam1939.scouting2026.android.R
import com.frcteam1939.scouting2026.applicationContext
import com.frcteam1939.scouting2026.core.storage.getRobotPhotos
import com.frcteam1939.scouting2026.core.storage.pendingRobotPhotoDir
import java.io.File
import java.io.IOException

private const val ROBOT_PHOTO_SIZE = 1080
private const val ROBOT_PHOTO_QUALITY = 85

// Uses the primary photo taken at this event, then falls back to the photos built into the app
fun getTeamImage(team: String, eventName: String): Drawable? {
    val robotPhoto = getRobotPhotos(eventName, team).firstOrNull()
    if (robotPhoto != null) return Drawable.createFromPath(robotPhoto)

    val imageName = "frc${team}robot.jpg"
    return try {
        val inputStream = applicationContext.assets.open(imageName)
        val drawable = Drawable.createFromStream(inputStream, null)
        inputStream.close()
        drawable
    } catch (e: IOException) {
        val resId = R.drawable.missing_image
        val drawable = ContextCompat.getDrawable(applicationContext, resId)
        drawable
    }
}

// The camera's full size photo, before it's cropped
val cameraFile: File
    get() = File(applicationContext.cacheDir, "robot_camera.jpg")

/**
 * Crops the camera's photo to a small upright square and keeps it as a pending photo.
 * Returns the new file's path, or null if the photo couldn't be read or saved.
 */
fun importCameraPhoto(): String? {
    val photo = File(pendingRobotPhotoDir, "${System.currentTimeMillis()}.jpg")
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(cameraFile.path, bounds)
        val options = BitmapFactory.Options().apply {
            inSampleSize = (minOf(bounds.outWidth, bounds.outHeight) / ROBOT_PHOTO_SIZE).coerceAtLeast(1)
        }
        val original = BitmapFactory.decodeFile(cameraFile.path, options) ?: return null

        val side = minOf(original.width, original.height)
        val scale = minOf(1f, ROBOT_PHOTO_SIZE / side.toFloat())
        val matrix = Matrix().apply {
            postScale(scale, scale)
            postRotate(cameraRotation())
        }
        val square = Bitmap.createBitmap(
            original, (original.width - side) / 2, (original.height - side) / 2, side, side, matrix, true
        )
        val saved = photo.outputStream().use { square.compress(Bitmap.CompressFormat.JPEG, ROBOT_PHOTO_QUALITY, it) }
        if (saved) photo.path else null
    } catch (e: IOException) {
        e.printStackTrace()
        photo.delete()
        null
    } finally {
        cameraFile.delete()
    }
}

// Cameras often save the photo sideways and only note which way is up
private fun cameraRotation(): Float {
    val orientation = ExifInterface(cameraFile.path)
        .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    return when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
}
