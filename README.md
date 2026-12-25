# Pool Tester 1.1.1 beta

Dansk Android-app til manuel registrering af målinger i en privat pool. Virker offline fra Android 6.0.

1. Vælg **Min pool**, indtast en kendt vandmængde direkte i m³ eller beregn den ud fra poolens mål i meter, og tryk **Brug målene**. Vandmængden vises altid i m³.
2. Tilpas målområder til dit anlæg og dine produkter. Standarderne er eksempler. Grøn betyder inden for intervallet, gul er de yderste 10 % inden for hver grænse, og rød er udenfor. Tomme felter vurderes ikke.
3. Gem vandtest og se de seneste 30 målinger pr. parameter i grafen. Listen indeholder hele den lokale historik.
4. Under **Dosering** skaleres den indtastede etiketmængde efter forholdet mellem poolvolumen og etikettens referencevolumen. Brug kun dette ved lineær dosering efter volumen. Følg altid produktets sikkerhedsanvisninger. Målingerne alene kan ikke afgøre, om det er sikkert at bade.
5. Under **Min pool** kan du aktivere en daglig notifikation. Den vises omtrent på det valgte tidspunkt, afhængigt af Androids strømstyring.

Version 1.1.1 bruger samme pakkenavn som 1.1. En ny debug-signatur kan dog kræve afinstallation, hvilket sletter lokale data. Version 1.1 har selvstændigt pakkenavn. Version 1.0 kan bevares med dens lokale historik.

## Test og byg

Kør `python tests/pool_ui.py` med Playwright og Chromium. Testen bruger en simuleret Android-bro til påmindelser.
GitHub Actions bygger med JDK 17, Gradle 8.9 og Android SDK 35 og verificerer debug-APK'ens signatur og indlejrede brugerflade.

## Installer beta på Android

Log ind på GitHub, åbn [Actions](https://github.com/Fupper19/Pool-tester/actions), vælg den seneste vellykkede kørsel for version 1.1.1 og hent artefaktet `PoolTester-1.1.1-beta`. Udpak ZIP-filen, overfør APK'en til Android og åbn den. Tillad om nødvendigt installation fra den relevante filapp, og slå tilladelsen fra igen efter installation. Dette er en debug-signeret beta; test på din egen enhed, og gem vigtige målinger før opdatering. Appen behøver ikke internet efter installation.
