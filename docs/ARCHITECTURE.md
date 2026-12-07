# Arsitektur Sistem: Sebelum dan Sesudah

## Sebelum (console demo, data hanya di memori)

```mermaid
flowchart LR
    Main["Main (demo console)"] --> Service[NoteService]
    Service --> Repo[["NoteRepository (interface)"]]
    Repo --> Mem[InMemoryNoteRepository]
    Service --> Note[Note]
    Mem -. "ConcurrentHashMap\n(urutan acak, hilang saat berhenti)" .-> RAM[(RAM)]
```

Keterbatasan: antarmuka hanya teks, data hilang saat aplikasi berhenti, urutan `getAllNotes()` tidak pasti, dan `updateNote` tidak memanggil repository (tidak aman untuk storage selain memori).

## Sesudah (web UI + REST API + penyimpanan file)

```mermaid
flowchart LR
    Browser["Browser\n(index.html: SPA modern, dark mode)"] -- "HTTP JSON" --> Web[WebServer\ncom.sun.net.httpserver]
    Web -- "GET /" --> UI[/resources/web/index.html/]
    Web -- "/api/notes" --> Service[NoteService]
    Web --> Json[Json util]
    Main["Main\n(web default, 'demo' = console)"] --> Web
    Service --> Repo[["NoteRepository (interface)"]]
    Repo --> Mem[InMemoryNoteRepository]
    Repo --> File[FileNoteRepository]
    File -- "tulis atomik" --> Disk[("notes.json")]
    File --> Json
    Service --> Note["Note\n+tags +pinned"]
```

### Perubahan utama
| Area | Sebelum | Sesudah |
|---|---|---|
| Bug | `updateNote` tidak menyimpan lewat repository; `findAll` urutan acak | `updateNote` memanggil `repository.save`; `findAll` terurut by id |
| Fitur | CRUD + cari judul | + tag, pin, pencarian judul/isi/tag, penyimpanan JSON permanen |
| UI | output console | Web UI responsif (kartu, pencarian langsung, filter tag, dark mode) |
| API | tidak ada | REST: `GET/POST /api/notes`, `PUT/DELETE /api/notes/{id}`, `POST /api/notes/{id}/pin` |
| Dependensi | JUnit | tetap hanya JUnit (HTTP server & JSON memakai JDK / kode sendiri) |

## Menjalankan
```bash
mvn compile exec:java   # atau: mvn package && java -cp target/classes notes_app.Main
java -cp target/classes notes_app.Main 8080   # buka http://localhost:8080
java -cp target/classes notes_app.Main demo   # demo console lama
```
