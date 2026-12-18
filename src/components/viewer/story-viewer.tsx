"use client";

import { AnimatePresence, motion, useReducedMotion } from "framer-motion";
import confetti from "canvas-confetti";
import Image from "next/image";
import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import type { Card, Surprise, Theme } from "@/lib/types";

const SWIPE_THRESHOLD_PX = 48;
const TAP_MAX_MOVE_PX = 10;
const TAP_MAX_DURATION_MS = 350;
const PREV_TAP_ZONE = 0.35;

export default function StoryViewer({ surprise }: { surprise: Surprise }) {
  const cards = useMemo(
    () => [...surprise.cards].sort((a, b) => a.position - b.position),
    [surprise.cards],
  );
  const theme = surprise.theme;
  const reduceMotion = useReducedMotion();

  const [index, setIndex] = useState(0);
  const [direction, setDirection] = useState(1);
  const pointerStart = useRef<{ x: number; y: number; time: number } | null>(
    null,
  );

  const card = cards[index];
  const isFirst = index === 0;
  const isLast = index === cards.length - 1;

  const goTo = useCallback(
    (nextIndex: number) => {
      const clamped = Math.max(0, Math.min(nextIndex, cards.length - 1));
      if (clamped === index) return;
      setDirection(clamped > index ? 1 : -1);
      setIndex(clamped);
    },
    [cards.length, index],
  );

  const goNext = useCallback(() => goTo(index + 1), [goTo, index]);
  const goPrev = useCallback(() => goTo(index - 1), [goTo, index]);

  // Keyboard navigation (desktop + accessibility).
  useEffect(() => {
    function onKeyDown(event: KeyboardEvent) {
      if (event.key === "ArrowRight" || event.key === " ") {
        event.preventDefault();
        goNext();
      } else if (event.key === "ArrowLeft") {
        event.preventDefault();
        goPrev();
      }
    }
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [goNext, goPrev]);

  // Confetti when the finale card appears.
  useEffect(() => {
    if (card?.type !== "finale" || reduceMotion) return;
    confetti({
      particleCount: 140,
      spread: 75,
      origin: { y: 0.7 },
      colors: [theme.accentColor, "#f59e0b", "#ffffff"],
      disableForReducedMotion: true,
    });
  }, [card?.type, card?.id, reduceMotion, theme.accentColor]);

  function onPointerDown(event: React.PointerEvent<HTMLDivElement>) {
    // Buttons (Öffnen / Nochmal ansehen) handle their own clicks.
    if ((event.target as HTMLElement).closest("button, a")) {
      pointerStart.current = null;
      return;
    }
    pointerStart.current = {
      x: event.clientX,
      y: event.clientY,
      time: performance.now(),
    };
  }

  function onPointerUp(event: React.PointerEvent<HTMLDivElement>) {
    const start = pointerStart.current;
    pointerStart.current = null;
    if (!start) return;

    const dx = event.clientX - start.x;
    const dy = event.clientY - start.y;
    const duration = performance.now() - start.time;

    if (Math.abs(dx) > SWIPE_THRESHOLD_PX && Math.abs(dx) > Math.abs(dy)) {
      if (dx < 0) goNext();
      else goPrev();
      return;
    }

    const isTap =
      Math.abs(dx) <= TAP_MAX_MOVE_PX &&
      Math.abs(dy) <= TAP_MAX_MOVE_PX &&
      duration <= TAP_MAX_DURATION_MS;
    if (isTap) {
      const rect = event.currentTarget.getBoundingClientRect();
      const relativeX = (event.clientX - rect.left) / rect.width;
      if (relativeX < PREV_TAP_ZONE) goPrev();
      else goNext();
    }
  }

  if (!card) {
    return (
      <main className="flex min-h-dvh items-center justify-center p-6 text-center">
        <p>Diese Überraschung ist noch leer.</p>
      </main>
    );
  }

  return (
    <main className="flex min-h-dvh items-stretch justify-center bg-neutral-950 sm:items-center sm:p-6">
      <div
        className="relative flex h-dvh w-full max-w-md touch-pan-y flex-col overflow-hidden select-none sm:h-[min(860px,94dvh)] sm:rounded-[2rem] sm:shadow-2xl"
        style={{
          background: theme.bgStyle,
          color: theme.textColor,
          fontFamily: theme.fontFamily,
        }}
        onPointerDown={onPointerDown}
        onPointerUp={onPointerUp}
        role="region"
        aria-roledescription="Story"
        aria-label={surprise.title}
      >
        {/* Progress segments */}
        <div
          className="absolute inset-x-0 top-0 z-20 flex gap-1.5 px-4 pt-[max(1rem,env(safe-area-inset-top))]"
          role="progressbar"
          aria-valuemin={1}
          aria-valuemax={cards.length}
          aria-valuenow={index + 1}
          aria-label={`Karte ${index + 1} von ${cards.length}`}
        >
          {cards.map((segment, segmentIndex) => (
            <span
              key={segment.id}
              className="h-1 flex-1 rounded-full transition-opacity duration-300"
              style={{
                backgroundColor:
                  segmentIndex <= index ? theme.accentColor : theme.textColor,
                opacity: segmentIndex <= index ? 1 : 0.22,
              }}
            />
          ))}
        </div>

        {/* Edge hints */}
        {!isFirst && (
          <span
            aria-hidden="true"
            className="absolute top-1/2 left-2 z-10 -translate-y-1/2 text-3xl opacity-35"
          >
            ‹
          </span>
        )}
        {!isLast && (
          <span
            aria-hidden="true"
            className="absolute top-1/2 right-2 z-10 -translate-y-1/2 text-3xl opacity-35"
          >
            ›
          </span>
        )}

        <AnimatePresence mode="wait" custom={direction} initial={false}>
          <motion.article
            key={card.id}
            custom={direction}
            initial={{
              opacity: 0,
              x: reduceMotion ? 0 : direction * 64,
            }}
            animate={{ opacity: 1, x: 0 }}
            exit={{ opacity: 0, x: reduceMotion ? 0 : direction * -64 }}
            transition={{ duration: reduceMotion ? 0.12 : 0.32, ease: "easeOut" }}
            className="flex flex-1 flex-col px-7 pt-16 pb-[max(2rem,env(safe-area-inset-bottom))]"
            aria-live="polite"
          >
            <CardContent
              card={card}
              theme={theme}
              onOpen={goNext}
              onRestart={() => goTo(0)}
            />
          </motion.article>
        </AnimatePresence>

        {/* Screen-reader / keyboard fallback controls */}
        <div className="sr-only">
          <button type="button" onClick={goPrev} disabled={isFirst}>
            Vorherige Karte
          </button>
          <button type="button" onClick={goNext} disabled={isLast}>
            Nächste Karte
          </button>
        </div>
      </div>
    </main>
  );
}

function CardContent({
  card,
  theme,
  onOpen,
  onRestart,
}: {
  card: Card;
  theme: Theme;
  onOpen: () => void;
  onRestart: () => void;
}) {
  const headline = card.headline && (
    <h1 className="text-4xl leading-tight font-bold text-balance sm:text-5xl">
      {card.headline}
    </h1>
  );
  const body = card.bodyText && (
    <p
      className="text-lg leading-relaxed text-pretty"
      style={{ color: theme.mutedColor }}
    >
      {card.bodyText}
    </p>
  );
  const image = card.imageUrl && (
    <div className="relative min-h-0 flex-1 overflow-hidden rounded-3xl shadow-lg">
      <Image
        src={card.imageUrl}
        alt={card.headline ?? ""}
        fill
        sizes="(max-width: 448px) 100vw, 448px"
        className="object-cover"
        priority={card.position <= 2}
        draggable={false}
      />
    </div>
  );

  switch (card.type) {
    case "cover":
      return (
        <div className="flex flex-1 flex-col items-center justify-center gap-6 text-center">
          <span aria-hidden="true" className="text-6xl">
            🎁
          </span>
          {headline}
          {body}
          <button
            type="button"
            onClick={onOpen}
            className="mt-4 rounded-full px-10 py-4 text-lg font-semibold shadow-lg transition-transform active:scale-95"
            style={{
              backgroundColor: theme.accentColor,
              color: theme.onAccentColor,
            }}
          >
            Öffnen
          </button>
          <p className="text-sm" style={{ color: theme.mutedColor }}>
            Tippen oder wischen zum Blättern
          </p>
        </div>
      );

    case "image":
      return <div className="flex flex-1 flex-col">{image}</div>;

    case "text_image":
      return (
        <div className="flex flex-1 flex-col gap-6">
          {image}
          <div className="flex flex-col gap-3">
            {headline}
            {body}
          </div>
        </div>
      );

    case "finale":
      return (
        <div className="flex flex-1 flex-col items-center justify-center gap-6 text-center">
          <span aria-hidden="true" className="text-6xl">
            ✨
          </span>
          {headline}
          {body}
          <button
            type="button"
            onClick={onRestart}
            className="mt-4 rounded-full border-2 px-8 py-3.5 text-base font-semibold transition-transform active:scale-95"
            style={{ borderColor: theme.accentColor, color: theme.accentColor }}
          >
            Nochmal ansehen
          </button>
        </div>
      );

    case "text":
    default:
      return (
        <div className="flex flex-1 flex-col items-start justify-center gap-5">
          {headline}
          {body}
        </div>
      );
  }
}
