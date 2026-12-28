# Changelog

Alle nennenswerten Änderungen an BoatSpeedy werden hier dokumentiert.

## [1.6.1] - 2026-12-28

### Neu
- **Karte in eigenen Farben.** Am Tag sind Straßen und Flächen etwas blasser, das Wasser
  ist kräftig blau, Uferwege bleiben gut sichtbar. Im dunklen Design ist auch die Karte
  dunkel.
- **Kachel „Kurs & Position"**, einzuschalten unter Einstellungen, Dashboard: Kurs über
  Grund (COG) und Position in Grad und Dezimalminuten wie auf Seekarten. Ab 1 kn kommt der
  Kurs immer, darunter nur, wenn das Handy ihn auf ±10° genau meldet. Er ist über drei
  Messungen geglättet, etwa eine Sekunde. Mit der Kachel steht oben SOG vor der Einheit.
- **Genauigkeit des Kurses** in den GPS-Einstellungen, wenn das Handy sie meldet.

### Geändert
- **Position nur noch über GPS**, auch für das Wetter ohne Fix.
- Der Hinweis zum Verschieben der Kacheln und einige Meldungen sind klarer formuliert.

### Behoben
- **GPX-Import:** Eine kaputte oder fremde Datei bringt die App nicht mehr zum Absturz, es
  kommt eine Meldung.

## [1.6.0] - 2026-11-15

### Neu
- **Pegel und Schifffahrtsmeldungen der WSV.** Auf der Karte stehen Pegel mit
  Wasserstand (PEGELONLINE) und Sperrungen oder Einschränkungen von ELWIS. Antippen zeigt
  Lage und Änderung der letzten Stunde bzw. den Meldungstext im Wortlaut. Mit Route stehen
  nur die Meldungen an der Route auf der Karte und im Kasten unten links, Sperrungen in
  Rot. Der Ortsname im Meldungsfenster führt zur Stelle auf der Karte. Sind die Meldungen
  älter als eine Stunde, etwa ohne Netz, steht ihr Stand dabei. Nur Bundeswasserstraßen,
  abschaltbar unter Einstellungen, Navigation.
- **Schleusen mit amtlichen Betriebszeiten und Meldungen.** Das Schleusenfenster zeigt die
  Betriebszeiten von ELWIS je Zeitraum und Wochentag, mit Quelle. Weichen Kammern ab, etwa
  eine Sportbootschleuse, steht jede für sich da. Darunter die aktuellen Meldungen, etwa
  Sperrungen oder geänderte Zeiten. Ohne ELWIS-Zeiten bleiben die aus OSM. Die Zeiten holt
  der Kachelserver einmal am Tag.
- **wozise-Logo auf der Über-Seite**, antippen öffnet wozise.de.
- **Kartendaten:** Die App nennt dem Kachelserver ihre Version.

