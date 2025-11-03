#!/usr/bin/env python3
"""Command-line tool for computing Hebrew numerology (gematria) of a name.

The script accepts first, middle, and last names from the user and reports the
numeric value for each component, along with a combined total. It supports both
Hebrew characters and a basic set of transliterated Latin characters.

Usage:
    python hebrew_numerology.py
"""
from __future__ import annotations

from dataclasses import dataclass
from typing import Iterable, List, Sequence, Tuple


# Standard gematria values for Hebrew letters, including final forms.
LETTER_VALUES = {
    "א": 1,
    "ב": 2,
    "ג": 3,
    "ד": 4,
    "ה": 5,
    "ו": 6,
    "ז": 7,
    "ח": 8,
    "ט": 9,
    "י": 10,
    "כ": 20,
    "ך": 20,
    "ל": 30,
    "מ": 40,
    "ם": 40,
    "נ": 50,
    "ן": 50,
    "ס": 60,
    "ע": 70,
    "פ": 80,
    "ף": 80,
    "צ": 90,
    "ץ": 90,
    "ק": 100,
    "ר": 200,
    "ש": 300,
    "ת": 400,
}


# Transliterated combinations that map to Hebrew letters. Longer patterns are
# matched before single characters.
TRANSLITERATED_COMBOS = {
    "SH": "ש",
    "TS": "צ",
    "TZ": "צ",
    "CH": "ח",
    "KH": "כ",
    "PH": "פ",
    "TH": "ת",
}

# Individual Latin letters mapped to their closest Hebrew counterpart.
TRANSLITERATED_SINGLE = {
    "A": "א",
    "B": "ב",
    "C": "כ",
    "D": "ד",
    "E": "ע",
    "F": "פ",
    "G": "ג",
    "H": "ה",
    "I": "י",
    "J": "ג",
    "K": "כ",
    "L": "ל",
    "M": "מ",
    "N": "נ",
    "O": "ו",
    "P": "פ",
    "Q": "ק",
    "R": "ר",
    "S": "ס",
    "T": "ט",
    "U": "ו",
    "V": "ו",
    "W": "ו",
    "X": "קס",
    "Y": "י",
    "Z": "ז",
}


@dataclass
class LetterBreakdown:
    """Represents a single character and its gematria value."""

    source: str
    letter: str
    value: int


def iter_gematria_letters(name: str) -> Iterable[LetterBreakdown]:
    """Yield gematria letter/value pairs found in ``name``.

    The function first looks for Hebrew characters. When Latin characters are
    encountered, it attempts to match the longest transliteration combination
    (e.g. ``sh`` or ``tz``). If no Hebrew mapping is found, the character is
    ignored, allowing users to include spaces, hyphens, and apostrophes.
    """

    normalized = name.strip()
    idx = 0
    while idx < len(normalized):
        char = normalized[idx]

        # Hebrew characters are used as-is.
        if char in LETTER_VALUES:
            value = LETTER_VALUES[char]
            yield LetterBreakdown(source=char, letter=char, value=value)
            idx += 1
            continue

        # Attempt transliteration for Latin letters.
        if char.isalpha():
            upper_name = normalized.upper()
            for span in (3, 2):  # check triples then doubles
                segment = upper_name[idx : idx + span]
                if segment in TRANSLITERATED_COMBOS:
                    hebrew_letter = TRANSLITERATED_COMBOS[segment]
                    value = LETTER_VALUES[hebrew_letter]
                    yield LetterBreakdown(
                        source=normalized[idx : idx + span],
                        letter=hebrew_letter,
                        value=value,
                    )
                    idx += span
                    break
            else:
                mapped = TRANSLITERATED_SINGLE.get(upper_name[idx])
                if mapped:
                    # Some mappings (e.g. "X") expand to multiple Hebrew letters.
                    for letter in mapped:
                        value = LETTER_VALUES.get(letter)
                        if value is None:
                            continue
                        yield LetterBreakdown(
                            source=normalized[idx],
                            letter=letter,
                            value=value,
                        )
                    idx += 1
                    continue
        # Characters without a mapping are skipped.
        idx += 1


def gematria_value(name: str) -> Tuple[int, List[LetterBreakdown]]:
    """Return the gematria value for ``name`` and the letter breakdown."""

    breakdown = list(iter_gematria_letters(name))
    total = sum(item.value for item in breakdown)
    return total, breakdown


def format_breakdown(breakdown: Sequence[LetterBreakdown]) -> str:
    """Render a human-friendly description of the gematria breakdown."""

    parts = [f"{item.source}→{item.letter}({item.value})" for item in breakdown]
    return "+".join(parts) if parts else "(no letters counted)"


def main() -> None:
    print("Hebrew Numerology (Gematria) Calculator")
    print("Enter names using Hebrew characters or basic transliterations.")
    print()

    first = input("First name: ")
    middle = input("Middle name (press Enter if none): ")
    last = input("Last name: ")

    components = [("First", first), ("Middle", middle), ("Last", last)]

    grand_total = 0
    for label, name in components:
        if not name.strip():
            continue
        total, breakdown = gematria_value(name)
        grand_total += total
        print(f"\n{label} name value: {total}")
        print(f"  Breakdown: {format_breakdown(breakdown)}")

    print("\nCombined total value:", grand_total)


if __name__ == "__main__":
    main()
