# H DIMENSION

Java Swing pəncərəsi. İçində H DIMENSION brend nişanı görünür: kub həndəsəli H loqosu və söz nişanı.

## Nə edir

- Loqonu işıqlı fonda qara, qaranlıq rejimdə ağ göstərir
- Pəncərə ölçüsü dəyişəndə nişanı mütənasib saxlayır
- `Qaranlıq rejim` / `İşıqlı rejim` düyməsi və `Ctrl+D` görünüşü dəyişir

## İşə salmaq

JDK 17 və ya daha yenisi lazımdır. İnterfeys şrifti Inter-dir; lisenziya `resources/fonts/OFL.txt` faylındadır.

```sh
chmod +x run.sh
./run.sh
```

Əl ilə:

```sh
mkdir -p out
javac -encoding UTF-8 -d out src/az/hdimension/*.java
cp -R resources/. out/
java -cp out az.hdimension.HDimensionApp
```