### Geändert
- **Seezeichen verständlich.** Schilder zeigen oben fett ihre Art („Verbot") und darunter
  ihre Bedeutung („Wenden verboten"), dann Hinweistext und Richtung („gilt zu Berg und zu
  Tal"). Mehrere Schilder an einem Mast stehen einzeln da. Tonnen, Baken, Häfen,
  Sportbooteinrichtungen und weitere Zeichen in Klartext, auf Deutsch oder Englisch nach
  App-Sprache. Nicht Übersetzbares liegt eingeklappt unter „Weitere Angaben". Antippen
  trifft das nächste Zeichen, nicht mehr die Dalbe daneben.
- **Brücken: nur noch ein Schild.** Mit Seezeichen zeigt OpenSeaMap die Höhe und unser
  Symbol entfällt, ohne Seezeichen trägt unser Symbol die Höhe als Zahl. Die Seezeichen
  liegen jetzt über der Routenlinie.
- **Karte schärfer:** Der Zoom rastet auf ganze Stufen ein.
- **Karte aufgeräumt:** Schleusen, Wehre und Kraftwerke erscheinen erst beim
  Hineinzoomen, zusammen mit den Seezeichen. Brücken und Anleger kommen früher.

## [1.5.2] - 2026-10-25

### Neu
- **wozise.de auf der Über-Seite:** unten neben dem Copyright, antippen öffnet die Seite.

### Behoben
- **Regenradar überarbeitet.** Die Wetterkarte öffnet auf rund 150 km statt auf
  Straßenzoom. Ohne GPS-Position zeigt sie Deutschland, vorher blieb sie leer. Jede
  Schleife gehört zu genau einem Vorhersagelauf des DWD und reicht bis +2 h, der Regen
  springt beim Abspielen nicht mehr. Ein neuer Lauf wird im Hintergrund geladen und erst
  getauscht, wenn er da ist, auch bei angehaltener Schleife. Lädt schneller, mit
  Ladebalken. Der Regen ist leicht durchsichtig und hat runde Umrisse, starke Zellen
  behalten ihre Stufe.
- **Kanu: gesperrte Flussstücke werden umtragen.** Ein Stück mit `canoe=no` oder
  `access=no` zählt wie ein Wehr. Liegt davor und dahinter ein Anleger, trägt die Route
  von einem zum anderen, auch ohne eingetragenen Umtrageweg. Vorher endete sie dort als
  Luftlinie, etwa am alten Zeiss-Wehr in Saalfeld. `boat=no` allein zählt nicht.

## [1.5.1] - 2026-10-13

### Geändert
- **Lachen sind für die Route gesperrt**, für Kanu und Motorboot: Gewässer, die „Lache"
  heißen oder so enden, etwa „Mühllache". Sie sind Mühl- und Seitengräben, in OSM oft als
  Kanal ohne jedes Merkmal eingetragen, und waren kürzer als der Fluss daneben. Nur mit
  ausdrücklichem `boat=yes` oder `canoe=yes` (beim Motorboot `motorboat=yes`) geht es
  hindurch. Englische Mühlgräben („leat", „mill race") genauso.

## [1.5.0] - 2026-09-30

### Neu
- Dashboard anordnen: eine Kachel drei Sekunden ruhig halten, dann verschieben, ausblenden
  und die Karte in der Größe ziehen. Ausgeblendetes steht grau unter einer Linie und lässt
  sich dort zurückholen. Das runde Häkchen unten beendet es.
- Fahrt und GPS sind eigene Kacheln wie Batterie und Reichweite.
- Anordnung zurücksetzen unter Einstellungen, Dashboard.
- Auf der Karte zeigt ein Motorboot oder ein Kanu die eigene Position, je nach gewähltem
  Fahrzeug. Unter Einstellungen, Navigation lässt sich wieder der Pfeil wählen.
- Navigation im Hauptmenü, direkt unter Dashboard; die Live-Karte heißt jetzt so.
- Kartenserver wählbar unter Navigation, Kartendaten. Standard bleibt der
  BoatSpeedy-Server; übernommen wird eine Adresse nur, wenn dort eine index.json liegt.
- Routen speichern: In der Navigation merkt sich das Lesezeichen an der Routenanzeige die
  gerechnete Route, auf Wunsch mit Namen. Unter Fahrten, Reiter Routen, steht sie mit
  Karte, Länge, Schleusen und Fahrzeug. So wie gespeichert wird sie gezeigt; Neu berechnen
  holt den aktuellen Stand der Kartendaten.
- Nachfahren: Navigieren bei einer Route oder einer aufgezeichneten Fahrt legt sie in die
  Navigation. Eine gestrichelte Luftlinie führt vom Boot zum Start und verschwindet dort,
  danach geht es der Strecke nach. Auch Rundfahrten, die am Start enden.
- Unter Über heißt der Abschnitt jetzt Daten, Karten & Navigation, mit einem Hinweis, dass
  Routen ein Vorschlag sind und die Verantwortung für die Fahrt immer bei einem selbst liegt.
- Fahrten und Routen lassen sich umbenennen, etwa „Alter zur Linkenmühle". Der Name steht
  groß, Datum und Uhrzeit klein darunter. Der GPX-Export nimmt ihn mit, der Import
  übernimmt ihn.
- Routen lassen sich wie Fahrten markieren, teilen und löschen. Geteilt wird als GPX mit
  der Strecke als Route und Schleusen und Wehren als Wegpunkte. Eine solche Datei landet
  beim Import wieder unter Routen, ebenso eine Route aus anderen Programmen.
- Der Track zeichnet jetzt auch Strom und Leistung auf, wenn eine Batterie verbunden ist.
  Antippen des Tracks zeigt sie mit an, der GPX-Export nimmt sie mit.

### Geändert
- Die App bleibt im Hochformat und dreht sich nicht mehr ins Querformat.
- Die Routenberechnung ist etwa doppelt so schnell. Kahla nach Lübeck braucht auf dem
  Rechner 6,5 statt 11,9 Sekunden, auf dem Handy entsprechend.

### Behoben
- Schleusen- und Brückensymbole lagen unter der Route oder dem Track. Sie bleiben jetzt obenauf.
- Im Kanu nahm die Route bei Dorndorf den Kanal zum Wasserkraftwerk, statt auf der Saale zu
  bleiben und am Wehr umzutragen. Ein Kanal, der an einem Kraftwerk vorbeiführt, ist jetzt
  nur noch Notlösung.
- Ausstiege, die als canoe=egress eingetragen sind, wurden nicht erkannt und fehlten auch in
  den Kartendaten, nur whitewater=egress kam an. Braucht die neuen Kacheln.
- Im Kanu nahm die Route am Wehr oft eine gerade Linie von Anleger zu Anleger über das Wehr,
  statt den eingetragenen Umtrageweg, etwa am Burgauer Wehr in Jena. Eingetragene Wege gehen
  jetzt vor.
- Die Zahl der Wehre auf der Route stimmt: Jedes Wehr zählt einmal, wenn man durch muss oder
  daran vorbeiträgt, aber nicht, wenn die Route nur daneben vorbeiführt. Wehre, die in OSM
  aus mehreren Teilen bestehen, zählten vorher doppelt.
- Routen durch Seen brachen ab, etwa an der Müritz am Ende des Junkerkanals. Der Weg durch
  einen See steht in OSM oft als flowline, und die fehlte in den Kartendaten. Braucht die
  neuen Kacheln.
- Ohne Fix, etwa drinnen, stand oft eine alte Geschwindigkeit fest auf dem Tacho. Sie kam
  vom letzten bekannten Standort des Handys, teils Stunden alt. Jetzt steht dort "--".
- Der Track hörte nach 10.000 Punkten mitten in der Fahrt auf, Zeit und Strecke liefen
  weiter. Die Grenze liegt jetzt bei 50.000 Punkten, knapp 14 Stunden am Stück; darüber
  wird ausgedünnt statt aufgehört.
- Jede Position wurde doppelt aufgezeichnet, sobald sich Batterie oder Satelliten meldeten.
  Das halbiert Punkte und Dateigröße und verdoppelt die Zeit bis zum Ausdünnen.
- Nach Export und Import einer Fahrt fehlten Energie und Effizienz. Der Export schrieb die
  Energie nicht mit; ältere Exporte bringen sie deshalb auch künftig nicht zurück.
- Der Standortdialog fragt genauen und groben Standort zusammen an, wie Android es seit
  Version 12 verlangt. „Ungefähr" wird damit richtig erkannt.

## [1.4.3] - 2026-09-21

### Neu
- **Umtragen.** Im Kanu führt die Route ums Wehr herum: über die Umtragewege aus
  OpenStreetMap oder, wo es keine gibt, von Anleger zu Anleger. Sie läuft am Ufer entlang
  und quert weder Fluss noch Wehr. Grün gestrichelt, mit Meterangabe im Kasten.
- **Ein- und Ausstiege am Ufer** (Slipanlagen, Kanu-Einstiege) ab Zoomstufe 13, antippbar.
- **Wasserkraftanlagen** mit eigenem Symbol. Die Route fährt nicht mehr durch die
  Turbinen; der Kanal durch die Anlage führt oft am Wehr vorbei und war der kürzeste Weg.

### Geändert
- **Ein Wehr sperrt die Route nicht mehr, es kostet.** Gibt es keinen Weg darum herum,
  führt die Strecke hindurch und meldet das Wehr, statt vorher abzubrechen.
- **Das Ziel hängt sich an den günstigsten Punkt in der Nähe**, nicht an den nächsten.
- **Der Kasten zählt nur Wehre, die die Strecke kreuzt.** Was umtragen wird, steht nicht
  mehr als Hindernis darin.
- **Im Kanu kostet ein Kanal mehr als ein Fluss.** Mühlgräben und Seitenarme sind kürzer
  als die Flussschleife daneben; im Kanu zählt der Fluss.

### Behoben
- **Wehre, die in OSM als Weg quer über den Fluss stehen, fehlten ganz.** In Deutschland
  ist das fast jedes zweite. Kacheln auffrischen.
- **Routen, die oberhalb eines Wehrs begannen, scheiterten.** Kahla nach Lübeck geht
  wieder: 581 km, davon 646 m umtragen.
- **Ein Wehr ohne gemeinsamen Punkt mit dem Fluss sperrte nichts.**
- **Am Wehr wurde oft nicht umtragen**, obwohl Aus- und Einstieg eingetragen sind.

## [1.4.2] - 2026-09-19

### Neu
- **Schleusen und Wehre ab Zoomstufe 11 auf der Karte**, auch ohne gesetzte Route.
- **Brücken mit Durchfahrtshöhe** bekommen ein eigenes Symbol über der Route. Antippen
  zeigt Höhe und Breite.
- **Fließrichtung:** Winkel auf den Flüssen ab Zoomstufe 14, und im Kasten unten links,
  wie viel der Route flussauf und flussab geht. Kanäle zählen nicht mit.
- **Schleusenkammern, die nur als `seamark:type=lock_basin` erfasst sind,** kommen jetzt
  mit. Kacheln auffrischen.

### Behoben
- **Das Schleusensymbol lag auf einem Tor** statt in der Mitte der Kammer, oft doppelt
  und nur eines davon antippbar.
- **Doppelschleusen** verloren die zweite Kammer. Jetzt hat jede ihr eigenes Symbol mit
  ihren Maßen.

## [1.4.1] – 2026-09-16

### Neu
- **Entwicklereinstellungen: „Entwicklerversionen anbieten".** Die Update-Prüfung
  berücksichtigt dann auch den rollenden Entwicklungsbau. Aus bleibt es standardmäßig:
  Eine Vollversion soll auf Vollversionen zeigen.

### Geändert
- **Öffnungszeiten einer Schleuse stehen untereinander.** Das Semikolon trennt in
  OpenStreetMap die Regeln, das Komma die Tage innerhalb einer Regel.
- **Geschwindigkeitsschilder kommen aus den geladenen Kacheln** statt von Overpass. Die
  Werte lagen dort längst; damit braucht die Karte dafür kein Netz mehr.
- **Die Standortsperre steht nur noch vor dem Tacho.** Fahrten, GPX-Import und Batterie
  brauchen kein GPS und sind jetzt auch ohne Freigabe erreichbar.
- **Benachrichtigungen werden beim Start einer Fahrt erfragt**, nicht beim Start der App.

### Behoben
- **Schleusentore fingen den Tipp ab** und zeigten „gate" statt der Schleusenauskunft.
- **Zeiten unter `service_times` wurden nicht gelesen.** An der unteren Unstrut standen
  drei von vier Schleusen dadurch ohne Zeiten da.
- **Die Update-Prüfung meldete „aktuell"**, wenn ein Entwicklungsbau installiert war:
  `1.4.0-dev267` zählte als 1.4.0.
- **„Ungefähr" beim Standort** führte wortlos auf dieselbe Sperrseite zurück. Jetzt steht
  dort, dass der Tacho den genauen Standort braucht.
- **Himmelsrichtungen und zwei Beschriftungen für Bildschirmleser** standen fest auf
  Deutsch; auf einem englischen Gerät hieß es „Wind aus NO" statt „Wind from NE".

## [1.4.0] – 2026-09-11

### Neu
- **Navigation.** Ziel auf der Karte setzen: Luftlinie oder Route entlang der
  Wasserwege, mit Entfernung und geschätztem Verbrauch. Ein Kurspfeil zeigt, wie weit zu
  drehen ist.
- **Kartendaten auf dem Gerät.** Wasserwege als Kacheln aus OpenStreetMap, erzeugt über
  Geofabrik und ausgeliefert vom eigenen Server. Einmal geladen rechnet das Handy allein,
  bis 600 km Zielentfernung; ohne Kacheln über Overpass bis 60 km. Fehlende und veraltete
  Kacheln werden vor einer Route angeboten.
- **Fahrzeug Motorboot oder Kanu** entscheidet, welche Verbote gelten. Die
  Zugangsmerkmale werden gestuft gelesen: `boat=no` plus `canoe=yes` heißt „Boote nein,
  Kanu ja". Gesperrte Abschnitte kosten bei der Wegsuche das Dreifache und werden rot
  gezeichnet.
- **Schleusen und Wehre** auf der Route, antippbar mit Öffnungszeiten, Telefon,
  Funkkanal und Kammermaß.
- **Seezeichen antippbar**, Geschwindigkeitsschilder zeigen ihren Wert.
- **Kartenausrichtung** Norden oben oder Fahrtrichtung oben; Marker und Karte gleiten
  per Koppelnavigation statt von Messung zu Messung zu springen.
- **Wetteransicht** mit Regenradar, Messwerten der nächsten DWD-Station und Windrichtung.
- **Coulometer mit Hall-Sensor** für Akkus ohne eigenes Bluetooth.

### Behoben
- Routing riss an Kachelgrenzen ab, wenn ein Fluss aus dem Rechteck zwischen Start und
  Ziel auswich. Der Rand ist jetzt mindestens eine Kachelbreite.
- `boat=no` sperrte auch das Kanu, obwohl es gegen Motoren gemeint ist.
- Die Karte drehte ruckelnd, und der Pfeil zeigte dabei in die falsche Richtung.
- Veraltete Kacheln wurden nie zum Auffrischen angeboten.
- Die Absage „kein durchgehender Wasserweg" nannte den Grund nicht.

## [1.3.4] – 2026-08-29

### Neu
- **Redodo, LiTime und Power Queen** werden als eigener BMS-Typ unterstützt. Ausgelöst
  durch eine Fehlermeldung: die Batterie meldete sich als „JK", lieferte aber keine Daten.
  Sie bewirbt nur `FFE0` — die UUID eines verbreiteten Seriell-über-BLE-Moduls, also kein
  Beweis für JK. Dahinter steckt ein eigenes Protokoll, das aus zwei unabhängigen
  Nachbauten der Hersteller-App bekannt ist. An echter Hardware geprüft: Spannung, Strom,
  Ladestand, Zellspannungen und Temperatur decken sich mit der Hersteller-App, das
  Vorzeichen des Stroms ebenfalls. Batterien mit Namen `R-…` oder `LT-…` werden
  automatisch erkannt.
- **Ladezyklen und entnommene Amperestunden** im neuen Bereich „Verlauf" der
  Batteriekachel, über den Zellen. Die Zyklen liefern beide BMS, die entnommene Menge nur
  Redodo — bei anderen Typen entfällt die Zeile, statt einen Strich zu zeigen.
- **Nennkapazität** zwischen Batterietyp und MAC-Adresse, in vollen Amperestunden.
- **BLE-Diagnose** zum Melden nicht unterstützter Batterien. Sie scannt ohne Filter,
  listet den vollständigen GATT-Baum und probiert alle bekannten Protokolle über jeden
  beschreibbaren Kanal; das Ergebnis lässt sich als Textdatei an eine Issue hängen.
  Versteckt: sieben Tipper auf die Versionsnummer in „Über" schalten
  Einstellungen → Entwickler frei, ein Knopf in der Diagnose blendet sie wieder aus.

### Geändert
- **Das Regenradar wird gezeichnet wie in der DWD-App**: runde Umrisse mit scharfen
  Farbgrenzen. Interpoliert werden die **Messwerte** zwischen den 1-km-Rasterzellen, die
  Einfärbung bleibt in den fünfzehn Stufen der amtlichen Leiter — das macht den
  Unterschied zwischen lesbar und Farbnebel. Die Farbleiter stammt aus der
  Stildefinition des Layers.
- **Der Radar-Regler zeigt die Uhrzeit** des Frames, nicht mehr nur den Versatz.
- **Zusammenführen und Löschen von Fahrten fragen nach.** Beides passierte mit einem
  Fingertipp und lässt sich nicht rückgängig machen.

### Behoben
- **Das Radar erscheint nach ein bis zwei Sekunden** statt erst nach mehreren Durchläufen.
  Eine WMS-Anfrage an den DWD kostet zwei bis vier Sekunden, unabhängig von der Fläche —
  eine 256er-Kachel dauert so lange wie ein Bild über zwanzig Kachelflächen. Aus Kacheln
  gebaut brauchte ein Frame rund zwanzig Anfragen und die ganze Schleife über
  vierhundert; die Warteschlange lief über, Anfragen wurden verworfen. Jetzt wird je
  Frame **ein** Bild geholt.
- **Das Radar veraltet nicht mehr** bei offener Karte. Die Frame-Liste entstand einmal
  beim Öffnen und blieb; auf dem Wasser zeigte „jetzt" nach einer halben Stunde still den
  Stand von vorhin. Sie wird alle fünf Minuten neu gebildet.
- **Das Radar bleibt beim Schwenken und Zoomen an Ort und Stelle.** Bild und zugehörige
  Fläche wurden getrennt gesetzt; dazwischen saß das alte Bild auf neuem Boden und
  rutschte mit dem Finger mit.
- **Der Ladestand zeigt keine Bezugskapazität mehr, die kleiner ist als er selbst.**
  Redodo hinterlegt eine Kapazität unter dem, was die Zellen halten — „111,26 Ah /
  100,99 Ah" sah nach einem Fehler aus.

### Intern
- **Unit-Tests** für die Protokoll-Auswerter und das Zusammenführen von Fahrten, geprüft
  gegen echte, mitgeschnittene Frames. Laufen im Workflow vor jedem Build.

## [1.3.3] – 2026-08-12

### Sicherheit
- **Gradle-Distribution wird jetzt geprüft**: `distributionSha256Sum` im Wrapper festgenagelt,
  damit ein manipuliertes oder unvollständiges Archiv den Build abbricht statt ihn zu bauen.
  Hinweis aus dem F-Droid-Review. Am Programm selbst ändert sich nichts.

## [1.3.2] – 2026-08-12

### Geändert
- **Batteriemenü umgebaut.** Der BMS-Typ hängt jetzt an der einzelnen Batterie statt an der
  ganzen Bank — **JBD, Daly und JK lassen sich mischen**. Vorher war nach dem Hinzufügen einer
  JBD keine Batterie eines anderen BMS mehr auffindbar.
- **Scan filtert auf alle unterstützten Service-UUIDs** und zeigt den erkannten Typ direkt im
  Suchergebnis an; ist er nicht eindeutig, wird beim Hinzufügen danach gefragt.
- **Hinzufügen über „+" in der Titelleiste** (wie der Download-Button bei den Fahrten), die
  Verschaltung (Reihe/Parallel) bleibt oben stehen.
- **Dreizeilige Batterie-Zeilen**: Name und BMS, darunter die Live-Werte, darunter der
  Verbinden-Schalter mit Umbenennen und Entfernen — beides wieder ohne Aufklappen erreichbar.
- **Tippen auf die Kachel klappt sie auf**; in der Detailansicht steht die BMS-Auswahl an
  erster Stelle, danach Typ und MAC-Adresse.

## [1.3.1] – 2026-08-11

### Behoben
- **Batterie-Werte fehlten** (nur Zellspannungen kamen an): der Basis-Frame des BMS wurde
  verworfen, wenn er kürzer als erwartet war. Er wird jetzt **tolerant** gelesen (Spannung,
  Strom, Rest und Nennkapazität schon ab 8 Byte; SoC notfalls aus Rest/Nenn berechnet).
- **GPX-Import setzte Pause immer auf 0:00** (Fahrzeit = Gesamtzeit). Eigene Exporte bringen
  die Zeiten jetzt in der Datei mit und werden exakt zurückgelesen; bei fremden GPX wird die
  Fahrzeit aus den Aufzeichnungslücken abgeleitet (Schwelle passt sich dem Takt an).
- **Fahrten zusammenführen** rechnete die Lücke zwischen den Fahrten als Pause. Jetzt werden
  Fahrzeiten und die Pausen der Einzelfahrten getrennt addiert.
- **Mehrere GPX teilen**: Empfänger-Apps konnten die Dateien teils nicht öffnen (fehlende
  Leseerlaubnis für alle Dateien).
- **Batterie-Zeile** war überladen — der Verbinden-Schalter wurde eingequetscht.
  Umbenennen/Entfernen sind jetzt in der aufgeklappten Ansicht.

### Neu / Geändert
- **GPX-Export** enthält jetzt `metadata/time` sowie je Track **Fahrzeit, Pause, Gesamtzeit,
  Distanz und Verbrauch** (lesbar als Beschreibung und als Erweiterungen).
- In der aufgeklappten Batterie stehen **Rest (Ah)** und **Temperatur** immer — mit „--",
  solange das BMS keinen Wert liefert.

## [1.3.0] – 2026-08-02

### Neu
- **Schlaue Auto-Pause**: pausiert nur noch, wenn wenig Strom fließt **und** das Boot steht —
  **Treiben wird weiter aufgezeichnet**. Beide Schwellen (Strom in A, Geschwindigkeit in
  km/h bzw. kn) sind einstellbar; Geschwindigkeit **0 = ignorieren**. Auto-Pause hat jetzt
  einen **An/Aus-Schalter** (Einstellungen → Fahrten).
- **Status-Chip auf dem Dashboard**: zeigt während der Fahrt „Auto-Pause" bzw. „Zeichnet auf";
  Antippen schaltet um (Auto-Pause überstimmen / wieder aktivieren).
- **Benachrichtigungen** als eigener Einstellungs-Punkt: an/aus, **auch ohne Fahrt anzeigen**
  und **frei wählbare Werte** (Tempo, Distanz, Zeit, Verbrauch, Energie, SoC, Reichweite,
  Restzeit) — zweizeilig, Zeile 2 beim Aufklappen.
- **Quittierpflichtige Alarme**: Warnung bei niedrigem Ladestand und „Ladestand erreicht"
  laufen dauerhaft, bis man sie bestätigt — per Banner, **Lautstärketaste** oder „Stumm"
  in der Benachrichtigung.
- **Fahrten zusammenführen**: mehrere markierte Fahrten zu einer verbinden (z. B. nach
  versehentlichem Stopp).
- **GPX-Export je Fahrt**: mehrere markierte Fahrten ergeben jetzt **einzelne GPX-Dateien**.
- **Batterie**: kurzer Name beim Hinzufügen (3 Zeichen Typ + letzte 4 der MAC),
  **Typ und MAC-Adresse** in der aufgeklappten Ansicht, **Umbenennen** möglich.

### Behoben
- **Wetterradar** lud nur stückweise: zu viele gleichzeitige Kachel-Anfragen liefen über die
  Download-Warteschlange. Jetzt größere Warteschlange und **sequenzielles Vorladen**
  (sichtbarer Frame zuerst) — „jetzt" erscheint sofort, die Schleife läuft in einem Durchgang.
- **Auto-Pause** wurde nach dem Umschalten erst beim nächsten Batterie-Sample neu bewertet
  (ohne Batterie gar nicht) — jetzt sofort und bei jedem GPS-Update.

## [1.2.4] – 2026-08-02

### Geändert
- **Kein „Dependency metadata"-Block** mehr in der APK (`dependenciesInfo` aus) — F-Droid
  lehnt diesen zusätzlichen Signaturblock ab; er ist ohnehin überflüssig.

## [1.2.3] – 2026-08-02

### Geändert
- **Versionsname fest verdrahtet** (statt aus `git describe`): nötig, damit F-Droid die
  Version automatisch erkennt (Auto-Update) — und zusätzlich besser reproduzierbar.
  Dev-Builds heißen jetzt „1.2.3-dev" (Git-SHA weiterhin über BuildConfig).

## [1.2.2] – 2026-08-02

### Geändert
- **Reproduzierbare Builds**: die automatisch eingebettete VCS-Info
  (`version-control-info.textproto`) wird nicht mehr in die Release-APK geschrieben —
  dadurch ist der Build byte-genau reproduzierbar (Voraussetzung, dass F-Droid die
  App mit deiner Original-Signatur ausliefern kann).

## [1.2.1] – 2026-08-01

### Geändert
- **Vollständig frei / Open Source**: Google Play Services entfernt — GPS läuft jetzt über
  den AOSP-`LocationManager` (Voraussetzung für F-Droid).
- **GPX-Export** enthält jetzt **Geschwindigkeit, Verbrauch (Ah) und SoC** (als
  Erweiterungen); der **Import** liest diese Werte wieder ein (voller Round-Trip).
- F-Droid-Metadaten (Store-Texte, Changelog, Screenshots) und README aktualisiert.

## [1.2.0] – 2026-08-01

### Neu
- **DWD-Wetterwarnungen** (Gewitter/Sturm): Prüfung sofort bei GPS-Fix und alle 10 Min –
  auch während der Fahrt im Hintergrund. Benachrichtigung + optionaler Alarmton +
  Dashboard-Banner mit „gültig bis". Schalter unter Einstellungen → Allgemein.
- **Wetterradar auf der Live-Karte** („Wetter anzeigen"): DWD-Regenradar (RADOLAN-RV)
  als Overlay, animiert von jetzt bis +100 Min in 5-Min-Schritten, mit Play/Pause,
  Schieberegler und Hintergrund-Vorladen; zuschaltbare **Blitzdichte**. Datenbasis:
  Deutscher Wetterdienst (CC BY 4.0).
- **Lademodus**: erkennt Laden (positiver Strom) → GPS aus, Tempo „--", Reichweiten-Kachel
  wird zur Lade-Kachel („Voll in" / „Fertig um"), laufende Lade-Meldung mit SoC,
  „Batterie voll"-Meldung sowie individuelle Meldung bei einstellbarem Ladestand.
- **Live-Karte**: Schwenken pausiert das Folgen (Recenter-Button); Antippen des Tracks
  zeigt dieselbe Sprechblase wie bei den Fahrten.
- **Über**: neuer Abschnitt „Daten & Karten" (OpenStreetMap, DWD/Bright Sky).

### Behoben / Geändert
- **GPS erschien bei Fake-GPS/Mock-Location nicht** (Position kam ohne Satelliten-Status
  nicht durch) – behoben; auch schnellerer Start.
- Einstellungen „Allgemein" gruppiert (Ladestand-Block zusammen); **Auto-Pause** nach
  Einstellungen → Fahrten verschoben.

## [1.1.0] – 2026-07-30

### Neu
- **Neu gestaltete „Über"-Seite**: App-Icon + Version im Kopf, Karten für **Feedback**
  (Fehler melden / Funktion anfragen — öffnet vorausgefüllte GitHub-Issues mit App-,
  Android- und Geräte-Info), **Projekt** (Stern auf GitHub, Quellcode, **Projekt
  unterstützen** via PayPal) und **Update**. Dezenter **DE·EN**-Umschalter oben rechts;
  der alte rohe GitHub-Link ist raus.

## [1.0.9] – 2026-07-28

### Neu
- **GPX-Import**: Fahrten aus GPX-Dateien laden — Import-Symbol in „Fahrten" **und**
  BoatSpeedy erscheint im „Öffnen mit"-Dialog (auch für Cloud-/Download-Dateien).
- **Start-/Ziel-Marker** auf der Track-Karte (grüne Fahne / karierte Zielflagge).
- **Linienstärke** der Track-Linie einstellbar (Dünn / Normal / Dick) unter
  **Einstellungen → Fahrten**, dazu die durchgehende, geglättete Linie (kein Punkt
  verschoben).

### Behoben / Geändert
- **Richtungspfeile** zeigen jetzt korrekt in Fahrtrichtung (Dreh-Vorzeichen für
  osmdroid korrigiert).
- Einstellungs-Kategorie heißt jetzt **„Fahrten"** (DE) / **„Trips"** (EN).

## [1.0.8] – 2026-07-28

### Behoben
- **Richtungspfeile zeigen jetzt zuverlässig in Fahrtrichtung**: der Kurs wird über eine
  ~25-m-Basislinie entlang des **unveränderten** Tracks berechnet (nicht mehr aus
  benachbarten Punkten, deren Abstand bei Langsamfahrt kleiner als das GPS-Rauschen war).
  Zu kurze/verrauschte Stellen bekommen keinen Pfeil statt eines zufälligen. Der Track
  selbst wird nicht geglättet.

## [1.0.7] – 2026-07-25

### Neu
- **Einstellungen → Tracks** (zwischen Darstellung und GPS): **Track-Farbe**
  (Blau/Rot/Schwarz) und **Richtungspfeile an/aus**. Wirkt auf die Mini-Karte im
  Fahrt-Detail und die große Karte; die Pfeile werden in der Track-Farbe eingefärbt.

### Geändert
- **Richtungspfeile** stabiler: der Kurs wird über ein kleines Punkt-Fenster gemittelt
  (weniger GPS-Jitter).
- Die große Track-Karte zeigt im Kopf **Datum · Uhrzeit** der Fahrt (statt „In Karte
  anzeigen").
- Menü: dezente Linie **zwischen Anker und Einstellungen**.

## [1.0.6] – 2026-07-25

### Geändert
- **Track-Sprechblase direkt am angetippten Punkt** (folgt der Karte) statt Info-Karte
  am unteren Rand.
- **Richtungspfeile größer** und besser sichtbar.

## [1.0.5] – 2026-07-25

### Neu
- **Track auf Karte**: im Fahrt-Detail wird der Track direkt als **kleine Karte**
  gezeigt (Antippen öffnet die große Ansicht), mit **dezenten Richtungspfeilen**.
  **Antippen des Tracks** zeigt eine Info-Karte mit **Zeit, Geschwindigkeit,
  Verbrauch (Ah) und Ladestand** an dieser Stelle. Neue Fahrten zeichnen diese
  Telemetrie je Wegpunkt auf.

### Geändert / Behoben
- **Ruhigere Geschwindigkeit**: Fixes mit schlechter Genauigkeit werden fürs Tempo
  **ignoriert** und kurze Aussetzer **überbrückt** (letzter Wert wird gehalten) — kein
  kurzes „Zusammenbrechen" der Anzeige mehr. Auch die Max-Geschwindigkeit ignoriert
  jetzt schlechte Fixes.

## [1.0.4] – 2026-07-25

### Neu
- **Anker-Alarm** (neues Menü „Anker"): Anker an der aktuellen Position mit Radius
  setzen; ein Vordergrunddienst überwacht die Distanz **auch bei Display aus** und löst
  bei Überschreiten einen **Alarmton in Schleife** aus. „Stumm" / „Anker einholen".
  Karte mit Ankerpunkt, Radius-Kreis und Bootsposition.
- **Alarmtöne** (mitgeliefert: Piep / Glocke / Sirene) über den Alarm-Stream. Getrennt
  einstellbar: **Ankeralarm-Ton** an/aus + Auswahl, **SoC-Alarm-Ton** an/aus + Auswahl,
  je mit Test-Knopf.
- **Fahrt-Zeiten aufgeteilt**: gespeicherte Fahrten zeigen **Gesamtzeit / Fahrzeit /
  Pause** (Pause = Auto-Pause-Zeit).
- **Auto-Pause einstellbar**: Strom-Schwelle als Eingabefeld (0/leer = aus).

### Geändert
- **Einstellungen umstrukturiert**: **Dashboard · Allgemein · Darstellung · GPS**.
  „Allgemein" bündelt niedriger Ladestand, Auto-Pause und Alarme. Sprache liegt jetzt
  in „Darstellung" (plus dezent unter Lizenz im „Über").
- Dashboard-Meldung „Pausiert (0 A)" heißt jetzt **„Auto-Pause"**.
- „Über": die „Build …"-Zeile entfernt.

### Behoben
- Anker-Wache verschickt keine Dauer-Benachrichtigungen mehr; Karte gleitet/überlappt
  nicht mehr.
- SoC-Alarm löst nicht mehr durch die kurzen 0-Werte direkt nach dem Batterie-Verbinden aus.

## [1.0.3] – 2026-07-24

### Geändert
- **Satelliten-Details an/aus** wieder unter **Einstellungen → Dashboard** (das
  GPS-Menü behält die Live-Werte).
- Englisches Label gekürzt: „Range &amp; time tile" → „Range &amp; time".

## [1.0.2] – 2026-07-24

### Neu
- **Scrollbares Dashboard** — die Geschwindigkeit bleibt oben fix, der Rest scrollt.
- **Karten-Kachel** auf dem Dashboard (Position + Live-Track als nicht-interaktive
  Vorschau); Tippen öffnet die **Vollbild-Live-Karte**, die der Position folgt. Ist die
  Kachel ausgeblendet, erscheint oben rechts ein kleiner Karten-Button. An/aus unter
  **Einstellungen → Dashboard → Karte**.
- **Einstellungen → GPS** (neu): Satelliten-Details-Schalter hierher verschoben, plus
  Live-Werte **Satelliten, Genauigkeit, Kurs + Himmelsrichtung, Signal (C/N0),
  Konstellationen, Höhe**. (Wir nutzen den Fused-Provider — alle GNSS, nicht nur GPS.)
- **Ah-Verbrauch** wird auf dem Dashboard ab Fahrtbeginn angezeigt, sobald eine
  Batterie verbunden ist (vorher erst ab Verbrauch > 0).

### Behoben
- **Randwischen öffnet das Menü nicht mehr** — kollidierte mit dem horizontalen
  Schwenken der Karte (Menü öffnet über das Symbol).

### Build & Versionierung
- **versionName kommt jetzt aus dem Git-Tag** (Single Source of Truth) — Release = Tag
  setzen, keine Hand-Bumps mehr; Dev-Builds heißen automatisch `1.0.1-3-gabc123`.
  `versionCode` bleibt der manuelle kleine Integer (jetzt 20).
- **Commit-SHA im „Über"-Screen** (`BuildConfig.GIT_SHA`).
- **DEV-Build** ist ein eigenes Paket mit Label **„BoatSpeedy DEV"**, signiert mit dem
  Release-Keystore (Dev-über-Dev-Updates ohne Deinstallieren).
- **CI**: jeder Feature-Branch-Push baut einen DEV-Build und aktualisiert **ein**
  rollendes `dev`-Pre-Release (immer nur der aktuelle Dev-Build); Release weiterhin per
  `v*`-Tag.

### Behoben / Geändert
- **Karten-Kacheln laden im Release** (osmdroid Keep-Regeln für R8; vorher nur
  Karo-Muster).
- Label **„Glättung" → „Geschwindigkeit-Glättung"** (klarere Abgrenzung zur
  Reichweiten-Glättung).

## [0.4.11] – 2026-07-24

### Neu
- **Track auf Karte anzeigen**: In der Fahrt-Detailansicht öffnet **„In Karte anzeigen"**
  eine OpenStreetMap-Karte (osmdroid) mit der gefahrenen Strecke als Linie. Braucht
  Internet (Kartenkacheln werden geladen).

## [0.4.10] – 2026-07-24

### Neu
- **GPX-Export**: In der Fahrten-Historie ausgewählte Fahrten (Häkchen) über das
  **Teilen-Symbol** als `.gpx` exportieren/teilen; auch im Detail-Screen einer Fahrt.
  Mehrere Fahrten kommen als separate `<trk>`-Segmente in eine Datei.

## [0.4.9] – 2026-07-24

### Neu
- **Fahrten-Historie**: neuer Menüpunkt **Fahrten** (zwischen Dashboard und Batterie).
  Fahrten werden beim Stoppen automatisch gespeichert; Liste neueste zuerst mit
  **Mehrfachauswahl (Häkchen)** und **Löschen** oben; **Antippen zeigt die Details**
  (Distanz, Zeit, Ø/Max, Ah, Wh, Wh/km).
- **Track-Aufzeichnung**: Wegpunkte werden je Fahrt mitgespeichert — Grundlage für den
  kommenden GPX-Export und die Kartenansicht.

## [0.4.8] – 2026-07-24

### Neu
- **Verbrauch in Ah** pro Fahrt (aus dem Strom integriert), zusätzlich zu Wh und Wh/km.
- **Auto-Pause bei 0 A**: Fließt kein Strom (Motor aus) und ist eine Batterie verbunden,
  ruht die **ganze Fahrt** — Zeit, Distanz und Verbrauch werden nicht weitergezählt.
  Sobald wieder Strom fließt, läuft alles weiter. Anzeige „⏸ Pausiert (0 A)". Ohne
  verbundene Batterie gibt es keine Auto-Pause.

## [0.4.7] – 2026-07-24

### Geändert
- **Verbinden/Trennen** je Batterie ist jetzt ein einfacher **An/Aus-Schalter**
  (Spinner während des Verbindens).
- **SoC-Warnschwelle frei einstellbar** per Regler (0 = aus, sonst % in 5er-Schritten,
  Standard 20 %) statt fester Stufen.
- Labels gekürzt: „Batterie-Kachel" → **„Batterie"**, „Satelliten-Details anzeigen" →
  **„Satelliten-Details"**.

### Behoben / Hinweis
- **Debug-Paket abgetrennt** (`…​.debug`): Debug- und Release-App überschreiben sich
  nicht mehr gegenseitig. Damit Einstellungen ein Update überstehen, immer die
  **Release-APK aus den GitHub-Releases** installieren (gleiche Signatur).

## [0.4.6] – 2026-07-24

### Neu
- **Energie-Verbrauch pro Fahrt**: Die Bank-Leistung (alle aktiven Akkus) wird während
  einer Fahrt über die Zeit zu **Wh** aufintegriert und in der Fahrt-Statistik
  angezeigt, dazu die **Effizienz in Wh/km**. Erscheint nur, wenn während der Fahrt
  eine Batterie verbunden ist.

## [0.4.5] – 2026-07-24

### Neu
- **Warnung bei niedrigem Ladestand**: Der SoC auf der Batterie-Kachel wird **rot**,
  sobald er unter eine einstellbare Schwelle fällt (Aus / 10 % / 20 % / 30 %,
  Standard 20 %) — kein Ton. Einstellbar unter **Einstellungen → Dashboard**.

## [0.4.4] – 2026-07-24

### Neu
- **Auto-Reconnect**: Aktive gespeicherte Akkus werden beim App-Start automatisch
  verbunden (sofern die Bluetooth-Berechtigung bereits erteilt ist). Bricht ein Link
  unterwegs ab, verbindet die App selbstständig neu (alle ~5 s).

## [0.4.3] – 2026-07-24

### Geändert
- **Leistung wird als Betrag angezeigt** (immer positiv) — auf der Batterie-Kachel
  und in der Detail-Karte.

## [0.4.2] – 2026-07-24

### Neu
- **Leistung (W)** auf der Batterie-Kachel — berechnet aus Spannung × Strom (das BMS
  liefert keine Leistung). Kachel-Layout jetzt: Zeile 1 **Leistung · Spannung · Strom**,
  Zeile 2 **SoC · Rest · Temp**.
- **Ausführlicher Batterie-Status im Batterie-Menü**: Tippt man eine hinzugefügte
  Batterie an, klappt eine Detailkarte auf — alle Werte plus **Zellen &
  Zellspannungen**.

### Geändert
- Batterie-Menü: die Karte „Reichweite bei aktueller Geschwindigkeit" **entfernt**
  (Reichweite/Restzeit stehen weiterhin als Kachel auf dem Dashboard).

## [0.4.1] – 2026-07-24

### Neu
- **Reichweiten-Glättung**: Reichweite und Restzeit zappeln nicht mehr mit dem
  Momentanstrom. Entladestrom und Geschwindigkeit werden über ein **Zeitfenster
  gemittelt** (einstellbar: Aus / 15 s / 30 s / 60 s, Standard 30 s), bevor gerechnet
  wird. Neue Auswahl unter **Einstellungen → Dashboard**.

### Bestätigt
- JBD-Strom-Vorzeichen im Feldtest verifiziert (negativ = Entladen); Reichweiten-
  rechnung funktioniert.

## [0.4.0] – 2026-07-23

### Neu
- **Mehrere Batterien**: Akkus dauerhaft hinzufügen, verwalten und **gleichzeitig**
  verbinden. Neuer Batterie-Screen mit Liste (Aktiv-Häkchen, Live-Werte,
  Verbinden/Trennen, Entfernen) statt Einzel-Verbindung.
- **Verschaltungs-Modus** (Einzeln / Parallel / Reihe): bestimmt, wie die aktiven
  Akkus zusammengerechnet werden — **Parallel/Einzeln** summiert Kapazität & Strom,
  **Reihe** summiert die Spannung. Nicht aktive Akkus werden ignoriert.
- **Dashboard-Auswahl** (dezent): zwischen einzelnen aktiven Batterien und der
  kombinierten Ansicht (Σ) umschalten; Reichweite/Restzeit rechnet mit der Auswahl.

### Geändert
- **Batterie- und Reichweiten-Kachel sind jetzt immer sichtbar** (Platzhalter ohne
  Werte), sofern nicht in den Einstellungen ausgeblendet. Neue Reihenfolge:
  Geschwindigkeit → Reichweite → Batterie.

## [0.3.1] – 2026-07-23

### Geändert
- **Einstellungen neu strukturiert**: Übersicht mit Kategorien, die jeweils eine
  eigene Unterseite öffnen — **Dashboard** (Einheit, Nachkommastellen, Glättung,
  Kacheln, Satelliten), **Darstellung** (Theme, Display anlassen) und **Sprache**.
  Trennt Dashboard-spezifische von app-weiten Einstellungen.

## [0.3.0] – 2026-07-23

### Neu
- **Dashboard mit Kacheln**: km/h ist die Haupt-Kachel; zusätzlich zuschaltbare
  Kacheln für **Batterie** (SoC, Spannung, Strom, Rest-Ah, Temp) und
  **Reichweite/Restzeit** (an/aus in den Einstellungen unter „Dashboard")
- **Sprache umschaltbar** (English/Deutsch) in den Einstellungen; **Englisch ist
  jetzt Standard** (per-App-Sprache über LocaleManager)
- **Einstellungen gruppiert**: Speed / Dashboard / Display / Language / GPS

### Geändert
- „Tacho" heißt jetzt **Dashboard**
- Batterie-Konfiguration (Hersteller/Typ/Größe) **entfernt** — Kapazität kommt vom BMS
- Reichweiten-Fallback nutzt jetzt die BMS-Nennkapazität × SoC

### Behoben
- **„Scan-Fehler 1" beim „Batterie wechseln"** (SCAN_FAILED_ALREADY_STARTED):
  vor jedem Scan wird nun sauber getrennt und ein alter Scan gestoppt

## [0.2.1] – 2026-07-23

### Neu
- **SoC, Restreichweite und Restzeit** werden bei verbundener Batterie direkt auf
  dem Tacho-Screen eingeblendet
- **Neuer Batterie-Flow**: BMS-Typ wählen → scannen → gefundene Batterien in einer
  Liste → die richtige antippen → verbinden. Unterwegs über „Batterie wechseln"
  neu scannen und eine andere Batterie wählen (mehrere in der Nähe möglich)
- **Mehrere BMS-Typen**: JBD (getestet) sowie **Daly** und **JK** (experimentell,
  nach öffentlichen Protokoll-Docs, ungetestet)
- Reichweite fällt auf „konfigurierte Kapazität × SoC" zurück, wenn das BMS keine
  Restkapazität liefert (Daly/JK)

## [0.2.0] – 2026-07-23

### Neu
- **Batterie-Anbindung** an das JBD-BMS per Bluetooth LE (EcoWorthy LiFePO4 100 Ah,
  Gerät „DP04S007L4S100A"): Verbinden, zyklisches Auslesen von Spannung, **Strom**,
  **State of Charge**, Restkapazität, Temperatur und Zellspannungen
- **Reichweiten-/Zeitschätzung**: aus Restkapazität ÷ Entladestrom × aktueller
  Geschwindigkeit
- **Seitliches Navigationsmenü** (Drawer): Tacho / Batterie / Einstellungen / Über
- Batterie-Konfiguration (Hersteller / Typ / Größe) in den Einstellungen persistiert

### Geändert
- Neue Berechtigungen `BLUETOOTH_SCAN` (neverForLocation) und `BLUETOOTH_CONNECT`
- Navigation von Zahnrad/Zurück auf ein Hamburger-Menü umgestellt

> Hinweis: BLE nur build-verifiziert; Strom-Vorzeichen und Reichweiten-Rechnung
> müssen mit laufendem Trolling-Motor im Feldtest geprüft werden.

## [0.1.1] – 2026-07-22

### Neu
- **„Über"-Screen** in den Einstellungen: App-Version, Link zum GitHub-Repo, Lizenz
- **Update-Prüfung**: fragt das neueste GitHub-Release ab; bei neuerer Version
  Hinweis „Update verfügbar" mit Direkt-Download der APK bzw. Link zur Release-Seite

### Geändert
- Neue Berechtigung `INTERNET` (ausschließlich für die Update-Prüfung)

## [0.1.0] – 2026-07-22

### Neu
- **Fahrt Start/Stopp** über Vordergrunddienst: misst weiter bei ausgeschaltetem
  Bildschirm / App im Hintergrund, mit dauerhafter Benachrichtigung (Live-Tempo + Distanz)
- **Trip-Distanz** – zurückgelegte Strecke während der Fahrt
- **Session-Statistik** – Max- & Durchschnittsgeschwindigkeit sowie Fahrtzeit;
  nach „Stopp" bleiben die Werte stehen

### Geändert
- Kehrt die ursprüngliche „nur Vordergrund"-Entscheidung um. Neue Berechtigungen:
  `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_LOCATION`, `POST_NOTIFICATIONS`.
  `ACCESS_BACKGROUND_LOCATION` wird bewusst **nicht** genutzt (Dienst startet aus dem Vordergrund).

## [0.0.1] – 2026-07-22

Erste Version (Grundgerüst).

### Enthalten
- Digitale km/h-Anzeige aus GPS-Geschwindigkeit
- Einheit umschaltbar km/h ↔ Knoten
- Nachkommastellen einstellbar (`xx` / `xx.x` / `xx.xx`)
- Satelliten- & GPS-Status (verwendet/sichtbar, Genauigkeit, Fix)
- Glättung (Aus / Leicht / Stark)
- Hell-/Dunkelmodus (Hell / Dunkel / System)
- Option „Display anlassen"
- Messung nur im Vordergrund (keine Hintergrundortung)
