# Android alkalmazás életciklus és állapotkezelés

Mobilprogramozás beadandó – 10. témakör: *Alkalmazás életciklus és állapotkezelés*

- **Nyelv:** Java
- **Fejlesztői környezet:** Android Studio, tesztelés emulátoron (Medium Phone, API 37)
- **Hallgató:** Sóvári Attila (PXGHQ2)

## 1. A feladat röviden

A cél egy olyan mintaalkalmazás elkészítése, amely **láthatóvá teszi az Android Activity életciklusát**, és bemutatja, hogyan őrizhető meg az alkalmazás állapota, amikor a rendszer az Activity-t megsemmisíti és újra létrehozza (például képernyő elforgatásakor).

## 2. Elméleti háttér

### 2.1 Az Activity életciklusa

Az Android az Activity állapotváltásairól visszahívó (callback) metódusokkal értesít. A legfontosabbak:

| Metódus | Mikor hívódik | Jellemző használat |
|---|---|---|
| `onCreate()` | Az Activity létrehozásakor | Felület betöltése, változók inicializálása, mentett állapot visszaállítása |
| `onStart()` | Az Activity láthatóvá válik | Láthatósághoz kötött erőforrások indítása |
| `onResume()` | Az Activity előtérbe kerül, a felhasználó használhatja | Animációk, kamera, érzékelők indítása |
| `onPause()` | Az Activity elveszíti a fókuszt (pl. másik ablak kerül elé) | Gyors mentés, az előtér-erőforrások szüneteltetése |
| `onStop()` | Az Activity már nem látható | Nehezebb erőforrások felszabadítása |
| `onRestart()` | A megállított Activity újra elindul | Újraindítás előtti teendők |
| `onDestroy()` | Az Activity megsemmisül | Végső takarítás |

Normál sorrend indításkor: `onCreate → onStart → onResume`. Háttérbe kerüléskor: `onPause → onStop`. Visszatéréskor: `onRestart → onStart → onResume`. Bezáráskor: `onPause → onStop → onDestroy`.

### 2.2 Konfigurációváltozás

Bizonyos változásoknál (például a képernyő elforgatása, nyelv- vagy témaváltás) az Android az Activity-t **megsemmisíti, majd új példányt hoz létre belőle**. Ilyenkor a példányváltozók értéke elvész, ezért az állapotot külön kell kezelni.

### 2.3 Az állapotkezelés három módja

1. **A nézetek automatikus állapotmentése.** Az egyedi `id`-val rendelkező beépített nézetek (például `EditText`) tartalmát az Android magától elmenti és visszaállítja.
2. **`onSaveInstanceState()` és `Bundle`.** A saját adatainkat kulcs–érték párként kézzel mentjük a `Bundle`-be, és az `onCreate()` kapja vissza `savedInstanceState` paraméterként. Kisméretű, egyszerű adatokra alkalmas.
3. **`ViewModel`.** Az `androidx.lifecycle.ViewModel` osztály példánya **túléli a konfigurációváltozást**, mert nem az Activity-hez, hanem az Activity életciklusának "tartós" részéhez kötődik. Csak akkor szűnik meg (`onCleared()`), amikor az Activity véglegesen bezárul.

## 3. A mintaalkalmazás

### 3.1 Felépítés

Az alkalmazás egyetlen képernyőből áll:

- **Számláló** és **Növelés** gomb – saját, programozott állapot,
- **Szövegmező** (`EditText`) – a beépített nézetállapot-mentés bemutatására,
- **Életciklus-napló** – kiírja a lefutó életciklus-metódusokat (és a Logcatbe is naplóz `Eletciklus` címkével).

| Fájl | Szerepe |
|---|---|
| `activity_main.xml` | A felület (`LinearLayout`, `TextView`, `Button`, `EditText`, `ScrollView`) |
| `MainActivity.java` | Az Activity, az életciklus-metódusok felülírása, naplózás |
| `SzamlaloViewModel.java` | A számláló értékét tárolja, túléli a forgatást |

A forráskód az `app/src/main/java/com/example/eletciklus` mappában található, a felület pedig az `app/src/main/res/layout/activity_main.xml` fájlban.

### 3.2 Az életciklus-napló

Minden életciklus-metódus meghívja a `naplozas()` metódust, amely a Logcatbe és a képernyőn lévő naplóba is kiírja az eseményt:

```java
private void naplozas(String esemeny) {
    Log.d(TAG, esemeny);
    naplo.append(esemeny).append("\n");
    tvNaplo.setText(naplo.toString());
}
```

A napló maga is elveszne forgatáskor, ezért ezt az `onSaveInstanceState()` menti a `Bundle`-be, így a képernyőn az események teljes sora követhető.

![Az alkalmazás futás közben](images/01-app-elinditva.png)

## 4. Az állapotmentés bemutatása

### 4.1 Mentés `Bundle`-lel

Az első változatban a számláló a `MainActivity` mezője, és kézzel mentjük:

```java
@Override
protected void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putInt(KULCS_SZAMLALO, szamlalo);
    outState.putString(KULCS_NAPLO, naplo.toString());
}
```

