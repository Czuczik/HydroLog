# 💧 HydroLog v2.0

**HydroLog** to nowoczesna aplikacja na system Android służąca do monitorowania dziennego spożycia wody oraz suplementacji (witamina D i magnez), stworzona w technologii **Kotlin** i **Jetpack Compose**.

---

## 📥 Pobierz aplikację (APK)

Pobierz najnowszą stabilną wersję aplikacji v2.0 bezpośrednio na swój telefon:
👉 **[Pobierz HydroLog_2.0.apk](https://github.com/Czuczik/HydroLog/raw/main/HydroLog_2.0.apk)**

---

## 📦 Wersje (Releases)

- **v2.0 (Najnowsza / Latest)**: Wprowadza własny cel wody, dynamiczne interwały, widżety 2x1 i 1x2 z animacją kliknięcia, własny dźwięk nalewania wody oraz optymalizację dla ekranów o mniejszej wysokości (np. Galaxy S25).
- **v1.0**: Pierwsza stabilna wersja aplikacji.

---

## 🚀 Główne Funkcje (Wersja 2.0)

- 💧 **Śledzenie nawodnienia**: Szybkie dodawanie wody (250 ml, 500 ml lub własna pojemność) oraz odejmowanie/cofanie operacji.
- 🎯 **Konfigurowalny cel dzienny**: Możliwość precyzyjnego ustawienia docelowej ilości wody do wypicia (np. 2000 ml, 2500 ml itp.).
- ⏱️ **Inteligentne przypomnienia**: 
  - Wybór interwałów: **60 min, 90 min, 120 min, 180 min** lub **własny interwał** w minutach.
  - **Tryb dynamiczny**: automatyczne wyliczanie interwału na podstawie aktywnego okna czasowego (Od–Do), celu oraz wielkości porcji wody.
  - Wybór dźwięku: **własny odgłos nalewania wody** (`water_pouring.mp3`) lub standardowy dźwięk systemowy.
  - Opcja powiadamiania przy wygaszonym ekranie.
- 📱 **Widżety na pulpit (2x1 Poziomy oraz 1x2 Pionowy)**:
  - Przycisk szybkiego dodawania `+250 ml` z natychmiastową informacją zwrotną (podświetlenie) po kliknięciu.
  - Pole statystyk prezentujące aktualny procent realizacji celu oraz wypite mililitry.
- 📊 **Historia i statystyki**: Wykresy nawodnienia z ostatnich 7 lub 14 dni, statystyki suplementacji oraz eksport/import danych w formacie JSON.
- 📱 **Optymalizacja interfejsu**: Pełne wsparcie dla przewijania treści na mniejszych ekranach (np. Samsung Galaxy S25).

---

## 🛠️ Technologie

- **Język**: Kotlin
- **UI**: Jetpack Compose, Material 3
- **Baza danych**: Room (SQLite)
- **Zadania w tle**: WorkManager & AlarmManager
- **Widżety**: Android AppWidgetProvider & RemoteViews

---

## 📄 Licencja

Projekt stworzony na licencji MIT.
