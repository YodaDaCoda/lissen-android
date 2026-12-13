# Lissen

An audiobook player. This glossary covers the sleep timer and its automatic arming, play intent, auto-cache versus downloads, and the home navigation.

## Sleep timer

**Default timer**:
The sleep timer option the user has chosen to be applied automatically, without setting it by hand.
_Avoid_: Auto timer, preset timer

**Schedule window**:
The daily start–end time range in which the default timer may be armed; it can wrap past midnight (e.g. 20:00–08:00).
_Avoid_: Time window, quiet hours

**Arming**:
Applying the default timer at the moment playback starts, when no timer is active and the time falls within the schedule window.
_Avoid_: Triggering, kicking in

**Session**:
The span from a book being prepared, or a timer expiring, until the next of those.
_Avoid_: Playback session (ambiguous with a single play/pause run)

**Manual override**:
The user setting or cancelling the timer by hand, which suppresses arming for the rest of the session.
_Avoid_: Manual timer

## Playback

**Play intent**:
Whether the player means to play: play-when-ready, and not ended, idle or failed. Stays true through buffering and rebuffer stalls, unlike `isPlaying`, which goes false there and drives the play/pause icon.
_Avoid_: Playing state (ambiguous with `isPlaying`)

## Storage

**Download**:
Audio the user saved by hand as whole files, for fully offline listening. Never counted against the auto-cache ceiling or deleted by auto-cache.
_Avoid_: Saved content (for auto-cache), offline copy

**Auto-cache**:
Automatically prefetched byte ranges of the playing book, kept so playback survives network drops. Separate from downloads.
_Avoid_: Auto-download, automatic download

**Lookahead**:
How far ahead of the playhead auto-cache prefetches, capped by what remains under the ceiling.
_Avoid_: Download window

**Retention window**:
How much already-played audio auto-cache keeps behind the playhead; older ranges are trimmed.
_Avoid_: Buffer behind

**Ceiling**:
The size limit on all auto-cached books together. A cap that shortens the lookahead, never a switch that stops caching.
_Avoid_: Storage limit (ambiguous with downloads)

**Eviction**:
Deleting a whole auto-cached book, least recently played first, so the current book fits under the ceiling.
_Avoid_: Reclaim, clean-up

## Home

**Library**:
A collection of books (or podcasts) on the server. One server can have several; the user prefers one, and everything on the home screens is scoped to it.
_Avoid_: Server (a server holds libraries), Collection

**Dashboard**:
The home tab of shelves for picking up listening: continue listening, continue series and recently added.
_Avoid_: Home screen, Start page

**Library tab**:
The home tab listing the whole preferred library, with search, grouping and ordering.
_Avoid_: Library screen (names the whole home, not this tab), Browse

**Shelf**:
One horizontal row on the dashboard, supplied by the server along with its heading. The set of shelves is whatever the server returns, in its order; its items may be books, series or authors.
_Avoid_: Carousel, Section

**Continue series**:
The shelf of the next unstarted book in each series the user is part way through, as the server computes it.
_Avoid_: Next up

**Recently added**:
The shelf of the newest books in the preferred library, whether or not the user has started them.
_Avoid_: New releases

**Continue listening**:
The shelf of books the user has started and not finished, most recent first. Also available offline, built from the local cache.
_Avoid_: Recent books, In progress

**Series screen**:
The screen for one series: its artwork and description when the server provides them, then its books in series order.
_Avoid_: Series page, Series detail

**Author screen**:
The screen for one author: their image and bio when the server provides them, then their books.
_Avoid_: Author page, Author detail
