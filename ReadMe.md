# Astronaut na cizí planetě

Semestrální projekt pro předmět Programování v Javě (PJV) na FEL ČVUT. Jedná se o 2D survival hru s prvky průzkumu, těžby surovin a craftingu, napsanou v Javě pomocí frameworku JavaFX.

![Ukázka ze hry](src/main/resources/screenshots/ukazka.png) 

## 📖 O hře
Hráč se ocitá v roli astronauta na neznámé planetě. Hlavním cílem je přežít, udržovat si dostatečnou hladinu kyslíku, vyhýbat se nepřátelům a nasbírat dostatek surovin k opravě únikového modulu pro přesun do další úrovně. K dosažení cíle je nutné těžit rudu a využívat AI terminál k výrobě pokročilých součástek.

## 🎮 Ovládání
* **W, A, S, D** / **Šipky** - Pohyb postavy
* **E (podržet)** - Těžba surovin v okolí (Iron, Copper)
* **C** - Otevření/zavření Crafting menu (lze použít pouze v blízkosti AI terminálu)
* **F** - Oprava únikového modulu (pokud má hráč v inventáři požadovaný předmět)

## 🛠️ Architektura a technologie
Projekt dodržuje návrhový vzor **MVC (Model-View-Controller)** a principy objektově orientovaného programování (OOP).
* **Jazyk:** Java 21+
* **GUI Framework:** JavaFX (vykreslování přes Canvas a JavaFX uzly)
* **Sestavení projektu:** Maven
* **Testování:** JUnit 5

## 🚀 Jak hru sestavit a spustit

Projekt využívá standardní strukturu Maven projektu. K běhu je potřeba mít nainstalovanou Javu (verze 21 a vyšší) a Maven.

Naklonujte si tento repozitář do svého počítače:
   ```bash
   git clone https://github.com/vitekhitzger/PJV-Semestral-Work.git
   cd hitzgvit
   mvn clean javafx:run
