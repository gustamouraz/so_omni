# Instalação rápida no Android existente

O APK `output/android/so-omni-demo.apk` executa a interface demonstrativa do SO
Omni dentro do Android já instalado na central. Não formata a eMMC e não substitui
o sistema operacional. Wi-Fi, Bluetooth, mídia, telefone, mapa e projeção ainda
são simulações; a interface não controla os periféricos do veículo.

## Construir

Requer JDK 17, Gradle 8.10, Android SDK com plataforma 35 e build-tools 35.

```powershell
.\tools\build-android-apk.ps1
```

O resultado é um APK de desenvolvimento assinado pela chave de debug local. O
script grava o hash SHA-256 em `output/android/SHA256SUMS`.

## Instalar

1. Na central, abra pelo navegador a página de Releases do projeto:
   <https://github.com/gustamouraz/so_omni/releases>.
2. Baixe `so-omni-demo.apk` na versão mais recente.
3. Abra o arquivo baixado. Se o Android solicitar, permita que o navegador ou
   gerenciador de arquivos instale aplicativos dessa origem.
4. Confirme a instalação e abra **SO Omni**.

Se houver conexão ADB, a instalação também pode ser feita pelo computador:

```powershell
adb devices
adb install -r .\output\android\so-omni-demo.apk
```

Também é possível copiar o APK para a central e abri-lo pelo gerenciador de
arquivos, autorizando a instalação desse arquivo no Android.

## Abrir como tela inicial

O APK oferece uma atividade `HOME`. Nas configurações do Android, escolha
**SO Omni** como aplicativo de tela inicial padrão. Em um Android que exponha o
comando ADB correspondente, também é possível usar:

```powershell
adb shell cmd package set-home-activity br.com.soomni.prototype
```

Depois dessa seleção, o Android deve abrir o SO Omni ao chegar à tela inicial
após a partida. O Android e os serviços originais continuam iniciando antes do
aplicativo. Algumas centrais substituem o launcher por software do fabricante ou
da MCU; nesse caso, a seleção pode não persistir e precisa ser verificada na
unidade real.

Para voltar ao launcher original, selecione-o novamente nas configurações de
aplicativo de tela inicial padrão. Não desinstale o launcher original.
