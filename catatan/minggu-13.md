# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
- Menambah anotasi validasi Jakarta pada `AsetRequest` (`@NotNull` untuk `jenis`, `@NotBlank` untuk `kode` dan `nama`) dan `@Valid` pada `AsetController.buat`.
- Melengkapi `GlobalExceptionHandler` sehingga validasi gagal, aturan domain dilanggar, kode ganda, aset tidak ada, dan JSON rusak menjadi `KesalahanApi` dengan status 400, 400, 409, 404, dan 400.
- Mengisi `LaporanController.asetPerJenis` dengan stream (`groupingBy` dan `counting`).
- Menulis kelas generik `Halaman<T>` dan endpoint `GET /api/aset/halaman`.
- Menulis entri A-10 di `docs/asumsi.md` tentang validasi `AsetRequest`.

## Keputusan desain
- Atribut khusus jenis tidak diberi `@NotNull` karena wajib atau tidaknya bergantung pada jenis. Pemeriksaannya tetap di `AsetFactory` (A-10).
- `IllegalArgumentException` dari factory dan model dipetakan ke 400, sehingga permintaan seperti kapasitas -5 tidak lagi menjadi 500 seperti di Minggu 12.
- Pesan validasi per field memakai `putIfAbsent` pada `LinkedHashMap`, supaya field yang punya dua pelanggaran tidak menimpa pesan pertama dan urutannya tetap.

## Generics: `Halaman<T>`

`Halaman<T>(List<T> isi, int halaman, int ukuran, long total)` membungkus hasil berhalaman untuk tipe isi apa pun. Tanpa generics, saya harus menulis `HalamanAset`, `HalamanPeminjaman`, dan seterusnya, atau memakai `Object` lalu casting yang baru gagal saat program berjalan. Dengan `T`, kompilator memastikan `Halaman<AsetResponse>` hanya berisi `AsetResponse`. Method `dari` juga generik (`<T> Halaman<T>`) sehingga tipenya disimpulkan dari daftar yang diberikan, dan kelas yang sama bisa dipakai ulang untuk peminjaman di Minggu 14.

## Kendala

- Pada uji pertama `uji.ps1 -Minggu 13`, dua tes gagal (`kodeKosongDitolakDenganPesanPerField` dan `jenisKosongDitolakDenganPesanPerField`) dengan pesan `No value at JSON path "$.kesalahan.kode"`. Log menunjukkan `AsetController#buat` sudah dijalankan dan model `Aset` yang menolak kode kosong (`IllegalArgumentException`), padahal seharusnya validasi menolaknya lebih dulu. Artinya `@Valid` atau anotasi di `AsetRequest` belum aktif saat tes dijalankan. Setelah memeriksa kedua file dan memastikan semuanya tersimpan, tes dijalankan ulang. [sesuaikan dengan penyebab yang kamu temukan]
- Terminal baru tidak membawa variabel `DB_URL`, sehingga `Minggu11DaoTest` tercatat `Skipped: 10`. Hasil hijau dengan tes dilewati tidak berarti, jadi `.env` dimuat lagi ke sesi PowerShell sebelum tes diulang.
- Port 5432 ternyata dipegang proses `postgres` dari PostgreSQL Windows yang saya pasang, bukan dari Docker. Layanan `postgresql-x64-19` dihentikan dan diubah ke Manual, lalu `docker compose down` dan `docker compose up -d`. Setelah itu port dipegang `wslrelay` (Docker) dan DBeaver bisa tersambung ke database `asetpinjam`.

## Penggunaan AI
- Alat yang dipakai: Claude (Anthropic).
- Bagian yang dibantu AI: Merancang kerangka `GlobalExceptionHandler`, `Halaman<T>`, dan `LaporanController`; penjelasan beda `@NotNull` dan `@NotBlank` serta kapan `@Valid` bekerja; membaca log tes yang gagal.
- Prompt utama: 
    1. "saya memiliki tugas week 13 yang mana saya sudah download protondb dan dbeaver, nah saya ingin membahasnya."
    2. Menempelkan log `uji.ps1 -Minggu 13` berisi dua kegagalan validasi
    3. Menempelkan lima berkas Minggu 13 dengan permintaan memeriksa kesalahan
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
- Satu hal yang saya pahami lebih baik sekarang: `@Valid` di parameter controller yang memicu validasi, dan kegagalannya dilempar sebagai `MethodArgumentNotValidException` sebelum method controller dijalankan. Tanpa `@Valid`, anotasi di `AsetRequest` tidak berpengaruh dan aturan baru ditolak belakangan oleh model sebagai `IllegalArgumentException`.

