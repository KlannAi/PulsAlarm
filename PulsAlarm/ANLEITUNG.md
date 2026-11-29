# Puls-Alarm – Installation ohne Android Studio

## A. Am Mac: Apps von GitHub bauen lassen (ca. 10 Min.)
1. github.com → **Sign up** mit klannvitali@gmail.com (Benutzername frei wählbar).
2. Oben rechts **+** → **New repository** → Name `PulsAlarm` → **Public** → **Create repository**.
3. Auf der leeren Seite auf **uploading an existing file** klicken.
4. ZIP am Mac entpacken, den Ordner `PulsAlarm` öffnen, **alles darin markieren** (Cmd+A) und ins Browserfenster ziehen → unten **Commit changes**.
5. Oben **Add file** → **Create new file**. Als Namen exakt eintippen:
   `.github/workflows/build.yml`
   Inhalt: die Datei `build.yml` aus dem Ordner mit TextEdit öffnen, alles kopieren, einfügen → **Commit changes**.
6. Oben auf **Actions** klicken: „Apps bauen“ läuft (gelber Punkt). Nach ca. 5 Min. grüner Haken.
   Roter Haken → Screenshot an Claude schicken.

## B. Am Samsung-Handy: Handy-App installieren
1. Im Browser `github.com/DEIN-BENUTZERNAME/PulsAlarm/releases` öffnen.
2. **PulsAlarm-Handy.apk** antippen → herunterladen → öffnen → **Installieren**.
   (Fragt Samsung nach „Unbekannte Apps“: für den Browser erlauben.)
3. App-Info „Puls-Alarm“ → Akku → **Nicht eingeschränkt**.

## C. Uhr-App auf die Uhr bringen (über das Handy)
1. Auf derselben Releases-Seite **PulsAlarm-Uhr.apk** herunterladen.
2. Play Store: **Wear Installer 2** installieren.
3. Uhr: Einstellungen → Info zur Uhr → Software → 7× auf **Softwareversion** tippen.
   Dann Einstellungen → Entwickleroptionen → **ADB-Debugging** an + **Debuggen über WLAN** an.
   Uhr und Handy im selben WLAN.
4. Uhr: Debuggen über WLAN → **Neues Gerät koppeln** → zeigt IP, Port und Code.
5. Wear Installer 2 öffnen → IP/Port/Code eintragen → koppeln → **PulsAlarm-Uhr.apk** auswählen → installieren.
6. Danach auf der Uhr „Debuggen über WLAN“ wieder ausschalten (spart Akku).

## D. Ersttest
- Uhr: „Puls-Alarm“ öffnen → **Start** → Berechtigungen erlauben → Handy sagt „Puls-Alarm gestartet“.
- Handy-App: „Warnung ab“ kurz auf 80 setzen, speichern, ein paar Treppen laufen → Ansage + Vibration + rote Zahl. Danach wieder 139.

## Beim Joggen
Musik + Samsung Health wie immer starten → Puls-Alarm auf der Uhr **Start** → nach dem Lauf **Stopp**.

## Spätere Änderungen
Claude schickt nur geänderte Dateien → auf GitHub hochladen → neue Version erscheint automatisch unter Releases → APK einfach drüberinstallieren.
