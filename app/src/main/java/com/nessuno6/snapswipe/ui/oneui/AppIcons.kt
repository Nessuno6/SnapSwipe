package com.nessuno6.snapswipe.ui.oneui

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import com.nessuno6.snapswipe.R

/**
 * Resolves the active icon set:
 * - Material 3 Expressive mode: Material Symbols Rounded (filled & expressive stroke)
 * - One UI 9 mode: Samsung One UI icon set + logged ONEUI-FALLBACK vectors
 */
object AppIcons {
    @DrawableRes
    @Composable
    fun trash(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_delete else R.drawable.ic_swipe_trash

    @DrawableRes
    @Composable
    fun keep(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_favorite else R.drawable.ic_swipe_keep

    @DrawableRes
    @Composable
    fun check(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_check else R.drawable.ic_swipe_keep

    @DrawableRes
    @Composable
    fun undo(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_undo else R.drawable.ic_swipe_undo

    @DrawableRes
    @Composable
    fun settings(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_settings else R.drawable.oui_tw_ic_ab_setting_mtrl

    @DrawableRes
    @Composable
    fun folder(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_folder else R.drawable.oui_ic_screen_capture

    @DrawableRes
    @Composable
    fun back(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_back else R.drawable.ic_swipe_back

    @DrawableRes
    @Composable
    fun close(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_close else R.drawable.oui_fab_sys_close

    @DrawableRes
    @Composable
    fun restore(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_restore else R.drawable.ic_swipe_restore

    @DrawableRes
    @Composable
    fun download(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_download else R.drawable.ic_swipe_download

    @DrawableRes
    @Composable
    fun refresh(): Int = if (OneUi.colors.isM3Expressive) R.drawable.ic_m3e_refresh else R.drawable.ic_swipe_refresh

    @DrawableRes
    @Composable
    fun shuffle(): Int = R.drawable.ic_m3e_shuffle

    @DrawableRes
    @Composable
    fun palette(): Int = R.drawable.ic_m3e_palette
}
