package com.github.shaeusler15.surprisly

import androidx.compose.ui.graphics.Color
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Exports a surprise as ONE self-contained HTML file: inline CSS + JS,
 * no external requests, works offline from Files/WhatsApp/mail.
 * That makes sharing possible without any server at all — the web
 * viewer (/s/[token]) becomes the optional, link-based alternative.
 *
 * Important honesty note: a file cannot enforce a passcode or expiry.
 * Everything is in the file, so a client-side code gate would only be
 * decoration (view-source defeats it). The export therefore contains
 * no passcode logic; the UI warns about this before exporting.
 *
 * Images are embedded as base64 data URIs (see Images.dataUrisFor),
 * keeping the file self-contained. Image cards without a photo render
 * a gradient placeholder.
 */
object HtmlExporter {

    fun fileName(surprise: Surprise): String {
        val slug = surprise.title
            .lowercase()
            .replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss")
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "ueberraschung" }
        return "$slug.html"
    }

    fun export(
        surprise: Surprise,
        imageDataUris: Map<String, String> = emptyMap(),
        audioDataUris: Map<String, String> = emptyMap(),
    ): String {
        val theme = surprise.theme
        val gradient = theme.gradient.joinToString(", ") { it.toCss() }
        val fontFamily = when (theme.slug) {
            "warm", "nacht", "sonnenuntergang", "elegant" ->
                "Georgia, 'Times New Roman', serif"
            "playful", "fruehling" ->
                "'Comic Sans MS', 'Chalkboard SE', ui-rounded, system-ui, sans-serif"
            else -> "system-ui, -apple-system, 'Segoe UI', Roboto, sans-serif"
        }

        val segments = surprise.cards.indices.joinToString("") {
            """<span class="segment"></span>"""
        }
        val cards = surprise.cards.mapIndexed { index, card ->
            cardHtml(card, index, surprise.cards.size, imageDataUris[card.id], audioDataUris[card.id])
        }.joinToString("\n")

        return """<!DOCTYPE html>
<html lang="de">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<meta name="robots" content="noindex, nofollow">
<title>Eine Überraschung für dich 🎁</title>
<style>
  * { box-sizing: border-box; margin: 0; padding: 0; -webkit-tap-highlight-color: transparent; }
  html, body { height: 100%; }
  body {
    font-family: $fontFamily;
    color: ${theme.textColor.toCss()};
    background: #171717;
    display: flex; align-items: stretch; justify-content: center;
  }
  .story {
    position: relative; width: 100%; max-width: 448px; height: 100dvh;
    background:
      radial-gradient(420px 420px at 110% -10%, ${theme.accentColor.toCss()}33, transparent 65%),
      radial-gradient(360px 360px at -20% 110%, #ffffff40, transparent 65%),
      linear-gradient(160deg, $gradient);
    overflow: hidden; user-select: none; -webkit-user-select: none;
  }
  @media (min-width: 640px) {
    body { align-items: center; padding: 24px; }
    .story { height: min(860px, 94dvh); border-radius: 32px; box-shadow: 0 24px 60px rgba(0,0,0,.45); }
  }
  .progress {
    position: absolute; top: 0; left: 0; right: 0; z-index: 20;
    display: flex; gap: 6px; padding: max(16px, env(safe-area-inset-top)) 16px 0;
  }
  .segment {
    flex: 1; height: 5px; border-radius: 999px;
    background: ${theme.textColor.toCss()}; opacity: .22;
    transition: opacity .3s, background .3s;
    box-shadow: 0 1px 4px rgba(0,0,0,.12);
  }
  .segment.done { background: ${theme.accentColor.toCss()}; opacity: 1; }
  .counter {
    position: absolute; right: 16px; bottom: max(20px, env(safe-area-inset-bottom));
    z-index: 20; border-radius: 999px; padding: 5px 12px;
    background: ${theme.textColor.toCss()}29; color: ${theme.textColor.toCss()};
    font-size: 13px; font-weight: 600; backdrop-filter: blur(4px);
  }
  .card {
    position: absolute; inset: 0; display: none; flex-direction: column;
    padding: 64px 28px max(32px, env(safe-area-inset-bottom));
  }
  .card.active { display: flex; animation: slideIn .32s ease-out; }
  @keyframes slideIn { from { opacity: 0; transform: translateX(48px); } to { opacity: 1; transform: none; } }
  @media (prefers-reduced-motion: reduce) { .card.active { animation: none; } }
  .center { align-items: center; justify-content: center; text-align: center; gap: 20px; }
  .left { justify-content: center; gap: 14px; }
  .emoji { font-size: 64px; filter: drop-shadow(0 10px 18px rgba(0,0,0,.18)); animation: float 3.2s ease-in-out infinite; }
  @keyframes float { 0%, 100% { transform: translateY(0); } 50% { transform: translateY(-8px); } }
  @media (prefers-reduced-motion: reduce) { .emoji { animation: none; } }
  h1 { font-size: clamp(30px, 8.5vw, 38px); line-height: 1.16; text-wrap: balance; letter-spacing: -0.01em; }
  p { font-size: 17px; line-height: 1.55; color: ${theme.mutedColor.toCss()}; max-width: 34ch; }
  .left p { max-width: none; }
  .btn {
    position: relative; z-index: 20;
    margin-top: 12px; border: 0; cursor: pointer; border-radius: 999px;
    padding: 16px 40px; font: inherit; font-size: 18px; font-weight: 600;
    background: ${theme.accentColor.toCss()}; color: ${theme.onAccentColor.toCss()};
    box-shadow: 0 12px 28px rgba(0,0,0,.22);
    transition: transform .15s ease, box-shadow .15s ease;
  }
  .btn:hover { transform: translateY(-2px); box-shadow: 0 16px 32px rgba(0,0,0,.24); }
  .btn:active { transform: scale(.95); }
  .hint { font-size: 14px; }
  .image {
    flex: 1; min-height: 0; border-radius: 28px; overflow: hidden;
    border: 4px solid rgba(255,255,255,.55);
    box-shadow: 0 20px 44px rgba(0,0,0,.26);
    background: linear-gradient(180deg, #312e81, #be185d 55%, #f97316);
    display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 8px;
    color: rgba(255,255,255,.9); font-size: 64px;
  }
  .image small { font-size: 13px; }
  .image img { width: 100%; height: 100%; object-fit: cover; display: block; }
  .text-image { gap: 20px; }
  .voice-audio {
    position: relative; z-index: 20; width: 100%; max-width: 340px; margin-top: 8px;
    border-radius: 999px; box-shadow: 0 12px 28px rgba(0,0,0,.20);
  }
  .tap-zones { position: absolute; inset: 0; z-index: 10; display: flex; }
  .tap-zones div:first-child { width: 35%; }
  .tap-zones div:last-child { flex: 1; }
  canvas#confetti { position: absolute; inset: 0; z-index: 30; pointer-events: none; }
</style>
</head>
<body>
<main class="story" id="story" aria-label="${escapeHtml(surprise.title)}">
  <div class="progress" aria-hidden="true">$segments</div>
$cards
  <div class="counter" id="counter" aria-hidden="true">1 / ${surprise.cards.size}</div>
  <div class="tap-zones"><div id="tap-prev"></div><div id="tap-next"></div></div>
  <canvas id="confetti"></canvas>
</main>
<script>
(function () {
  var cards = Array.prototype.slice.call(document.querySelectorAll('.card'));
  var segments = Array.prototype.slice.call(document.querySelectorAll('.segment'));
  var index = 0;
  function show(next) {
    document.querySelectorAll('audio').forEach(function (audio) { audio.pause(); });
    index = Math.max(0, Math.min(next, cards.length - 1));
    cards.forEach(function (card, i) { card.classList.toggle('active', i === index); });
    segments.forEach(function (segment, i) { segment.classList.toggle('done', i <= index); });
    document.getElementById('counter').textContent = (index + 1) + ' / ' + cards.length;
    if (cards[index].dataset.type === 'finale') confetti();
  }
  function next() { show(index + 1); }
  function prev() { show(index - 1); }
  document.getElementById('tap-next').addEventListener('click', next);
  document.getElementById('tap-prev').addEventListener('click', prev);
  document.querySelectorAll('[data-action="open"]').forEach(function (btn) {
    btn.addEventListener('click', function (event) { event.stopPropagation(); next(); });
  });
  document.querySelectorAll('[data-action="restart"]').forEach(function (btn) {
    btn.addEventListener('click', function (event) { event.stopPropagation(); show(0); });
  });
  document.querySelectorAll('audio').forEach(function (audio) {
    ['click', 'touchstart', 'touchend'].forEach(function (type) {
      audio.addEventListener(type, function (event) { event.stopPropagation(); }, { passive: true });
    });
  });
  document.addEventListener('keydown', function (event) {
    if (event.key === 'ArrowRight' || event.key === ' ') { event.preventDefault(); next(); }
    if (event.key === 'ArrowLeft') { event.preventDefault(); prev(); }
  });
  var startX = null;
  var story = document.getElementById('story');
  story.addEventListener('touchstart', function (event) { startX = event.touches[0].clientX; }, { passive: true });
  story.addEventListener('touchend', function (event) {
    if (startX === null) return;
    var dx = event.changedTouches[0].clientX - startX;
    startX = null;
    if (dx < -48) next(); else if (dx > 48) prev();
  }, { passive: true });

  var confettiFired = false;
  function confetti() {
    if (confettiFired || window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
    confettiFired = true;
    var canvas = document.getElementById('confetti');
    var ctx = canvas.getContext('2d');
    canvas.width = story.clientWidth; canvas.height = story.clientHeight;
    var colors = ['${theme.accentColor.toCss()}', '#f59e0b', '#ffffff'];
    var pieces = [];
    for (var i = 0; i < 140; i++) {
      pieces.push({
        x: canvas.width / 2, y: canvas.height * 0.7,
        vx: (Math.random() - 0.5) * 11, vy: -Math.random() * 11 - 5,
        size: Math.random() * 7 + 4, color: colors[i % colors.length],
        rotation: Math.random() * Math.PI, vr: (Math.random() - 0.5) * 0.3
      });
    }
    var frames = 0;
    (function tick() {
      ctx.clearRect(0, 0, canvas.width, canvas.height);
      pieces.forEach(function (piece) {
        piece.x += piece.vx; piece.y += piece.vy; piece.vy += 0.28; piece.rotation += piece.vr;
        ctx.save(); ctx.translate(piece.x, piece.y); ctx.rotate(piece.rotation);
        ctx.fillStyle = piece.color; ctx.fillRect(-piece.size / 2, -piece.size / 2, piece.size, piece.size * 0.6);
        ctx.restore();
      });
      if (++frames < 110) requestAnimationFrame(tick);
      else ctx.clearRect(0, 0, canvas.width, canvas.height);
    })();
  }
  show(0);
})();
</script>
</body>
</html>
"""
    }

    private fun cardHtml(
        card: StoryCard,
        index: Int,
        total: Int,
        imageDataUri: String?,
        audioDataUri: String?,
    ): String {
        val headline = if (card.headline.isNotBlank()) {
            "<h1>${escapeHtml(card.headline)}</h1>"
        } else {
            ""
        }
        val body = if (card.bodyText.isNotBlank()) {
            "<p>${escapeHtml(card.bodyText).replace("\n", "<br>")}</p>"
        } else {
            ""
        }
        val image = if (imageDataUri != null) {
            """<div class="image"><img src="$imageDataUri" alt=""></div>"""
        } else {
            """<div class="image" role="img" aria-label="Bild">🌅<small>Bild folgt</small></div>"""
        }

        val content = when (card.type) {
            CardType.COVER -> """
                <div class="emoji">🎁</div>
                $headline
                $body
                <button class="btn" data-action="open" type="button">Öffnen</button>
                <p class="hint">Tippen oder wischen zum Blättern</p>
            """.trimIndent()

            CardType.FINALE -> """
                <div class="emoji">✨</div>
                $headline
                $body
                <button class="btn" data-action="restart" type="button">Nochmal ansehen</button>
            """.trimIndent()

            CardType.IMAGE -> image

            CardType.TEXT_IMAGE -> """
                $image
                $headline
                $body
            """.trimIndent()

            CardType.VOICE -> {
                val player = if (audioDataUri != null) {
                    """<audio class="voice-audio" controls preload="metadata" src="$audioDataUri"></audio>"""
                } else {
                    """<p class="hint">🎙️ Sprachnachricht folgt</p>"""
                }
                """
                <div class="emoji">🎙️</div>
                $headline
                $body
                $player
                """.trimIndent()
            }

            CardType.TEXT -> """
                $headline
                $body
            """.trimIndent()
        }

        val layoutClass = when (card.type) {
            CardType.COVER, CardType.FINALE, CardType.VOICE -> "center"
            CardType.TEXT_IMAGE -> "text-image"
            CardType.IMAGE -> ""
            CardType.TEXT -> "left"
        }
        val typeName = card.type.name.lowercase()
        return """  <section class="card $layoutClass" data-type="$typeName" aria-label="Karte ${index + 1} von $total">
$content
  </section>"""
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private fun Color.toCss(): String {
        fun channel(value: Float): Int = (value * 255).roundToInt().coerceIn(0, 255)
        return if (alpha >= 0.999f) {
            "#%02x%02x%02x".format(channel(red), channel(green), channel(blue))
        } else {
            // Locale.US: CSS needs a dot, German devices would emit "0,68".
            "rgba(${channel(red)}, ${channel(green)}, ${channel(blue)}, " +
                "${String.format(Locale.US, "%.2f", alpha)})"
        }
    }
}
