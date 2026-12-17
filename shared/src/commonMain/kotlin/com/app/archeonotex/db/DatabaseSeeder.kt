package com.app.archeonotex.db

import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.domain.repository.project.DeadlineTitles
import com.app.archeonotex.domain.repository.project.syncDeadlineReminders
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid



private const val SEED_DEMO_DATA = false

private val DEMO_DEADLINE_TITLES = DeadlineTitles(
    permitExpiry = "Wygaśnięcie pozwolenia",
    reportDeadline = "Termin sprawozdania",
)


fun seedDatabaseIfNeeded(database: ArcheoNoteX, preferences: AppPreferences) {
    val users = database.usersQueries

    val active = preferences.activeUserId?.let { users.getUserById(id = it).executeAsOneOrNull() }
    if (active != null) return

    val anyUser = users.getFirstUser().executeAsOneOrNull()
    if (anyUser != null) {
        preferences.activeUserId = anyUser.id
        return
    }

    val userId = Uuid.random().toString()
    val now = Clock.System.now()
    database.transaction {
        users.insertUser(
            id = userId,
            email = null,
            fullName = null,
            provider = "GHOST",
            providerId = null,
            subscription = "FREE",
            createdAt = now,
            updatedAt = now,
        )
        if (SEED_DEMO_DATA) DemoDataSeeder(database, userId).seed()
    }
    preferences.activeUserId = userId
}


private class SeededSite(val id: String, val latitude: Double, val longitude: Double, val altitude: Double)

