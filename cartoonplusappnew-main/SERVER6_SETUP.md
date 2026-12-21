# Server 6 Setup

Server 6 reads public embed links from Firestore documents at `server6/{tmdbId}`.
Movie documents use `movieUrl`. TV documents use nested `seasons` maps, keyed by
season and episode number:

```json
{
  "tmdbId": "12345",
  "type": "tv",
  "title": "Example Series",
  "seasons": {
    "1": {
      "1": "https://example.com/embed/episode-1",
      "2": "https://example.com/embed/episode-2"
    }
  }
}
```

## Admin page

1. Register a Web app in Firebase Console and copy its Web config into `server6-admin.html`.
2. Enable Email/Password under Firebase Authentication and create the admin account.
3. Replace `admin@example.com` in `firestore.rules` with that account's email, then publish the rules.
4. Open `server6-admin.html` from a local web server or static host. Paste a TMDB API read access token to search; it is kept only in the current page session.
5. Sign in, choose a search result, add embed URLs, and save. For series, use “Tambah episode” for each additional episode and enter the matching link.

Changing the TMDB ID while editing moves the saved Firestore document to the new ID.

Firestore reads for Server 6 are public so the Android app can resolve links. Writes
and deletes are limited by the rules to the configured admin email. Deploy the rules
before using the editor.