## Hasil tes
PS D:\oop-202601-250202939> .\scripts\uji.ps1 -Minggu 13
Menjalankan tes minggu 1 sampai 13  (groups: week1 | week2 | week3 | week4 | week5 | week6 | week7 | week8 | week9 | week10 | week11 | week12 | week13)
[INFO] Scanning for projects...
[INFO] ------------------------------------------------------------------------
[INFO] Reactor Build Order:
[INFO] 
[INFO] Aset-Pinjam (OOP 202601)                                           [pom]
[INFO] Aset-Pinjam Core (minggu 1-11)                                     [jar]
[INFO] Aset-Pinjam API (minggu 12-15)                                     [jar]
[INFO] 
[INFO] --------------------< id.ac.upb:asetpinjam-parent >---------------------
[INFO] Building Aset-Pinjam (OOP 202601) 0.1.0                            [1/3]
[INFO]   from pom.xml
[INFO] --------------------------------[ pom ]---------------------------------
[INFO] 
[INFO] ---------------------< id.ac.upb:asetpinjam-core >----------------------
[INFO] Building Aset-Pinjam Core (minggu 1-11) 0.1.0                      [2/3]
[INFO]   from core\pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- resources:3.3.1:resources (default-resources) @ asetpinjam-core ---
[INFO] Copying 0 resource from src\main\resources to target\classes
[INFO] Copying 1 resource from src\main\resources to target\classes
[INFO] 
[INFO] --- compiler:3.14.1:compile (default-compile) @ asetpinjam-core ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- resources:3.3.1:testResources (default-testResources) @ asetpinjam-core ---
[INFO] skip non existing resourceDirectory D:\oop-202601-250202939\core\src\test\resources
[INFO] 
[INFO] --- compiler:3.14.1:testCompile (default-testCompile) @ asetpinjam-core ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- surefire:3.5.6:test (default-test) @ asetpinjam-core ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO] 
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.419 s -- in id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.FactoryDanDendaTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.540 s -- in id.ac.upb.asetpinjam.mahasiswa.FactoryDanDendaTest
[INFO] Running id.ac.upb.asetpinjam.mahasiswa.KuotaDanStatusTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.721 s -- in id.ac.upb.asetpinjam.mahasiswa.KuotaDanStatusTest
[INFO] Running id.ac.upb.asetpinjam.Minggu01Test
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.181 s -- in id.ac.upb.asetpinjam.Minggu01Test
[INFO] Running id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.542 s -- in id.ac.upb.asetpinjam.Minggu02AsetTest
[INFO] Running id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.256 s -- in id.ac.upb.asetpinjam.Minggu03HierarkiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.314 s -- in id.ac.upb.asetpinjam.Minggu04PolimorfismeTest
[INFO] Running id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.093 s -- in id.ac.upb.asetpinjam.Minggu05AbstraksiTest
[INFO] Running id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.175 s -- in id.ac.upb.asetpinjam.Minggu06DokumenTest
[INFO] Running id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.187 s -- in id.ac.upb.asetpinjam.Minggu07JadwalTest
[INFO] Running id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.570 s -- in id.ac.upb.asetpinjam.Minggu09ExceptionTest
[INFO] Running id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.241 s -- in id.ac.upb.asetpinjam.Minggu10PatternTest
[INFO] Running id.ac.upb.asetpinjam.Minggu11DaoTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 26.64 s -- in id.ac.upb.asetpinjam.Minggu11DaoTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 92, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] 
[INFO] ----------------------< id.ac.upb:asetpinjam-api >----------------------
[INFO] Building Aset-Pinjam API (minggu 12-15) 0.1.0                      [3/3]
[INFO]   from api\pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- resources:3.3.1:resources (default-resources) @ asetpinjam-api ---
[INFO] Copying 1 resource from src\main\resources to target\classes
[INFO] Copying 0 resource from src\main\resources to target\classes
[INFO] 
[INFO] --- compiler:3.14.1:compile (default-compile) @ asetpinjam-api ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- resources:3.3.1:testResources (default-testResources) @ asetpinjam-api ---
[INFO] skip non existing resourceDirectory D:\oop-202601-250202939\api\src\test\resources
[INFO] 
[INFO] --- compiler:3.14.1:testCompile (default-testCompile) @ asetpinjam-api ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- surefire:3.5.6:test (default-test) @ asetpinjam-api ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO] 
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running id.ac.upb.asetpinjam.api.Minggu12AsetApiTest
20:42:41.589 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [id.ac.upb.asetpinjam.api.Minggu12AsetApiTest]: Minggu12AsetApiTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
20:42:42.842 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration id.ac.upb.asetpinjam.api.AsetPinjamApplication for test class id.ac.upb.asetpinjam.api.Minggu12AsetApiTest

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.16)

