# Eco-Cycle Android

Eco-Cycle adalah aplikasi Android pengelolaan sampah untuk petugas lapangan, berdasarkan UI Figma `Untitled`.

## Mulai cepat

1. Baca [docs/cara-akses.md](docs/cara-akses.md).
2. Buka folder ini lewat Android Studio.
3. Baca [docs/workflow-agents.md](docs/workflow-agents.md) sebelum membagi task.
4. Ikuti status di [progress-track.md](progress-track.md).

Untuk melihat task ini mudah di Codex, chat sudah dipin di sidebar dengan nama **Eco-Cycle — Implementasi Android**.

## Struktur

- `agents/` — instruksi dan ruang kerja tiap agent.
- `worktrees/` — checkout Git terpisah per agent.
- `docs/` — panduan penggunaan, dependency, dan arsitektur kerja.
- `automation/` — helper untuk Android Studio/SDK.
- `identitas-project.md`, `memo.md`, `skills.md`, `progress-track.md` — dokumen kendali project.

Project Android dasar sudah tersedia dan `./gradlew assembleDebug` sudah berhasil.
