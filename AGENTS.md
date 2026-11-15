# anyweather

כללי המדף נמצאים ב-`E:\AI\AGENTS.md` (ב-Claude הם נטענים דרך `E:\AI\CLAUDE.md`). הקובץ הזה מוסיף רק מה שמיוחד לפרויקט, ו**גובר** על כללי המדף כשיש סתירה.

<!-- BEGIN core-rules v1 (generated from the shared core-rules.md; do not edit by hand) -->
## Core rules (apply to every agent)

- Read this file first. If `HANDOFF.local.md` exists next to it, read it too (local only, not in git).
- Never push, force-push or create remotes unless the owner explicitly asks. Work on a branch named `agent/<tool>-<topic>`; merge to `main` only through a pull request.
- Never commit or print secrets (`.env`, keys, tokens). Keep personal paths, emails and private repo names out of tracked files.
- Package managers: JavaScript uses `pnpm`, Python uses `uv`. Do not switch without being asked.
- Dev servers listen on `127.0.0.1` only, unless the owner asks otherwise.
- Do not delete or overwrite user data. Move it to an archive folder or ask first, and do a dry run before bulk changes.
- Make the smallest change that solves the task. Run this project's own check and test commands (see Run and Test in this file) and say what you ran and what you could not verify.
- If you have no access to the repository (a chat-only agent), return a unified diff or complete files, and list what the owner should verify.
<!-- END core-rules -->

## סוג הפרויקט

Gradle/Android

## הרצה ובדיקות

- לא תועד. להשלים כשחוזרים לעבוד על הפרויקט.

## מצב הריפו

- ריפו פרטי ב-GitHub (DrummingBird1/anyweather). נוצר ב-2026-10-23 מהקבצים שהיו בתיקייה.
- סודות ו-`.env` נשארים מקומיים ולא נכנסים לגיט.
- קבצים בינאריים גדולים (ארכיונים, וידאו, אודיו, קובצי הרצה) לא נכנסו לגיט. אם הם חלק מהפרויקט, להחליט על LFS או אחסון חיצוני.
- לא דוחפים ולא יוצרים remote בלי אישור מפורש.
