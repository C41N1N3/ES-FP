# Notes App

A simple Java application for managing notes with basic CRUD operations.

## Project Structure

```
src/
├── main/java/notes_app/
│   ├── Note.java          # Note entity class
│   ├── NoteService.java   # Service layer with business logic
│   └── Main.java          # Demo application
└── test/java/notes_app/
    ├── NoteTest.java      # Unit tests for Note class
    └── NoteServiceTest.java # Unit tests for NoteService class

# Build and Test Files
pom.xml                   # Maven project configuration
show-coverage.sh          # Terminal coverage display script
target/site/jacoco/       # Generated coverage reports

# CI/CD
.github/workflows/        # GitHub Actions workflows
  └── ci.yml             # Full CI with matrix testing
```

## Fitur Baru (Web UI, tag, pin, penyimpanan file)

Jalankan `mvn compile && java -cp target/classes notes_app.Main` lalu buka http://localhost:8080. Diagram arsitektur sebelum/sesudah ada di [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Features

- **Note Management**: Create, read, update, and delete notes
- **Automatic Timestamps**: Tracks `created_on` and `updated_on` timestamps
- **Input Validation**: Validates title and content requirements
- **Search Functionality**: Find notes by title (case-insensitive partial match)
- **Sequential IDs**: Automatically generates unique IDs for notes

## Classes

### Note
- Represents a note with id, title, content, and timestamps
- Automatically updates `updated_on` when title or content changes
- Includes proper equals/hashCode implementation

### NoteService
- Manages all note operations (CRUD)
- In-memory storage using `ConcurrentHashMap`
- Input validation and error handling
- Search and utility methods

## Building and Running

### Prerequisites
- Java 11 or higher (minimum supported version)
- Maven 3.6 or higher

**Note**: This project is tested on Java 11 and 17. The `toList()` method (Java 16+) has been replaced with `collect(Collectors.toList())` for Java 11 compatibility.

### Continuous Integration
This project includes a GitHub Actions workflow that automatically runs tests on every push and pull request:

- **`.github/workflows/ci.yml`**: Full CI with Java 11 & 17 matrix testing, coverage uploads, and artifacts

The workflows will:
✅ Run all tests automatically  
✅ Generate coverage reports  
✅ Cache Maven dependencies for faster builds  
✅ Provide test summaries in pull requests  
✅ Upload coverage reports as build artifacts

### Build the Project
```bash
mvn clean compile
```

### Run Tests
```bash
# Run all tests
mvn test

# Run tests with verbose output
mvn test -X

# Run tests and skip compilation (if already compiled)
mvn surefire:test
```

### Run Tests with Code Coverage
```bash
# Run tests with JaCoCo coverage
mvn clean test

# View coverage report in terminal
./show-coverage.sh

# Open detailed HTML coverage report
open target/site/jacoco/index.html
```

### Coverage Information
The project uses JaCoCo for code coverage reporting. After running tests, you can:

- **Terminal Summary**: Run `./show-coverage.sh` for a quick overview
- **HTML Report**: Open `target/site/jacoco/index.html` for detailed coverage analysis
- **CSV Report**: Use `target/site/jacoco/jacoco.csv` for programmatic analysis

Current coverage metrics:
- **Note class**: 100% coverage (fully tested)
- **NoteService class**: 100% coverage (fully tested)
- **Main class**: 0% coverage (demo class, not tested)
- **Overall**: 67% instruction coverage, 100% branch coverage

### Run the Demo Application
```bash
mvn exec:java -Dexec.mainClass="notes_app.Main"
```

Or compile and run manually:
```bash
mvn compile
java -cp target/classes notes_app.Main
```

## Example Usage

```java
NoteService noteService = new NoteService();

// Add a note
Note note = noteService.addNote("Shopping List", "Milk, Bread, Eggs");

// Update a note
noteService.updateNote(note.getId(), "Updated Shopping List", "Milk, Bread, Eggs, Butter");

// Find notes by title
List<Note> results = noteService.findNotesByTitle("shopping");

// Delete a note
boolean deleted = noteService.deleteNote(note.getId());
```

## Testing

The project includes comprehensive unit tests covering:
- All CRUD operations
- Input validation
- Edge cases
- Error conditions
- Timestamp behavior

### Test Structure
- **NoteTest.java**: 9 test methods covering Note class functionality
- **NoteServiceTest.java**: 24 test methods covering all service operations
- **Total**: 33 test methods with 100% pass rate

### Running Tests
```bash
# Basic test execution
mvn test

# With coverage reporting
mvn clean test

# View coverage summary in terminal
./show-coverage.sh
```

