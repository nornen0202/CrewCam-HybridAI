package com.galaxycrew.crewcam

internal class ReferenceLost : Exception()

internal fun checkError(error: Exception): String {
    if (error is LocalOutputFailure) {
        return "The model could not return a usable observation (${error.kind}). Keep the subject visible and try again."
    }
    return when (error.javaClass.simpleName) {
    "ReferenceLost" -> "The selected detail could not be matched in the new frame. Choose a clearer detail in a new photo."
    "FirebaseAIOnDeviceNotAvailableException" ->
        "The local model is unavailable. Open Sample checks to prepare it, or allow cloud fallback for a staged subject."
    "FirebaseAIOnDeviceDownloadRequiredException" ->
        "The local model needs a download. In Sample checks, select Prepare local model."
    "FirebaseAIOnDeviceInvalidRequestException" -> "The local service rejected the request. Try again from Sample checks."
    "FirebaseAIInvalidInputException", "JSONException", "IllegalArgumentException" ->
        "The model could not return a usable observation. Keep the subject visible and try again."
    else -> "The check could not finish (" + error.javaClass.simpleName + "). Check the connection and try again."
    }
}
