# Using the songbook

Everything below is reachable from the top bar (Dashboard · Songs · Setlists) or from the command
palette — press <kbd>⌘K</kbd> / <kbd>Ctrl K</kbd> anywhere.

## Sign in

Open `/` and the app routes you to the sign-in card. Two tabs: **Sign in** and **Create account**.
The password field has a show/hide toggle, each field validates on submit with a message underneath,
and the card shows the seeded demo credentials with a **Use demo account** button. A wrong password
always produces the same message — "Email or password is incorrect" — so the form never reveals
which accounts exist.

Creating an account signs you in immediately; new accounts start with an empty songbook.

## Dashboard (`/dashboard`)

Greets you by display name, shows your instrument tuning, counts of songs and setlists, the next
gig taken from the earliest dated setlist (with its song count and a link), and the five most
recently edited sheets. A brand-new member sees a first-run panel with two actions instead of empty
counters.

## Songbook (`/songs`)

A card grid of your sheets with title, artist, original key and how many distinct chord shapes each
sheet needs. The search box filters by title or artist as you type (backed by `GET /api/songs?q=`).
A search with no hits shows a "no songs match" panel with a clear action; an empty songbook invites
you to add the first song.

## Writing a sheet (`/songs/new`, `/songs/{id}/edit`)

- **Chord body** uses bracket notation: `[C]Twinkle [F]twinkle`. The live preview beside the form
  parses as you type and draws the diagrams, so you see the sheet before you save.
- Fields: title (required), artist, original key (select), tempo in bpm (30–240), strumming pattern
  (D/U/X strokes).
- Server-side validation mirrors the browser: a blank title, an unknown key or an unclosed `[`
  comes back as an inline field error and your text is preserved.
- **Delete** asks for confirmation and also removes the song from every setlist that used it.

## Reading a sheet (`/songs/{id}`)

Header with title, artist, key, tempo, chord count and edit/delete actions. Below it:

- **Chords in this song** — a legend with an SVG diagram per distinct chord: four strings, finger
  dots, open (○) and muted (×) markers, and a `Nfr` label for shapes above first position.
- **Strumming pattern** — D/U/X arrow strokes grouped by beat, with a small legend.
- **The sheet** — every chord token rendered as an inline diagram above its lyric syllable.

Switch the header tuning to **Baritone** and every diagram redraws in place (no reload); the badge
beside the legend reads `Baritone · DGBE`. A chord the app has no shape for renders as a clearly
labelled "no shape" card and the rest of the sheet still draws.

## Setlists (`/setlists`)

The inline form creates a setlist with a name, gig date, venue and notes. Each row shows the date,
venue and song count with actions to open, rename (inline form) or delete (confirmed). Rows are
sorted by gig date with undated gigs last.

## Gig sheet (`/setlists/{id}`)

Each item shows its running-order number, title, original key → effective key, a ±1 semitone
stepper (limited to −6…+6), move up/down and remove. Under each item the **full sheet is rendered
transposed** into the effective key with the selected tuning's diagrams, so G+2 prints as A.

**Add songs from your library** at the bottom of the page appends any song to the end of the set.
**Print gig sheet** uses the print stylesheet: navigation, pickers and buttons disappear, each item
prints with its title, effective key and vector diagrams on white, and items never split across
pages mid-diagram.

## Tuning switch

In the header: **GCEA** (G · C · E · A) or **Baritone** (D · G · B · E). The choice is stored on your
member record via `PUT /api/preferences`, so a reload — or a different device — keeps it. A
baritone plays the same fingerings a perfect fourth lower, so the baritone diagram for a chord is
the GCEA shape five semitones above it; that rule lives in one module
(`public/js/sheet/chordShapes.js`) and both the song sheet and the gig sheet use it.

## Keyboard and accessibility

- <kbd>⌘K</kbd> / <kbd>Ctrl K</kbd> opens the command palette; ↑ ↓ move, Enter opens, Esc closes.
- Every control is reachable by Tab with a visible focus ring; the skip link jumps to the main
  region.
- Forms validate on submit with the message at the field, and Enter submits.
- Motion respects `prefers-reduced-motion`.