private class DemoDataSeeder(
    private val db: ArcheoNoteX,
    private val userId: String,
) {
    private val outbox = OutboxRecorder(db.sync_outboxQueries)
    private val tz = TimeZone.currentSystemDefault()
    private val today: LocalDate = Clock.System.todayIn(tz)
    private var pointIndex = 0

    fun seed() {
        seedBiskupin()
        seedBydgoszcz()
        seedKruszwica()
        seedGniezno()
        seedFordon()
    }


    private fun seedBiskupin() {
        val projectId = project(
            name = "Wykopaliska Biskupin - Sektor 3",
            description = "Badania wykopaliskowe osady obronnej kultury łużyckiej, sezon 2026",
            permitNumber = "WKZ.5161.45.2026",
            permitIssuedAt = day(-65),
            permitExpiresAt = day(5),
            reportDeadlineAt = day(60),
            latitude = 52.787,
            longitude = 17.738,
            locationName = "Biskupin",
            createdAt = at(daysAgo = 60, hour = 8),
        )

        val settlement = site(
            projectId = projectId,
            locality = "Biskupin",
            name = null,
            localityNumber = "4",
            azpArea = "45-35",
            azpNumber = "12",
            description = "Osada obronna kultury łużyckiej",
            latitude = 52.787,
            longitude = 17.738,
            altitude = 80.0,
            createdAt = at(daysAgo = 58, hour = 9),
        )
        note(
            settlement, "Wytyczenie wykopu I/2026",
            "Wykop 5 × 5 m w ćwiartce NE. Ustawiono punkty osnowy i wykonano zdjęcia stanu przed rozpoczęciem prac.",
            daysAgo = 55, hour = 8, minute = 30,
        )
        note(
            settlement, "Zdjęcie warstwy humusu",
            "Humus o miąższości ok. 30 cm. W spągu pojedyncze ułamki ceramiki ręcznie lepionej.",
            daysAgo = 40, hour = 10, minute = 15,
        )
        note(
            settlement, "Warstwa II – spalenizna",
            "Wyraźny poziom spalenizny z węglami drzewnymi na głębokości 60–75 cm. Pobrano próbki do datowania C14.",
            daysAgo = 21, hour = 13, minute = 40,
        )
        note(
            settlement, "Obiekt 7 – relikty konstrukcji drewnianej",
            "Belki dębowe w układzie rusztowym. Drewno w dobrym stanie, zabezpieczone folią i zwilżane.",
            daysAgo = 3, hour = 11, minute = 5,
        )
        artifact(
            settlement, number = "1", name = "Fragment naczynia", material = "ceramika",
            dimensions = "7,5 × 5,2 × 0,8 cm", weight = 46.0, conditionState = "Dobry, krawędzie lekko wytarte",
            context = "Wykop I, warstwa II", depth = 65.0, daysAgo = 40, hour = 11,
        )
        artifact(
            settlement, number = "2", name = "Przęślik", material = "glina",
            dimensions = "śr. 3,1 cm, wys. 1,8 cm", weight = 18.5, conditionState = "Kompletny",
            context = "Wykop I, warstwa II", depth = 70.0, daysAgo = 21, hour = 14,
        )
        artifact(
            settlement, number = "3", name = "Szpila z główką tarczowatą", material = "brąz",
            dimensions = "dł. 11,4 cm", weight = 9.2, conditionState = "Skorodowana, zielona patyna",
            context = "Wykop I, obiekt 7", depth = 82.0, daysAgo = 21, hour = 15,
        )
        artifact(
            settlement, number = "4", name = "Paciorek", material = "szkło",
            dimensions = "śr. 0,9 cm", weight = 0.6, conditionState = "Kompletny",
            context = "Wykop I, warstwa II (przesiewanie)", depth = 68.0, daysAgo = 20, hour = 10,
        )
        artifact(
            settlement, number = "5", name = "Kość zwierzęca ze śladami cięcia", material = "kość",
            dimensions = "dł. 14 cm", weight = 52.3, conditionState = "Fragmentaryczna",
            context = "Wykop I, obiekt 7", depth = 85.0, daysAgo = 3, hour = 12,
        )

        val survey = site(
            projectId = projectId,
            locality = "Gąsawa",
            name = null,
            localityNumber = "7",
            azpArea = "45-35",
            azpNumber = "31",
            description = "Ślady osadnictwa wczesnośredniowiecznego, badania powierzchniowe",
            latitude = 52.772,
            longitude = 17.747,
            altitude = 95.0,
            createdAt = at(daysAgo = 52, hour = 9),
        )
        note(
            survey, "Prospekcja powierzchniowa",
            "Zebrano materiał ruchomy z pola ornego, ok. 40 ułamków ceramiki. Bez wydzielonych artefaktów.",
            daysAgo = 50, hour = 14,
        )

        val shore = site(
            projectId = projectId,
            locality = "Biskupin",
            name = "Strefa przybrzeżna",
            localityNumber = "18",
            azpArea = "45-35",
            azpNumber = "26",
            description = "Rozpoznanie sondażowe przy brzegu jeziora",
            latitude = 52.7905,
            longitude = 17.7355,
            altitude = 78.0,
            createdAt = at(daysAgo = 31, hour = 8),
        )
        note(
            shore, "Sondaż S-1",
            "Sondaż 2 × 1 m. Od głębokości 90 cm warstwy torfowe, wysoki poziom wody gruntowej.",
            daysAgo = 30, hour = 9,
        )
        note(
            shore, "Sondaż S-2 – pale",
            "Natrafiono na wierzchołki pali drewnianych. Wykonano pomiar GPS i szkic.",
            daysAgo = 12, hour = 12, minute = 20,
        )
        artifact(
            shore, number = "1", name = "Fragment naczynia z ornamentem", material = "ceramika",
            dimensions = "4,3 × 3,8 cm", weight = 21.0, conditionState = "Dobry",
            context = "Sondaż S-1", depth = 95.0, daysAgo = 30, hour = 10,
        )
        artifact(
            shore, number = "2", name = "Wiór krzemienny", material = "krzemień",
            dimensions = "dł. 3,6 cm", weight = 4.1, conditionState = "Kompletny",
            context = "Sondaż S-2", depth = 110.0, daysAgo = 12, hour = 13,
        )

        reminder(
            projectId,
            title = "Zrób synchronizację offline",
            description = "Wymagane wysłanie zdjęć z wczoraj",
            remindAt = day(0),
        )
    }

    private fun seedBydgoszcz() {
        val projectId = project(
            name = "Bydgoszcz – Stare Miasto, ul. Długa",
            description = "Nadzór archeologiczny i badania ratownicze przy wymianie sieci wodociągowej",
            permitNumber = "WKZ.5161.87.2026",
            permitIssuedAt = day(-88),
            permitExpiresAt = day(100),
            reportDeadlineAt = day(130),
            latitude = 53.1231,
            longitude = 18.0003,
            locationName = "Bydgoszcz",
            createdAt = at(daysAgo = 85, hour = 8),
        )

        val street = site(
            projectId = projectId,
            locality = "Bydgoszcz",
            name = "Stare Miasto",
            localityNumber = "1",
            azpArea = "28-38",
            azpNumber = "52",
            description = "Nawarstwienia miejskie od XIV do XIX w.",
            latitude = 53.1231,
            longitude = 18.0003,
            altitude = 40.0,
            createdAt = at(daysAgo = 84, hour = 9),
        )
        note(
            street, "Rozpoczęcie nadzoru",
            "Wykop liniowy pod wodociąg, szerokość 1,2 m. Do głębokości 80 cm nasypy współczesne.",
            daysAgo = 82, hour = 7, minute = 45,
        )
        note(
            street, "Relikty bruku",
            "Na głębokości 1,1 m bruk z otoczaków, prawdopodobnie XVII–XVIII w. Wykonano rysunek planu.",
            daysAgo = 70, hour = 10, minute = 30,
        )
        note(
            street, "Warstwa późnośredniowieczna",
            "Warstwa organiczna z dużą ilością skóry i drewna. Pobrano próbki do analiz.",
            daysAgo = 45, hour = 13, minute = 10,
        )
        note(
            street, "Fundament ceglany",
            "Fragment fundamentu z cegły gotyckiej. Wątek muru do weryfikacji po oczyszczeniu.",
            daysAgo = 6, hour = 9, minute = 50,
        )
        artifact(
            street, number = "1", name = "Fajka gliniana – fragment cybucha", material = "glina biała",
            dimensions = "dł. 4,2 cm", weight = 6.8, conditionState = "Fragment",
            context = "Wykop liniowy, nasyp nowożytny", depth = 60.0, daysAgo = 80, hour = 12,
        )
        artifact(
            street, number = "2", name = "Moneta – szeląg", material = "miedź",
            dimensions = "śr. 1,6 cm", weight = 1.2, conditionState = "Silnie skorodowana",
            context = "Warstwa nad brukiem", depth = 105.0, daysAgo = 70, hour = 11,
        )
        artifact(
            street, number = "3", name = "Kafel piecowy płytowy", material = "ceramika szkliwiona",
            dimensions = "12 × 9 cm (fragment)", weight = 210.0, conditionState = "Fragmentaryczny, zielone szkliwo",
            context = "Warstwa nowożytna", depth = 90.0, daysAgo = 62, hour = 14,
        )
        artifact(
            street, number = "4", name = "Fragment naczynia siwego", material = "ceramika",
            dimensions = "5,6 × 4,0 cm", weight = 28.4, conditionState = "Dobry",
            context = "Warstwa późnośredniowieczna", depth = 140.0, daysAgo = 45, hour = 13,
        )
        artifact(
            street, number = "5", name = "Podeszwa obuwia", material = "skóra",
            dimensions = "dł. 19 cm", weight = 35.0, conditionState = "Wilgotna, przechowywana w wodzie",
            context = "Warstwa późnośredniowieczna", depth = 150.0, daysAgo = 44, hour = 10,
        )

        val podwale = site(
            projectId = projectId,
            locality = "Bydgoszcz",
            name = "Stare Miasto",
            localityNumber = "2",
            azpArea = "28-38",
            azpNumber = "53",
            description = "Odcinek przy ul. Podwale, kontrola wykopu",
            latitude = 53.1240,
            longitude = 17.9984,
            altitude = 38.0,
            createdAt = at(daysAgo = 25, hour = 8),
        )
        note(
            podwale, "Odcinek przy ul. Podwale",
            "Brak nawarstwień kulturowych, wykop w calcu na głębokość 0,6 m.",
            daysAgo = 20, hour = 11,
        )

        reminder(
            projectId,
            title = "Odbierz wyniki analiz z laboratorium",
            description = "Próbki z warstwy późnośredniowiecznej (wykop przy ul. Długiej).",
            remindAt = day(-1),
        )
        reminder(
            projectId,
            title = "Przekaż artefakty do muzeum",
            description = "Ustal termin przekazania materiału ruchomego.",
            remindAt = day(20),
        )
    }

    private fun seedKruszwica() {
        val projectId = project(
            name = "Kruszwica – Wzgórze Zamkowe",
            description = "Sondaże weryfikacyjne przy reliktach zamku",
            permitNumber = "WKZ.5161.140.2026",
            permitIssuedAt = day(-95),
            permitExpiresAt = day(150),
            reportDeadlineAt = day(210),
            latitude = 52.6745,
            longitude = 18.3335,
            locationName = "Kruszwica",
            createdAt = at(daysAgo = 100, hour = 8),
        )

        val castle = site(
            projectId = projectId,
            locality = "Kruszwica",
            name = "Wzgórze Zamkowe",
            localityNumber = "1",
            azpArea = "44-43",
            azpNumber = "7",
            description = "Relikty zamku murowanego z XIV w.",
            latitude = 52.6745,
            longitude = 18.3335,
            altitude = 85.0,
            createdAt = at(daysAgo = 98, hour = 9),
        )
        note(
            castle, "Sondaż przy wieży",
            "Sondaż 2 × 2 m przy fundamencie wieży. Zarejestrowano warstwę gruzu ceglanego.",
            daysAgo = 90, hour = 9, minute = 15,
        )
        note(
            castle, "Ława fundamentowa",
            "Odsłonięto kamienną ławę fundamentową, wykonano rysunek i dokumentację fotograficzną.",
            daysAgo = 60, hour = 11, minute = 30,
        )
        artifact(
            castle, number = "1", name = "Grot bełtu kuszy", material = "żelazo",
            dimensions = "dł. 6,1 cm", weight = 14.7, conditionState = "Skorodowany",
            context = "Sondaż przy wieży, warstwa gruzu", depth = 120.0, daysAgo = 88, hour = 10,
        )
        artifact(
            castle, number = "2", name = "Cegła z odciskiem łapy zwierzęcia", material = "ceramika budowlana",
            dimensions = "28 × 13 × 9 cm", weight = 3650.0, conditionState = "Kompletna, obtłuczony narożnik",
            context = "Sondaż przy wieży", depth = 95.0, daysAgo = 60, hour = 12,
        )

        reminder(
            projectId,
            title = "Uzgodnij odbiór prac z konserwatorem",
            description = "Oględziny przed zasypaniem sondażu.",
            remindAt = day(14),
        )
    }

    private fun seedGniezno() {
        val projectId = project(
            name = "Gniezno – Wzgórze Lecha",
            description = "Badania weryfikacyjne nawarstwień grodowych. Prace terenowe zakończone.",
            permitNumber = "WKZ.5161.12.2026",
            permitIssuedAt = day(-170),
            permitExpiresAt = day(-10),
            reportDeadlineAt = day(3),
            latitude = 52.5356,
            longitude = 17.5872,
            locationName = "Gniezno",
            createdAt = at(daysAgo = 165, hour = 8),
        )

        val stronghold = site(
            projectId = projectId,
            locality = "Gniezno",
            name = "Wzgórze Lecha",
            localityNumber = "1",
            azpArea = "40-36",
            azpNumber = "1",
            description = "Gród wczesnośredniowieczny, nawarstwienia przy wale",
            latitude = 52.5356,
            longitude = 17.5872,
            altitude = 120.0,
            createdAt = at(daysAgo = 160, hour = 9),
        )
        note(
            stronghold, "Wykop II – otwarcie",
            "Wykop 4 × 4 m przy linii wału. Usunięto nasypy z XX w.",
            daysAgo = 150, hour = 8,
        )
        note(
            stronghold, "Wał grodu – konstrukcja",
            "Konstrukcja skrzyniowa z dębowych belek, wypełnienie gliniano-kamienne.",
            daysAgo = 120, hour = 12,
        )
        note(
            stronghold, "Zakończenie prac terenowych",
            "Wykop zasypany, teren uporządkowany. Do przygotowania sprawozdanie.",
            daysAgo = 95, hour = 15, minute = 30, withLocation = false,
        )
        artifact(
            stronghold, number = "1", name = "Grot strzały", material = "żelazo",
            dimensions = "dł. 7,8 cm", weight = 12.4, conditionState = "Skorodowany",
            context = "Wykop II, wał", depth = 180.0, daysAgo = 140, hour = 10,
        )
        artifact(
            stronghold, number = "2", name = "Fragment naczynia z ornamentem falistym", material = "ceramika",
            dimensions = "6,2 × 4,9 cm", weight = 33.0, conditionState = "Dobry",
            context = "Wykop II, warstwa III", depth = 150.0, daysAgo = 130, hour = 13,
        )
        artifact(
            stronghold, number = "3", name = "Kabłączek skroniowy", material = "srebro",
            dimensions = "śr. 2,4 cm", weight = 1.9, conditionState = "Kompletny",
            context = "Wykop II, warstwa III", depth = 160.0, daysAgo = 118, hour = 11,
        )
    }

    private fun seedFordon() {
        val projectId = project(
            name = "Fordon – rozpoznanie powierzchniowe",
            description = "Badania powierzchniowe AZP zaplanowane na wiosnę. Pozwolenie jeszcze niewydane.",
            permitNumber = null,
            permitIssuedAt = null,
            permitExpiresAt = null,
            reportDeadlineAt = null,
            latitude = 53.1475,
            longitude = 18.1700,
            locationName = "Bydgoszcz-Fordon",
            createdAt = at(daysAgo = 210, hour = 8),
        )

        reminder(
            projectId,
            title = "Złóż wniosek o pozwolenie",
            description = "Wniosek do WUOZ wraz z programem badań.",
            remindAt = day(7),
        )
    }


    private fun day(offset: Int): LocalDate = today.plus(offset, DateTimeUnit.DAY)

    private fun at(daysAgo: Int, hour: Int, minute: Int = 0): Instant =
        LocalDateTime(day(-daysAgo), LocalTime(hour, minute)).toInstant(tz)

    private fun project(
        name: String,
        description: String?,
        permitNumber: String?,
        permitIssuedAt: LocalDate?,
        permitExpiresAt: LocalDate?,
        reportDeadlineAt: LocalDate?,
        latitude: Double?,
        longitude: Double?,
        locationName: String?,
        createdAt: Instant,
    ): String {
        val id = Uuid.random().toString()
        db.projectQueries.insertProject(
            id = id,
            userId = userId,
            name = name,
            description = description,
            permitNumber = permitNumber,
            permitIssuedAt = permitIssuedAt,
            permitExpiresAt = permitExpiresAt,
            reportDeadlineAt = reportDeadlineAt,
            latitude = latitude,
            longitude = longitude,
            locationName = locationName,
            now = createdAt,
        )
        outbox.record(SyncEntityType.PROJECT, id, SyncOperation.CREATE)
        db.syncDeadlineReminders(
            userId = userId,
            projectId = id,
            permitExpiresAt = permitExpiresAt,
            reportDeadlineAt = reportDeadlineAt,
            titles = DEMO_DEADLINE_TITLES,
            now = createdAt,
            outbox = outbox,
        )
        return id
    }

    private fun site(
        projectId: String,
        locality: String,
        name: String?,
        localityNumber: String?,
        azpArea: String?,
        azpNumber: String?,
        description: String?,
        latitude: Double,
        longitude: Double,
        altitude: Double,
        createdAt: Instant,
    ): SeededSite {
        val id = Uuid.random().toString()
        db.sitesQueries.insertSite(
            id = id,
            projectId = projectId,
            userId = userId,
            locality = locality,
            name = name,
            localityNumber = localityNumber,
            azpArea = azpArea,
            azpNumber = azpNumber,
            description = description,
            latitude = latitude,
            longitude = longitude,
            now = createdAt,
        )
        outbox.record(SyncEntityType.SITE, id, SyncOperation.CREATE)
        return SeededSite(id, latitude, longitude, altitude)
    }

    private fun note(
        site: SeededSite,
        title: String,
        content: String?,
        daysAgo: Int,
        hour: Int,
        minute: Int = 0,
        withLocation: Boolean = true,
    ) {
        val id = Uuid.random().toString()
        val recordedAt = at(daysAgo, hour, minute)
        val (latitude, longitude) = nearby(site)
        db.notesQueries.insertNote(
            id = id,
            siteId = site.id,
            userId = userId,
            title = title,
            content = content,
            latitude = if (withLocation) latitude else null,
            longitude = if (withLocation) longitude else null,
            altitude = if (withLocation) site.altitude else null,
            recordedAt = recordedAt,
            now = recordedAt,
        )
        outbox.record(SyncEntityType.NOTE, id, SyncOperation.CREATE)
    }

    private fun artifact(
        site: SeededSite,
        number: String,
        name: String,
        material: String?,
        dimensions: String?,
        weight: Double?,
        conditionState: String?,
        context: String?,
        depth: Double?,
        daysAgo: Int,
        hour: Int,
        minute: Int = 0,
    ) {
        val id = Uuid.random().toString()
        val recordedAt = at(daysAgo, hour, minute)
        val (latitude, longitude) = nearby(site)
        db.artifactsQueries.insertArtifact(
            id = id,
            siteId = site.id,
            userId = userId,
            artifactNumber = number,
            name = name,
            material = material,
            dimensions = dimensions,
            weight = weight,
            conditionState = conditionState,
            context = context,
            depth = depth,
            latitude = latitude,
            longitude = longitude,
            recordedAt = recordedAt,
            now = recordedAt,
        )
        outbox.record(SyncEntityType.ARTIFACT, id, SyncOperation.CREATE)
    }

    private fun reminder(
        projectId: String,
        title: String,
        description: String?,
        remindAt: LocalDate,
    ) {
        val id = Uuid.random().toString()
        db.remindersQueries.insertReminder(
            id = id,
            projectId = projectId,
            userId = userId,
            title = title,
            description = description,
            type = "CUSTOM",
            remindAt = remindAt,
            daysBefore = null,
            now = Clock.System.now(),
        )
        outbox.record(SyncEntityType.REMINDER, id, SyncOperation.CREATE)
    }

    private fun nearby(site: SeededSite): Pair<Double, Double> {
        val step = pointIndex++ % 6
        return Pair(site.latitude + step * 0.00012, site.longitude + step * 0.00018)
    }
}