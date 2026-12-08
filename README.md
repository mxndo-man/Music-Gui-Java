# Music Gui Java (iPod Touch thing)
 
So basically this is an MP3 player our team made in Java that's supposed to look and feel like the old iPod Touch music app. You point it at a folder of MP3s and it plays them, shows the album art. It's mostly for the nostalgia purposes.
 
![demo](docs/demo/ChunkPod.png)
 
**Update:** You get your music with **yt-dlp** and clean up the tags/album art with **MusicBrainz Picard**.
 
## Features
- Looks like the classic iPod music app (built with JavaFX)
- Plays local `.mp3` files from any folder you pick
- Shows album art and song info from the MP3's ID3 tags
- Play, pause, skip.
- A script to download songs straight into your `~/Music` folder with yt-dlp
 
## What you need
- **Java 21** (it won't build on older versions, I tried)
- **Maven** (`mvn`)
- **yt-dlp** - for downloading songs ([install here](https://github.com/yt-dlp/yt-dlp#installation)).
- **MusicBrainz Picard** - optional but recommended, it fixes the song names, artists and album art ([download here](https://picard.musicbrainz.org/))
- **Git Bash** if you're on Windows, so the scripts work
 
## Getting started
 
Clone it:
```bash
git clone https://github.com/mxndo-man/Music-Gui-Java.git
cd Music-Gui-Java
```
 
Make the scripts runnable:
```bash
chmod +x scripts/start.sh scripts/download.sh
```
 
## Getting music (yt-dlp)
Run the download script:
```bash
./scripts/download.sh
```
It'll ask you to pick a folder inside `~/Music` (or make a new one), then paste a URL. It downloads the audio and converts it to mp3. Playlists are also downloadable.
To be fair, we haven't tried soundcloud, other media formats so at the moment just try with youtube or check out **yt-dlp** docs.
 
## Fixing the tags (Picard)
Songs from yt-dlp usually have messy names and no album art, so the app won't show much. To fix that:
1. Open Picard and drag your music folder in
2. Hit **Scan** (or **Lookup**) so it matches the songs
3. Hit **Save** and it writes the right title, artist, album and cover art into the files
 
Now they'll actually look good in the app.
 
## Running the app
I recommend using a real IDE like Vscode or vim, etc... . **Don't use GitHub Codespaces**, the GUI won't open there.
 
Start it:
```bash
./scripts/start.sh up
```
Stop it:
```bash
./scripts/start.sh down
```
## How to use it
1. Open the app
2. Go to the library and pick a folder with your MP3s (like `~/Music/midwestemo`)
3. Pick a song and use the iPod controls to play, pause and skip
 
## Tech stack
- **Java 21+**
- **JavaFX** (controls + media for playing audio)
- **mp3agic** for reading the ID3 tags / album art
- **Maven** to build
- **yt-dlp** + **MusicBrainz Picard** for getting and tagging music
 
## Notes
This is just for personal use / learning. Only download stuff you're actually allowed to download.
 
