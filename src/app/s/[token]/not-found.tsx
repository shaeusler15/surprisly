import Link from "next/link";

export default function SurpriseNotFound() {
  return (
    <main className="flex min-h-dvh flex-col items-center justify-center gap-5 px-6 text-center">
      <span aria-hidden="true" className="text-6xl">
        🔍
      </span>
      <h1 className="text-3xl font-bold">Diese Überraschung gibt es nicht</h1>
      <p className="max-w-sm text-neutral-600">
        Der Link ist falsch, abgelaufen oder die Überraschung wurde
        zurückgezogen. Frag die Person, die ihn dir geschickt hat, am besten
        nach einem neuen Link.
      </p>
      <Link
        href="/s/demo"
        className="rounded-full bg-rose-600 px-8 py-3.5 font-semibold text-white shadow-lg transition-transform active:scale-95"
      >
        Demo ansehen
      </Link>
    </main>
  );
}