### Test Coverage
The test suite provides excellent coverage of the core business logic:
- **100% method coverage** for Note and NoteService classes
- **100% branch coverage** ensuring all conditional logic is tested
- **100% line coverage** for business logic classes
- Comprehensive validation of edge cases and error conditions

## Design Decisions

- **In-memory Storage**: Simple HashMap for demonstration purposes
- **Atomic ID Generation**: Thread-safe ID generation using AtomicLong
- **Immutable Timestamps**: Created timestamp never changes, updated timestamp changes on modifications
- **Input Validation**: Strict validation for title (non-null, non-empty) and content (non-null)
- **Case-insensitive Search**: User-friendly search functionality

## Future Enhancements

- Database persistence
- User authentication
- Note categories/tags
- Rich text content
- File attachments
- REST API endpoints

---

## Dokumentasi Perubahan & Evolusi Perangkat Lunak (Software Evolution)

Bagian ini mendokumentasikan seluruh perubahan yang dilakukan pada proyek ini dalam rangka **Evolusi Perangkat Lunak (Software Evolution)** — mencakup eliminasi *code smells*, perbaikan *defect*, peningkatan keamanan *null* & *thread-safety*, serta penguatan *unit test* tanpa merusak kontrak API publik.

### Ringkasan Perubahan Berdasarkan Klasifikasi Swanson

| Klasifikasi Swanson | Commit | Ringkasan Perubahan |
| :--- | :--- | :--- |
| **Preventive & Corrective** | `2115075` | Refactoring *code smells* pada `Note`, `NoteService`, `Main`, pembersihan dependensi `pom.xml`, perbaikan *null/thread-safety*, dan penambahan tes dasar. |
| **Corrective** | `e7b5165` | Perbaikan pelaporan status CI (`ci.yml`) yang selalu menampilkan sukses, serta perbaikan *weak/tautological test oracle* pada `NoteServiceTest.java`. |
| **Preventive** | `b45f403` | Penghapusan workflow CI duplikat (`test.yml`) dan penghapusan langkah *caching* Maven yang redundan di `ci.yml`. |
| **Perfective** | `180fdb6` | Penambahan *boundary unit tests* pada `NoteServiceTest.java` untuk pencarian spasi kosong, konten kosong, dan *no-op update*. |
| **Corrective** | `cd0ef87` | Perbaikan `show-coverage.sh` agar menghitung total *coverage* JaCoCo secara dinamis menggunakan `awk` (menghapus angka *hardcoded* dan potensi pembagian dengan nol). |
| **Preventive** | `c74c88c` | Injeksi `java.time.Clock` pada `Note` & `NoteService` dan penggantian `Thread.sleep(10)` yang *flaky* di *unit test* dengan `MutableClock` deterministik. |
| **Adaptive (Mode 5 — Migrasi)** | `11e0368` | Migrasi platform & *toolchain* dari Java 11 ke **Java 21 LTS** (`pom.xml` + `.github/workflows/ci.yml`), serta pembaruan plugin Maven, JUnit 5.11.4, dan JaCoCo 0.8.12 (*Scope Lock*: tanpa perubahan logika bisnis). |
| **Preventive (Mode 5 — Reengineering)** | `c193b01` | Ekstraksi batas arsitektur penyimpanan (`NoteRepository` & `InMemoryNoteRepository`) dari `NoteService` untuk memisahkan logika bisnis dari persistensi, disertai `InMemoryNoteRepositoryTest`. |

---

### Detail Perubahan per File dan Alasannya

#### 1. `src/main/java/notes_app/Note.java`
- **Inisialisasi timestamp atomik di konstruktor default:**
  - *Perubahan:* Mengganti dua pemanggilan terpisah `LocalDateTime.now()` menjadi satu variabel `LocalDateTime now = LocalDateTime.now()` untuk `createdOn` dan `updatedOn`.
  - *Alasan:* Dua pemanggilan `now()` secara terpisah dapat menghasilkan selisih waktu (nanodetik/milidetik) sehingga `createdOn` dan `updatedOn` tidak sama persis saat objek baru dibuat.
- **Ekstraksi metode helper `touch()`:**
  - *Perubahan:* Menggabungkan duplikasi `this.updatedOn = LocalDateTime.now()` di `setTitle()` dan `setContent()` ke dalam metode privat `touch()`.
  - *Alasan:* Menghilangkan *Duplicate Code* sehingga pembaruan timestamp terpusat di satu tempat.
