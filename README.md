# Ukulele Orchestra Songbook — complete Full-stack app book music player example app

Clone it. Run it. Own it. **Ukulele Orchestra Songbook** is a complete, Apache-2.0-licensed book music player app in Full-stack app — full source, demo data included. We will build Ukulele Orchestra Songbook as a production-quality MVP web application on the non-negotiable Micronaut 4 + Gradle + H2 stack, with a clean, minimal React/Vite frontend served by Micronaut. Self-host Ukulele Orchestra Songbook on your own infrastructure, or open it on [cenius.ai](https://cenius.ai/marketplace/p/ukulele-orchestra-songbook?ref=gh&utm_campaign=ukulele-orchestra-songbook-webapp) to request changes and get a Ukulele Orchestra Songbook fresh build.


[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE) ![Stack](https://img.shields.io/badge/Stack-Full--stack%20app-3b82f6) [![Built with cenius.ai](https://img.shields.io/badge/Built%20with-cenius.ai-8b5cf6)](https://cenius.ai)

[![Open in cenius.ai](https://img.shields.io/badge/▶%20Open%20%26%20edit%20in-cenius.ai-8b5cf6?style=for-the-badge)](https://cenius.ai/marketplace/p/ukulele-orchestra-songbook?ref=gh&utm_campaign=ukulele-orchestra-songbook-webapp)

> **▶ [Open & edit in cenius.ai](https://cenius.ai/marketplace/p/ukulele-orchestra-songbook?ref=gh&utm_campaign=ukulele-orchestra-songbook-webapp)** — one click to an editable workspace: describe changes in plain English, get an instant preview, one-click deploy and host. Modifications made on the platform come with full rebrand & relicense rights.

_Local clone? See [Quick start](#quick-start) below. cenius.ai is the zero-setup path._

## Demo

![Ukulele Orchestra Songbook — book music player app](.github/media/poster.png)

![Ukulele Orchestra Songbook demo — book music player app built with Full-stack app](.github/media/hero_flagship.gif)

📽 **[Watch the walkthrough](https://cenius.ai/marketplace/p/ukulele-orchestra-songbook?ref=gh&utm_campaign=ukulele-orchestra-songbook-webapp)** — plays on cenius.ai · [MP4 file](.github/media/demo.mp4)

## Screenshots

<img src=".github/media/shot-1.png" width="32%" alt="Ukulele Orchestra Songbook music player app screenshot 1"/> <img src=".github/media/shot-2.png" width="32%" alt="Ukulele Orchestra Songbook music player app screenshot 2"/> <img src=".github/media/shot-3.png" width="32%" alt="Ukulele Orchestra Songbook music player app screenshot 3"/>

## Usage guide

Everything below is reachable from the top bar (Dashboard · Songs · Setlists) or from the command
palette — press <kbd>⌘K</kbd> / <kbd>Ctrl K</kbd> anywhere.

### Sign in

Open `/` and the app routes you to the sign-in card. Two tabs: **Sign in** and **Create account**.
The password field has a show/hide toggle, each field validates on submit with a message underneath,
and the card shows the seeded demo credentials with a **Use demo account** button. A wrong password
always produces the same message — "Email or password is incorrect" — so the form never reveals
which accounts exist.

Creating an account signs you in immediately; new accounts start with an empty songbook.

### Dashboard (`/dashboard`)

Greets you by display name, shows your instrument tuning, counts of songs and setlists, the next
gig taken from the earliest dated setlist (with its song count and a link), and the five most
recently edited sheets. A brand-new member sees a first-run panel with two actions instead of empty
counters.

### Songbook (`/songs`)

A card grid of your sheets with title, artist, original key and how many distinct chord shapes each
sheet needs. The search box filters by title or artist as you type (backed by `GET /api/songs?q=`).
A search with no hits shows a "no songs match" panel with a clear action; an empty songbook invites
you to add the first song.

### Writing a sheet (`/songs/new`, `/songs/{id}/edit`)

_Full guide: [`USAGE.md`](USAGE.md)_

## Features

- Email/password member authentication
- Shared orchestra-wide song library CRUD
- Song sheet with chord diagrams and strumming pattern
- Per-player ukulele tuning preference
- Gig setlist builder with key changes
- Member dashboard

## Quick start

```bash
./install.sh   # installs dependencies + seeds demo data
```

See [`INSTALL.md`](INSTALL.md) for full setup and usage instructions.

## Architecture

`./install.sh` gets you from a fresh clone to a running instance with sample data in a single step. The Full-stack app codebase (103 files) is self-contained — no external services needed to evaluate it. Top-level layout: `data/`, `gradle/`, `src/`. Installation walkthrough: [`INSTALL.md`](INSTALL.md).

## FAQ

### How do I run Ukulele Orchestra Songbook on my own server?

It runs entirely on your own machine. Clone, run `./install.sh`, and follow [`INSTALL.md`](INSTALL.md) — the whole stack is in this repo, no external dependencies required.

### Is it possible to white-label Ukulele Orchestra Songbook for a client?

Yes — and the easiest way is [remixing it on cenius.ai](https://cenius.ai/marketplace/p/ukulele-orchestra-songbook?ref=gh&utm_campaign=ukulele-orchestra-songbook-webapp): modifications made on the platform come with full rebrand and relicense rights over your derivative.

### What powers Ukulele Orchestra Songbook under the hood?

Powered by Full-stack app. This repo is the real thing — full source, seed data, and all — ready to clone and start up. Highlights include member dashboard.

### Can non-developers customise Ukulele Orchestra Songbook?

Non-developers can use [cenius.ai](https://cenius.ai/marketplace/p/ukulele-orchestra-songbook?ref=gh&utm_campaign=ukulele-orchestra-songbook-webapp) to make changes. Describe your goal in everyday language and the platform delivers an updated, ready-to-run project — zero coding on your part.

### Does the Ukulele Orchestra Songbook license allow commercial use?

The code is under the Apache-2.0 license, which allows commercial use without restriction. You can build, sell, and deploy it freely. Full text: [LICENSE](LICENSE).

## License & rebranding

Released under the [Apache License 2.0](LICENSE) (© 2026 Cenius AI) — free for personal and commercial use. The Cenius name/logo are trademarks (see NOTICE).

**Need a customized version?** [Remix this app on cenius.ai](https://cenius.ai/marketplace/p/ukulele-orchestra-songbook?ref=gh&utm_campaign=ukulele-orchestra-songbook-webapp) — modifications made on the platform come with **full rebrand & relicense rights** over your derivative.

## Built with cenius.ai

This entire application — code, design, seeded demo data — was generated on **[cenius.ai](https://cenius.ai)** from a plain-English description.

- 🚀 [Build your own app on cenius.ai](https://cenius.ai)
- 🎛️ [Remix Ukulele Orchestra Songbook on the marketplace](https://cenius.ai/marketplace/p/ukulele-orchestra-songbook?ref=gh&utm_campaign=ukulele-orchestra-songbook-webapp) — open it in a workspace, prompt for changes, and ship your own version.

More open-source apps: [the Cenius-ai catalog](https://github.com/Cenius-ai) · [showcase index](https://github.com/Cenius-ai/showcase)
