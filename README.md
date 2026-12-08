# LarpCosmetics (Fabric 1.21.11)

Cosmetics: **cape**, **crown (hat)** and **wings**. Everyone who has this mod sees the cosmetics
of the players listed in the cosmetic list (a JSON file somewhere on the web).

## 1. Jar GitHub Actionsilla (ei tarvitse asentaa mitään)
1. Luo GitHubissa uusi repo ja lataa tämän kansion sisältö siihen (Add file > Upload files).
2. Avaa repon **Actions**-välilehti. Käännös käynnistyy itsestään (tai: build > Run workflow).
3. Kun ajo on vihreä, avaa se ja lataa **larpcosmetics-jar** (Artifacts). Pura zip, jar on sisällä.
4. Pudota jar OneClientin / modpackin mods-kansioon. Tarvitset myös Fabric API:n.

Jos käännös punaisena: kopioi virheilmoitus (punaiset rivit) minulle, korjaan.

## 2. Testaus heti
Ensimmäisellä käynnistyksellä syntyy `config/larpcosmetics.json`. Oletuksena `giveSelfAll: true`,
eli näet kaikki kosmetiikat itselläsi kolmannen persoonan näkymässä (F5).

## Valikko (K-näppäin, vaihdettavissa Controls-asetuksista)
Vasen sarake = näytä/piilota, oikea sarake = tyyli. Sivu 1 (ulkonäkö):
- **Cape** (galaxy, astral, flame, ocean, mono), **Hat** (crown, tophat, wizard, halo, horns), **Wings** (angel, demon, astral, phoenix)
- **Weapon** (karambit, butterfly, bayonet, katana, plasma) ja **Weapon finish** (steel, fade, crimson, gold, astral, frost)

Sivu 2 (**Effects & sky**):
- **Aura** (flame, soul, stars, ender, enchant): hiukkaset kiertävät pelaajaa
- **Swing trail** (astral, flame, frost, soul): kaari ilmassa, kun heilautat kättä
- **Ribbon** (ember, soul, star, void, frost, leaf): hehkuva nauha, joka seuraa liikkuvaa pelaajaa
- **HitFX** (star, flame, frost, electric, soul): renkaat ja hiukkaset osumakohdassa
- Kill effects, oma kill effect ja Sky (off, sunset, neon, ice, blood, galaxy, aurora, rainbow)

Tyyliä painamalla kierrät vaihtoehdot ja viimeisenä on `none`.
Vasemman sarakkeen valinnat ja taivas ovat **sinun omaa näkymääsi**: ne muuttavat mitä SINÄ näet.
Taivas näkyy vain sinulle. Aurora sykkii hitaasti ja rainbow vaihtaa väriä.

## Veitset ja inspect
Veitsi näkyy oikeassa kädessä, kun katsot hahmoa kolmannessa persoonassa (F5) tai kun muut modin
omaavat katsovat sinua. **G** soittaa inspect-animaation (kaksi flippiä). Animaatio näkyy vain sinulle.
Veitset ovat itse tehtyjä low-poly-malleja, eivät Valven malleja. Ensimmäisen persoonan käsi ei vielä käytä veistä.

## Kill effectit
Efekti soitetaan tappajan listassa olevan `killEffect`-arvon mukaan paikassa, jossa uhri kuoli.
Mod lukee kuolinviestin chatista ("X was slain by Y"), joten se toimii tavallisilla palvelimilla
ja kaikki modin omaavat näkevät efektin. Toimii vain pelaajan tappamille pelaajille
ja jos kuolinviesti tulee vanillana (ei custom chat -pluginia).

## 3. Kosmetiikkalista kavereille
1. Tee GitHubiin repo (esim. `larp-cosmetics-list`) ja lisää tiedosto `cosmetics.json`
   (mallina `example/cosmetics.json`). Avaimet ovat pelaajien UUID:t (viivoilla).
   Kosmetiikat voi kirjoittaa tyylin kanssa: `"cape:flame"`, `"hat:wizard"`, `"wings:demon"`,
   `"aura:stars"`, `"trail:astral"`, `"ribbon:star"`, `"hitfx:electric"`, `"knife:katana:astral"` (veitsi:malli:finish). Ilman tyyliä käytetään oletusta (`"cape"`). Kill effect (valinnainen): `lightning`, `flame`, `soul`, `hearts`, `totem`.
2. Avaa tiedosto GitHubissa, paina **Raw** ja kopioi osoite.
3. Liitä osoite `config/larpcosmetics.json`:n kohtaan `listUrl`. Mod hakee listan uudelleen
   `refreshMinutes` minuutin välein.

Kosmetiikat näkevät vain ne, joilla on mod. Listassa oleva pelaaja ei itse tarvitse modia.

## Omat tekstuurit
Korvaa `src/main/resources/assets/larpcosmetics/textures/cosmetic/*.png` omilla (64x32, samat tiedostonimet).
Ajamalla `python3 tools/make_textures.py` saat placeholderit takaisin.
