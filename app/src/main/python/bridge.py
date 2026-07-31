import yt_dlp
import os


def fetch_info(url, cookies_path=None):
    url_lower = url.lower()
    is_playlist_url = "playlist" in url_lower or (
        "list=" in url_lower and "watch" not in url_lower and "v=" not in url_lower
    )
    ydl_opts = {
        "quiet": True,
        "no_warnings": True,
        "no_color": True,
        "noplaylist": not is_playlist_url,
        "extract_flat": "in_playlist" if is_playlist_url else False,
    }
    if cookies_path and os.path.exists(cookies_path):
        ydl_opts["cookiefile"] = cookies_path
    with yt_dlp.YoutubeDL(ydl_opts) as ydl:
        info = ydl.extract_info(url, download=False)
        if not info:
            raise Exception("Failed to extract info")

        if info.get("_type") == "playlist" or "entries" in info:
            entries = info.get("entries", [])
            res_entries = []
            for entry in entries:
                if not entry:
                    continue
                e_title = entry.get("title") or "Unknown Title"
                e_url = entry.get("url") or entry.get("webpage_url")
                if not e_url and entry.get("id"):
                    e_url = f"https://www.youtube.com/watch?v={entry.get('id')}"
                if not e_url:
                    continue
                e_thumb = (
                    entry.get("thumbnail")
                    or (
                        entry.get("thumbnails")
                        and entry.get("thumbnails")[0].get("url")
                    )
                    or ""
                )
                e_duration = int(entry.get("duration") or 0)
                res_entries.append(
                    {
                        "title": e_title,
                        "url": e_url,
                        "thumbnail": e_thumb,
                        "duration": e_duration,
                    }
                )
            return {
                "is_playlist": True,
                "title": info.get("title") or info.get("playlist_title") or "Playlist",
                "entries": res_entries,
                "extractor": info.get("extractor")
                or info.get("extractor_key")
                or "Unknown",
            }

        title = info.get("title") or info.get("playlist_title") or "Unknown Title"
        thumbnail = (
            info.get("thumbnail")
            or (info.get("thumbnails") and info.get("thumbnails")[0].get("url"))
            or ""
        )
        uploader = (
            info.get("uploader")
            or info.get("channel")
            or info.get("uploader_id")
            or "Unknown Uploader"
        )
        duration = int(info.get("duration") or 0)
        extractor = info.get("extractor") or info.get("extractor_key") or "Unknown"

        formats = info.get("formats", [])
        res_formats = []
        seen_formats = set()

        for f in formats:
            fid = f.get("format_id")
            if not fid or fid in seen_formats:
                continue

            ext = f.get("ext") or "mp4"
            h = f.get("height")
            fps = f.get("fps")
            vcodec = f.get("vcodec") or "none"
            acodec = f.get("acodec") or "none"
            abr = f.get("abr")
            filesize = int(f.get("filesize") or f.get("filesize_approx") or 0)

            is_video = vcodec != "none"
            is_audio = acodec != "none"

            if vcodec.startswith("mhtml") or ext == "storyboard":
                continue

            if is_video and not is_audio:
                note = f"{h}p" if h else "Video"
                if fps and fps > 30:
                    note += f"{fps}"
                codec = vcodec.split(".")[0] if vcodec else "unknown"
                note += f" ({codec})"
                res_formats.append(
                    {
                        "id": fid,
                        "note": note,
                        "ext": ext,
                        "is_audio": False,
                        "is_video_only": True,
                        "height": h or 0,
                        "filesize": filesize,
                    }
                )
                seen_formats.add(fid)
            elif is_audio and not is_video:
                bitrate = f"{int(abr)}k" if abr else "audio"
                note = f"{bitrate} ({acodec.split('.')[0] if acodec else 'unknown'})"
                res_formats.append(
                    {
                        "id": fid,
                        "note": note,
                        "ext": ext,
                        "is_audio": True,
                        "is_video_only": False,
                        "height": 0,
                        "filesize": filesize,
                    }
                )
                seen_formats.add(fid)
            elif is_video and is_audio:
                note = f"{h}p (Merged)" if h else "Video"
                if fps and fps > 30:
                    note += f"{fps}"
                res_formats.append(
                    {
                        "id": fid,
                        "note": note,
                        "ext": ext,
                        "is_audio": False,
                        "is_video_only": False,
                        "height": h or 0,
                        "filesize": filesize,
                    }
                )
                seen_formats.add(fid)

        video_formats = [f for f in res_formats if not f["is_audio"]]
        audio_formats = [f for f in res_formats if f["is_audio"]]

        video_formats.sort(key=lambda x: (x["height"], x["filesize"]), reverse=True)
        audio_formats.sort(key=lambda x: x["filesize"], reverse=True)

        presets = [
            {
                "id": "best",
                "note": "Best Quality (Auto)",
                "ext": "mp4",
                "is_audio": False,
                "is_video_only": False,
                "height": 9999,
                "filesize": 0,
            },
            {
                "id": "audio",
                "note": "Audio Only (Auto)",
                "ext": "mp3",
                "is_audio": True,
                "is_video_only": False,
                "height": 0,
                "filesize": 0,
            },
        ]

        res_formats = presets + video_formats + audio_formats

        return {
            "title": title,
            "thumbnail": thumbnail,
            "uploader": uploader,
            "duration": duration if duration is not None else 0,
            "extractor": extractor,
            "formats": res_formats,
        }