2026-12-24T20:42:47.056+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : Starting Minggu12AsetApiTest using Java 21.0.12.1 with PID 14888 (started by gilan in D:\oop-202601-250202939\api)
2026-12-24T20:42:47.090+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : No active profile set, falling back to 1 default profile: "default"
2026-12-24T20:42:57.660+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-24T20:42:57.661+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-24T20:42:57.666+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-24T20:42:57.782+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu12AsetApiTest          : Started Minggu12AsetApiTest in 13.36 seconds (process running for 22.335)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (C:\Users\gilan\.m2\repository\net\bytebuddy\byte-buddy-agent\1.17.8\byte-buddy-agent-1.17.8.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 23.54 s -- in id.ac.upb.asetpinjam.api.Minggu12AsetApiTest
[INFO] Running id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
2026-12-24T20:43:04.180+07:00  INFO 14888 --- [asetpinjam-api] [           main] t.c.s.AnnotationConfigContextLoaderUtils : Could not detect default configuration classes for test class [id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest]: Minggu13LanjutanApiTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
2026-12-24T20:43:04.253+07:00  INFO 14888 --- [asetpinjam-api] [           main] .b.t.c.SpringBootTestContextBootstrapper : Found @SpringBootConfiguration id.ac.upb.asetpinjam.api.AsetPinjamApplication for test class id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
2026-12-24T20:43:08.301+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.springdoc.api.AbstractOpenApiResource  : Init duration for springdoc-openapi is: 3587 ms

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.16)

2026-12-24T20:43:09.151+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 14888 (started by gilan in D:\oop-202601-250202939\api)
2026-12-24T20:43:09.152+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
2026-12-24T20:43:12.631+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-24T20:43:12.632+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-24T20:43:12.642+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-24T20:43:12.756+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 3.921 seconds (process running for 37.309)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.16)

2026-12-24T20:43:13.287+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 14888 (started by gilan in D:\oop-202601-250202939\api)
2026-12-24T20:43:13.287+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
2026-12-24T20:43:15.540+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-24T20:43:15.543+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-24T20:43:15.544+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-12-24T20:43:15.563+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 2.462 seconds (process running for 40.117)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.16)

2026-12-24T20:43:16.152+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 14888 (started by gilan in D:\oop-202601-250202939\api)
2026-12-24T20:43:16.165+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
2026-12-24T20:43:18.216+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-24T20:43:18.249+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-24T20:43:18.268+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 19 ms
2026-12-24T20:43:18.654+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 2.609 seconds (process running for 43.207)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.16)

2026-12-24T20:43:19.769+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 14888 (started by gilan in D:\oop-202601-250202939\api)
2026-12-24T20:43:19.770+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
2026-12-24T20:43:22.831+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-24T20:43:22.831+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-24T20:43:22.833+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-24T20:43:22.842+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 3.664 seconds (process running for 47.396)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.16)

2026-12-24T20:43:23.175+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 14888 (started by gilan in D:\oop-202601-250202939\api)
2026-12-24T20:43:23.176+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
2026-12-24T20:43:25.035+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-24T20:43:25.048+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-24T20:43:25.055+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-24T20:43:25.114+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 2.15 seconds (process running for 49.668)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.16)

2026-12-24T20:43:25.344+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Starting Minggu13LanjutanApiTest using Java 21.0.12.1 with PID 14888 (started by gilan in D:\oop-202601-250202939\api)
2026-12-24T20:43:25.344+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : No active profile set, falling back to 1 default profile: "default"
2026-12-24T20:43:26.608+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-24T20:43:26.612+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-24T20:43:26.619+07:00  INFO 14888 --- [asetpinjam-api] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 3 ms
2026-12-24T20:43:26.631+07:00  INFO 14888 --- [asetpinjam-api] [           main] i.a.u.a.api.Minggu13LanjutanApiTest      : Started Minggu13LanjutanApiTest in 1.369 seconds (process running for 51.185)
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 22.71 s -- in id.ac.upb.asetpinjam.api.Minggu13LanjutanApiTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] Reactor Summary for Aset-Pinjam (OOP 202601) 0.1.0:
[INFO] 
[INFO] Aset-Pinjam (OOP 202601) ........................... SUCCESS [  0.073 s]
[INFO] Aset-Pinjam Core (minggu 1-11) ..................... SUCCESS [ 55.565 s]
[INFO] Aset-Pinjam API (minggu 12-15) ..................... SUCCESS [ 59.944 s]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  02:00 min
[INFO] Finished at: 2026-12-24T20:43:28+07:00
[INFO] ------------------------------------------------------------------------