- **Perbaikan bug `equals()` untuk ID `null`:**
  - *Perubahan:* Menambahkan pengecekan `if (id == null || note.id == null) return false;` pada `equals(Object o)`.
  - *Alasan:* Sebelumnya, `Objects.equals(id, note.id)` mengembalikan `true` untuk dua objek `Note` berbeda yang belum disimpan (keduanya memiliki `id == null`). Ini merupakan bug identitas entitas.

#### 2. `src/main/java/notes_app/NoteService.java`
- **Konsistensi *Thread-Safety* (`HashMap` -> `ConcurrentHashMap`):**
  - *Perubahan:* Mengganti `new HashMap<>()` menjadi `new ConcurrentHashMap<>()`.
  - *Alasan:* `idGenerator` sudah menggunakan `AtomicLong` yang *thread-safe*, tetapi penyimpanan `notes` sebelumnya memakai `HashMap` yang tidak *thread-safe*. Penggantian ini menghilangkan ketidakkonsistenan konkurensi.
- **Penanganan *Null-Safety* pada ID:**
  - *Perubahan:* Menambahkan validasi `id == null` di `findNoteById()` (mengembalikan `null`), `deleteNote()` (mengembalikan `false`), dan `updateNote()` (melempar `IllegalArgumentException`).
  - *Alasan:* `ConcurrentHashMap` melempar `NullPointerException` jika menerima *key* `null`, dan gagal lebih awal dengan pesan jelas lebih aman daripada error tidak terduga.
- **Eliminasi duplikasi validasi & keamanan *Locale*:**
  - *Perubahan:* Mengekstrak helper `isBlank(String)` (memanfaatkan `String.isBlank()` Java 11) dan `matchesTitle(Note, String)` menggunakan `Locale.ROOT`, serta mengembalikan `Collections.emptyList()` untuk pencarian kosong.
  - *Alasan:* Menghilangkan duplikasi `title == null || title.trim().isEmpty()` di 3 metode, mencegah potensi bug konversi huruf kecil yang bergantung pada *locale* sistem (misalnya *Turkish I bug*), dan menghindari alokasi `ArrayList` baru yang tidak perlu.

#### 3. `src/main/java/notes_app/Main.java`
- **Pemecahan *Long Method* pada `main()`:**
  - *Perubahan:* Memecah isi `main()` menjadi metode-metode kecil yang kohesif: `runDemo()`, `printAddedNotes()`, `printAllNotes()`, `printSearchResults()`, dan `printFinalState()`.
  - *Alasan:* Metode `main()` sebelumnya mencampur seluruh alur demo dan format pencetakan dalam satu blok panjang. Pemecahan ini meningkatkan keterbacaan dan modularitas tanpa mengubah output program.

#### 4. `pom.xml`
- **Pembersihan dependensi redundan:**
  - *Perubahan:* Menghapus deklarasi `junit-jupiter-api` dan `junit-jupiter-engine` yang terpisah, menyisakan `junit-jupiter`.
  - *Alasan:* Artefak agregator `org.junit.jupiter:junit-jupiter` sudah menyertakan `junit-jupiter-api` dan `junit-jupiter-engine` secara transitif, sehingga deklarasi ganda tersebut redundan.

#### 5. `.github/workflows/ci.yml` & `.github/workflows/test.yml`
- **Perbaikan bug pelaporan status CI (`ci.yml`):**
  - *Perubahan:* Menambahkan `id: test` pada langkah `mvn clean test` dan mengecek `steps.test.outcome == 'success'` pada ringkasan `if: always()`.
  - *Alasan:* Sebelumnya, ringkasan CI selalu mencetak `✅ All tests passed` meskipun pengujian sebenarnya gagal.
- **Penghapusan workflow duplikat & *cache* redundan:**
  - *Perubahan:* Menghapus `.github/workflows/test.yml` dan menghapus langkah `actions/cache@v4` di `ci.yml`.
  - *Alasan:* `test.yml` menduplikasi pekerjaan yang sudah dijalankan oleh `ci.yml` pada *trigger* yang sama, dan `actions/setup-java@v4` dengan `cache: 'maven'` sudah menangani *caching* `~/.m2` secara otomatis.