def download(
    url,
    format_preset,
    output_path,
    ffmpeg_dir,
    callback,
    cookies_path=None,
    embed_subtitles=False,
    sub_langs="en",
    ratelimit=None,
    video_codec="any",
    audio_format="mp3",
    audio_bitrate="192",
    filename_template=None,
):
    if filename_template and output_path:
        folder = os.path.dirname(output_path)
        output_path = os.path.join(folder, filename_template)

    codec_filter = ""
    if video_codec == "h264":
        codec_filter = "[vcodec^=avc1]"
    elif video_codec == "vp9":
        codec_filter = "[vcodec^=vp9]"
    elif video_codec == "av1":
        codec_filter = "[vcodec^=av01]"

    if format_preset == "best":
        selected_format = (
            f"bestvideo{codec_filter}+bestaudio/best" if codec_filter else "best"
        )
    elif format_preset in ["1080p", "720p", "480p"]:
        h = format_preset.replace("p", "")
        selected_format = f"bestvideo{codec_filter}[height<={h}]+bestaudio/bestvideo[height<={h}]+bestaudio/best"
    elif format_preset == "audio":
        selected_format = "bestaudio/best"
    else:
        selected_format = (
            f"bestvideo{codec_filter}+bestaudio/best"
            if codec_filter
            else "bestvideo+bestaudio/best"
        )

    def _hook(d):
        if d["status"] == "downloading":
            total = int(d.get("total_bytes") or d.get("total_bytes_estimate") or 0)
            downloaded = int(d.get("downloaded_bytes") or 0)
            pct = int((downloaded / total) * 100) if total > 0 else 0
            speed = int(d.get("speed") or 0)
            eta = int(d.get("eta") or 0)
            callback.onProgress(pct, "DOWNLOADING", downloaded, total, speed, eta)
        elif d["status"] == "finished":
            callback.onProgress(100, "MERGING", 0, 0, 0, 0)

    opts = {
        "format": selected_format,
        "outtmpl": output_path,
        "ffmpeg_location": ffmpeg_dir,
        "progress_hooks": [_hook],
        "quiet": True,
        "no_warnings": True,
        "no_color": True,
        "noplaylist": True,
        "continuedl": True,
    }

    if ratelimit is not None and ratelimit > 0:
        opts["ratelimit"] = ratelimit

    if cookies_path and os.path.exists(cookies_path):
        opts["cookiefile"] = cookies_path

    if format_preset != "audio":
        opts["merge_output_format"] = "mp4/mkv"

    postprocessors = []

    if format_preset == "audio":
        postprocessors.append(
            {
                "key": "FFmpegExtractAudio",
                "preferredcodec": audio_format if audio_format else "mp3",
                "preferredquality": audio_bitrate if audio_bitrate else "192",
            }
        )

    if embed_subtitles:
        opts["writesubtitles"] = True
        if sub_langs == "all":
            opts["allsubtitles"] = True
        else:
            opts["subtitleslangs"] = [
                lang.strip() for lang in sub_langs.split(",") if lang.strip()
            ]
        postprocessors.append(
            {
                "key": "FFmpegEmbedSubtitle",
                "already_have_subtitle": False,
            }
        )

    if postprocessors:
        opts["postprocessors"] = postprocessors

    with yt_dlp.YoutubeDL(opts) as ydl:
        ydl.download([url])


def init_update_path(path):
    import sys
    import os

    if path and os.path.exists(path):
        if path in sys.path:
            sys.path.remove(path)
        sys.path.insert(0, path)
        for mod in list(sys.modules.keys()):
            if mod.startswith("yt_dlp"):
                del sys.modules[mod]
