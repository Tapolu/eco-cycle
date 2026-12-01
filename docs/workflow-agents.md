# Workflow Agent dan Worktree

## Struktur folder

```text
agents/
├── desainer/
├── coder/
├── qc/
└── dokumenter/
worktrees/
├── desainer/
├── coder/
├── qc/
└── dokumenter/
```

Folder `agents/` berisi instruksi peran. Folder `worktrees/` dipakai untuk checkout Git terpisah agar perubahan agent tidak saling menimpa.

## Aturan handoff

1. Orkestrator membaca semua memo.
2. Desainer mengirim audit UI dan daftar layar.
3. Coder mengimplementasikan berdasarkan handoff.
4. QC memeriksa build, flow, dan tampilan.
5. Dokumenter mencatat hasil singkat dan membersihkan task aktif yang sudah selesai.

Semua agent boleh berdiskusi, tetapi orkestrator tetap pemegang scope dan keputusan akhir.
