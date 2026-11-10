# Lekce 06 – adaptivní ikona (cvičení 6.4)

Ikona je ve vektorech: `drawable/ic_launcher_background.xml` (modrý přechod),
`ic_launcher_foreground.xml` (teploměr) a `ic_launcher_monochrome.xml` (silueta pro tematizované
ikony). `mipmap-anydpi/ic_launcher.xml` i `ic_launcher_round.xml` obsahují všechny tři elementy
`<background>`, `<foreground>` a `<monochrome>`. Projekt má `minSdk = 26`, a proto složka nepotřebuje
kvalifikátor `-v26`: adaptivní ikona platí na všech podporovaných verzích a staré bitmapy
v `mipmap-*dpi` se nepoužijí.

Každá vrstva má 108 × 108 dp. Maska z ní ukáže nejvýš vnitřních 72 × 72 dp. Okraj 18 dp na každé
straně je rezerva pro efekty launcheru (paralaxa, pulzování při dotyku), aby se při posunu vrstvy
neobjevila prázdná hrana. Bezpečná zóna je kruh o průměru 66 dp uprostřed. Jen ten se zaručeně vejde
do každého tvaru masky (kruh, squircle, kapka…), který si výrobce zvolí. Teploměr proto leží celý
v kruhu o poloměru 33 dp kolem středu (54, 54).

Tematizovaná varianta vyžaduje API 33+, element `<monochrome>` a zapnuté
*Settings › Wallpaper & style › Themed icons*. Systém z monochromatické vrstvy bere jen
průhlednost a obarví ji podle tapety.

![běžná ikona](lekce-06-ikona.png) ![tematizovaná ikona](lekce-06-ikona-themed.png)
