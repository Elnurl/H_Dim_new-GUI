# H DIMENSION

Lokal Java Swing tətbiqi. Pəncərədə H DIMENSION brend nişanı görünür: kub həndəsəli H loqosu və söz nişanı. Windows, macOS və Linux-da JDK ilə işləyir.

## Nə edir

- Loqonu işıqlı fonda qara, qaranlıq rejimdə ağ göstərir
- Pəncərə ölçüsü dəyişəndə nişanı mütənasib saxlayır
- `Qaranlıq rejim` / `İşıqlı rejim` düyməsi və `Ctrl+D` görünüşü dəyişir

## Tələb

Kodu götürmək üçün:

```bat
git clone https://github.com/Elnurl/H_Dim_new-GUI.git h-dimension
cd h-dimension
```

JDK 17 və ya daha yenisi. Yoxlamaq üçün:

```sh
java -version
javac -version
```

İnterfeys şrifti Inter-dir; lisenziya `resources/fonts/OFL.txt` faylındadır.

## macOS və Linux

Layihə qovluğunda:

```sh
chmod +x run.sh
./run.sh
```

Bir fayllıq JAR üçün:

```sh
chmod +x build-jar.sh
./build-jar.sh
java -jar dist/h-dimension.jar
```

## Windows

Layihə qovluğunda Command Prompt və ya PowerShell:

```bat
git pull
run.bat
```

`run.bat` JDK-nı həm PATH-də, həm də `C:\Program Files\Microsoft` kimi adi quraşdırma qovluqlarında axtarır.

Bir fayllıq JAR üçün:

```bat
build-jar.bat
java -jar dist\h-dimension.jar
```
