package com.cumplewii.app.feature.player

import com.cumplewii.app.core.model.AudioTrack
import com.cumplewii.app.core.model.BibleBook
import com.cumplewii.app.core.model.BibleLike
import com.cumplewii.app.core.model.Birthday
import com.cumplewii.app.core.model.MusicLike
import com.cumplewii.app.core.model.Quote
import com.cumplewii.app.core.model.UserProfile

data class CumpleWiiUiState(
    val booting: Boolean = true,
    val hasAuthSession: Boolean = false,
    val profile: UserProfile? = null,
    val books: List<BibleBook> = emptyList(),
    val bibleLikes: List<BibleLike> = emptyList(),
    val musicLikes: List<MusicLike> = emptyList(),
    val birthdays: List<Birthday> = emptyList(),
    val music: List<AudioTrack> = emptyList(),
    val publicQuotes: List<Quote> = emptyList(),
    val privateQuotes: List<Quote> = emptyList(),
    val quotesTotal: Long = 0L,
    val quotesHasMore: Boolean = false,
    val musicLoading: Boolean = false,
    val birthdaysLoading: Boolean = false,
    val musicLikesLoading: Boolean = false,
    val bibleLikesLoading: Boolean = false,
    val quotesLoading: Boolean = false,
    val quotesLoadingMore: Boolean = false,
    val authLoading: Boolean = false,
    val googlePending: Boolean = false,
    val googleEmail: String = "",
    val googleName: String = "",
    val message: String? = null,
    val error: String? = null,
) {
    val isLoggedIn: Boolean get() = profile != null || (hasAuthSession && !googlePending)
}