Az `onCreate()`-ben visszaállítjuk:

```java
if (savedInstanceState != null) {
    szamlalo = savedInstanceState.getInt(KULCS_SZAMLALO);
    naplo.append(savedInstanceState.getString(KULCS_NAPLO, ""));
}
```

**Tapasztalat:** két elforgatás után a napló mindkétszer ugyanezt a sort mutatja:

`onPause → onStop → onSaveInstanceState → onCreate (állapot visszaállítva) → onStart → onResume`

Ez igazolja, hogy az Activity forgatáskor megsemmisül és újra létrejön. A számláló és a szövegmező tartalma megmaradt.

![Forgatás Bundle-lel](images/02-forgatas-bundle.png)

Érdekesség: a szövegmező tartalmát **nem mentettem kódból**, mégis megmaradt. Ennek oka, hogy az `EditText` egyedi `id`-val (`etSzoveg`) rendelkezik, így az Android automatikusan menti az állapotát. Ha a `Bundle`-ből történő visszaállítás sorát kikommentezzük, a számláló nullázódik, a szövegmező viszont megmarad.

### 4.2 Mentés `ViewModel`-lel

A modern megoldásban a számláló a `ViewModel`-ben él:

```java
public class SzamlaloViewModel extends ViewModel {

    private int szamlalo = 0;

    public int getSzamlalo() { return szamlalo; }

    public void noveles() { szamlalo++; }

    @Override
    protected void onCleared() {
        super.onCleared();
        Log.d("Eletciklus", "ViewModel onCleared");
    }
}
```

Az Activity a `ViewModelProvider`-en keresztül kéri el:

```java
viewModel = new ViewModelProvider(this).get(SzamlaloViewModel.class);
```

Az `onSaveInstanceState()`-ben így már csak a naplót kell menteni, a számlálóhoz nem kell `Bundle`.

![ViewModel osztály](images/04-viewmodel-osztaly.png)

**Tapasztalat:** az első indításkor az `onCreate` naplósora `ViewModel értéke: 0`, a két forgatás után mindkétszer `ViewModel értéke: 4`. Tehát a ViewModel példánya megmaradt, miközben az Activity kétszer újra létrejött.

![Forgatás ViewModel-lel](images/03-forgatas-viewmodel.png)

Ha az alkalmazást a Vissza gombbal véglegesen bezárjuk, a ViewModel `onCleared()` metódusa is lefut, ez a Logcatben látható.

## 5. Más életciklus-helyzetek

| Művelet | Lefutó metódusok | Megjegyzés |
|---|---|---|
| Alkalmazás indítása | `onCreate → onStart → onResume` | |
| Képernyő elforgatása | `onPause → onStop → onSaveInstanceState → onDestroy → onCreate → onStart → onResume` | Az Activity újra létrejön |
| Home gomb, majd visszatérés | `onPause → onStop → onSaveInstanceState`, majd `onRestart → onStart → onResume` | Az Activity nem semmisül meg, nincs `onCreate` |
| Vissza gomb | `onPause → onStop → onDestroy` | Az Activity és a ViewModel is megszűnik |

## 6. A három módszer összehasonlítása

| | Nézetek automatikus mentése | `onSaveInstanceState` + `Bundle` | `ViewModel` |
|---|---|---|---|
| Kézi kód kell hozzá | nem | igen | igen (egy osztály) |
| Túléli a forgatást | igen | igen | igen |
| Túléli a rendszer általi folyamatleállítást | igen | igen | **nem** |
| Mire jó | beépített nézetek (pl. `EditText`) | kis, egyszerű adatok | a képernyő állapota, nagyobb vagy összetettebb adatok |

A gyakorlatban a két utóbbi együtt használatos: a `ViewModel` a futás közbeni állapotot tartja, a `Bundle` a kritikus, kisméretű adatot menti arra az esetre, ha a rendszer a háttérben lévő folyamatot leállítja.

## 7. Futtatás

1. Az Android Studióban nyisd meg a projektet (**File → Open**).
2. Várd meg a Gradle szinkront.
3. Válassz emulátort vagy csatlakoztatott telefont, majd nyomd meg a **Run** gombot.
4. A Logcatben az `Eletciklus` szűrővel követhető az életciklus.

## 8. Összegzés

Az alkalmazás igazolja, hogy az Activity életciklusa nem csak a megjelenéshez, hanem az adatkezeléshez is kapcsolódik: forgatáskor az Activity újra létrejön, ezért a felhasználó adatainak megőrzéséről gondoskodni kell. A `Bundle` egyszerű és kis adatokra megfelelő, a `ViewModel` pedig a modern, ajánlott megoldás a képernyő állapotának kezelésére.

## Források

- Android Developers – Activity lifecycle: https://developer.android.com/guide/components/activities/activity-lifecycle
- Android Developers – ViewModel áttekintés: https://developer.android.com/topic/libraries/architecture/viewmodel
- Android Developers – Az UI állapotának mentése: https://developer.android.com/topic/libraries/architecture/saving-states