#### 6. `src/test/java/notes_app/NoteTest.java` & `src/test/java/notes_app/NoteServiceTest.java`
- **Perbaikan *Weak / Tautological Test Oracle* (`NoteServiceTest.testUpdateNote`):**
  - *Perubahan:* Menyimpan `LocalDateTime beforeUpdate = originalNote.getUpdatedOn()` sebelum memanggil `updateNote()`, lalu memverifikasi `updatedNote.getUpdatedOn().isAfter(beforeUpdate)`.
  - *Alasan:* Sebelumnya, tes membandingkan `updatedNote.getUpdatedOn().compareTo(originalNote.getUpdatedOn()) >= 0`. Karena `updateNote` memodifikasi objek yang sama secara *in-place*, kedua referensi menunjuk ke objek yang sama sehingga hasilnya selalu `0` (tes tidak akan pernah gagal meskipun timestamp gagal diperbarui).
- **Penambahan *Boundary & Edge-Case Tests*:**
  - *Perubahan:* Menambahkan tes untuk kesamaan timestamp awal & `equals` dengan ID `null` (`NoteTest`), serta penanganan ID `null`, pencarian spasi kosong (`"   "`), konten kosong (`""`), dan *no-op update* (`NoteServiceTest`).
  - *Alasan:* Memastikan perilaku batas (*boundary values*) dan perbaikan *defect* terlindungi dari regresi di masa depan.
- **Eliminasi *Flaky Tests* (`Thread.sleep`) dengan `MutableClock`:**
  - *Perubahan:* Menambahkan injeksi `Clock` opsional pada `Note` dan `NoteService` (default tetap `Clock.systemDefaultZone()` untuk kompatibilitas penuh), menambahkan helper `MutableClock.java` di direktori tes, dan mengganti seluruh `Thread.sleep(10)` di `NoteTest` serta `NoteServiceTest`.
  - *Alasan:* `Thread.sleep` membuat tes bergantung pada *wall-clock* sistem, lambat, dan rentan *flaky* di lingkungan CI. Dengan `MutableClock`, pengujian pembaruan timestamp menjadi 100% deterministik dan instan.

#### 7. `show-coverage.sh`
- **Perhitungan dinamis *Overall Coverage* & keamanan skrip:**
  - *Perubahan:* Menghapus angka *overall coverage* yang di-*hardcode* (`274/408`, `26/26`, dll.), mengganti pemrosesan CSV/`bc` dengan `awk` yang menghitung persentase per kelas dan total keseluruhan secara dinamis, menambahkan perlindungan pembagian dengan nol (`N/A`), menambahkan `set -euo pipefail`, dan mengembalikan *exit code* `1` jika `jacoco.csv` tidak ditemukan.
  - *Alasan:* Angka *hardcoded* tidak pernah berubah meskipun kode dan tes berkembang, menyebabkan laporan *coverage* menyesatkan; selain itu pembagian dengan `0` pada kelas tanpa percabangan (seperti `Main`) dan ketergantungan pada `bc` berisiko gagal di lingkungan minimal.

#### 8. Mode 5 — Migrasi Sistem (Java 11 -> Java 21 LTS) & Reengineering Arsitektur
- **Migrasi Platform & *Toolchain* (`pom.xml`, `.github/workflows/ci.yml`):**
  - *Perubahan:* Meningkatkan target kompilasi ke **Java 21 LTS** (`<maven.compiler.release>21</maven.compiler.release>`), memperbarui `maven-compiler-plugin` (`3.13.0`), `maven-surefire-plugin` (`3.5.2`), `jacoco-maven-plugin` (`0.8.12`), `junit-jupiter` (`5.11.4`), dan matriks CI ke JDK 21.
  - *Alasan:* Java 11 merupakan LTS lama; migrasi ke Java 21 LTS menjamin dukungan keamanan dan kompatibilitas ekosistem jangka panjang. Dilakukan dengan *Scope Lock* (terpisah dari perubahan logika bisnis) agar mudah di-*rollback* (`git revert 11e0368`).
- **Ekstraksi *Repository Boundary* (`NoteRepository.java`, `InMemoryNoteRepository.java`, `NoteService.java`, `InMemoryNoteRepositoryTest.java`):**
  - *Perubahan:* Memisahkan penyimpanan *in-memory* (`ConcurrentHashMap` + `AtomicLong`) dari `NoteService` ke antarmuka `NoteRepository` dan implementasi `InMemoryNoteRepository`, sambil menjaga konstruktor `NoteService()` dan `NoteService(Clock)` tetap 100% *backward-compatible*.
  - *Alasan:* Memisahkan tanggung jawab logika bisnis (validasi, pencarian) dari mekanisme persistensi. Dengan arsitektur berlapis (`Main -> NoteService -> NoteRepository <- InMemoryNoteRepository`), migrasi ke database SQL/file di masa depan dapat dilakukan secara inkremental (*Strangler Fig*) tanpa mengubah `NoteService`.
