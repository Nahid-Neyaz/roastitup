// src/spotifyConfig.js

// 1. Core Endpoints
export const authEndpoint = "https://accounts.spotify.com/authorize";

// 2. Application Credentials (from your Spotify Dashboard)
const clientId = "4acab86073324edd9f52a9003c513c54";

// 3. Redirect URI (Must MATCH your Dashboard exactly)
// Note: As of 2026, 'localhost' is often restricted; use the IP address
const redirectUri = "http://127.0.0.1:5173/callback";

// 4. Scopes (Permissions you are asking for)
const scopes = [
    "user-top-read",     // Needed to see favorite artists/tracks
    "user-read-private",
    "user-read-email",
];

// 5. Generate the final login URL
export const loginUrl = `${authEndpoint}?client_id=${clientId}&redirect_uri=${encodeURIComponent(redirectUri)}&scope=${scopes.join("%20")}&response_type=code&show_dialog=true`;