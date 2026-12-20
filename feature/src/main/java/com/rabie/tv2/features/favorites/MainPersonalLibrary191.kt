package com.rabie.tv2.features.favorites

import com.rabie.tv2.R

import com.rabie.tv2.features.favorites.binding.MainPersonalLibrary191Scope191

import android.widget.Button;
import android.widget.Toast;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.HomePicksPreferences191
import com.rabie.tv2.domain.favorites.PersonalLibrary191

/** Personal-library UI adapter; data decisions live in PersonalLibrary191 and preference owners. */
internal fun MainPersonalLibrary191Scope191.addToWatchHistory(c: ChannelRecord) = personalLibrary191.addToWatchHistory(c)

internal fun MainPersonalLibrary191Scope191.favKey(c: ChannelRecord): String = personalLibrary191.favKey(c)

internal fun MainPersonalLibrary191Scope191.isCatPinned(g: String): Boolean = try { homePicks191().contains(catalogueScreenState.mode, g) } catch (_: Exception) { false }

internal fun MainPersonalLibrary191Scope191.isFav(c: ChannelRecord): Boolean = personalLibrary191.isFav(c)

internal fun MainPersonalLibrary191Scope191.loadFavs() = libraryPreferences191().loadFavs()

internal fun MainPersonalLibrary191Scope191.loadWatchHistory() = libraryPreferences191().loadWatchHistory()

internal fun MainPersonalLibrary191Scope191.saveFavs() = libraryPreferences191().saveFavs()

internal fun MainPersonalLibrary191Scope191.saveWatchHistory() = libraryPreferences191().saveWatchHistory()

internal fun MainPersonalLibrary191Scope191.toggleCatPin(g: String): Boolean = try { homePicks191().toggle(catalogueScreenState.mode, g) } catch (_: Exception) { false }

private fun MainPersonalLibrary191Scope191.homePicks191() = com.rabie.tv2.core.storage.HomePicksPreferences191(getSharedPreferences("home_ui", android.content.Context.MODE_PRIVATE))

internal fun MainPersonalLibrary191Scope191.toggleFav() { if (!playbackResources191.channelReady) return; var added: Boolean = toggleFavFor(playbackResources191.currentCh); Toast.makeText(this,(if (added)     "⭐ تمت الإضافة للمفضلة"     else     "🗑️ تمت الإزالة من المفضلة"    ), Toast.LENGTH_SHORT).show(); updateFavIcon(); updateFavPanelButton(); }

internal fun MainPersonalLibrary191Scope191.toggleFavFor(c: ChannelRecord): Boolean = personalLibrary191.toggleFavFor(c)

internal fun MainPersonalLibrary191Scope191.updateFavIcon() { try { var isFav: Boolean = playbackResources191.channelReady && isFav(playbackResources191.currentCh); if (screenViews191.ready_fullFavBtn) screenViews191.fullFavBtn.setImageResource((if (isFav) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off)); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }

internal fun MainPersonalLibrary191Scope191.updateFavPanelButton() { var b: Button = findViewById<Button>(R.id.btn_toggle_fav); if (b != null) { var isFav: Boolean = playbackResources191.channelReady && isFav(playbackResources191.currentCh); b.setText((if (isFav)     "❌ إزالة من المفضلة"     else     "⭐ إضافة للمفضلة"    )); } }

