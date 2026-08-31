/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 */

package app.morphe.manager.ui.screen.home

import app.morphe.manager.util.MORPHE_API_URL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/**
 * The download instructions pick their wording from the host of the resolved URL, so a site the
 * API already searches has to be named and shown as itself rather than as a generic page.
 */
class ApkDownloadSourceTest {

    @Test
    fun `apkpure com is recognized as APKPure`() {
        val source = ApkDownloadSource.from(
            "https://apkpure.com/youtube/com.google.android.youtube/download/20.14.41"
        )

        assertEquals(ApkDownloadSource.ApkPure, source)
        assertEquals("APKPure.com", source.label)
    }

    @Test
    fun `apkpure net and mobile hosts are recognized as APKPure`() {
        assertEquals(
            ApkDownloadSource.ApkPure,
            ApkDownloadSource.from("https://apkpure.net/youtube/com.google.android.youtube")
        )
        assertEquals(
            ApkDownloadSource.ApkPure,
            ApkDownloadSource.from("https://m.apkpure.com/youtube/com.google.android.youtube")
        )
        assertEquals(
            ApkDownloadSource.ApkPure,
            ApkDownloadSource.from("https://www.apkpure.com/youtube/com.google.android.youtube")
        )
    }

    @Test
    fun `a direct apk file on apkpure is still a file link`() {
        val source = ApkDownloadSource.from(
            "https://d.apkpure.com/b/APK/com.google.android.youtube.apk"
        )

        assertEquals(ApkDownloadSource.DirectFile("d.apkpure.com"), source)
    }

    @Test
    fun `existing hosts keep their own sources`() {
        assertEquals(
            ApkDownloadSource.ApkMirror(onDownloadPage = true),
            ApkDownloadSource.from(
                "https://www.apkmirror.com/apk/google-inc/youtube/youtube-20-14-41-release/youtube-20-14-41-3-android-apk-download"
            )
        )
        assertEquals(
            ApkDownloadSource.Uptodown,
            ApkDownloadSource.from("https://youtube.en.uptodown.com/android/download/12345-x")
        )
        assertEquals(
            ApkDownloadSource.WebSearch,
            ApkDownloadSource.from("https://www.google.com/search?q=youtube")
        )
    }

    @Test
    fun `unresolved urls stay unresolved`() {
        assertEquals(ApkDownloadSource.Unresolved, ApkDownloadSource.from(null))
        assertEquals(
            ApkDownloadSource.Unresolved,
            ApkDownloadSource.from("$MORPHE_API_URL/v2/web-search/com.google.android.youtube")
        )
    }

    @Test
    fun `an unknown host is named after itself`() {
        val source = ApkDownloadSource.from("https://apkcombo.com/youtube/com.google.android.youtube")

        assertIs<ApkDownloadSource.Other>(source)
        assertEquals("apkcombo.com", source.host)
    }
}
