# Instalador auxiliar do Dashwheel

Este aplicativo pequeno baixa o **APK oficial estável 1.0.992** do Release do
autor, confere o tamanho e o SHA-256 publicados pelo GitHub e inicia a instalação
com `PackageInstaller`. Ele não inclui o APK do Dashwheel nem altera seu código.

O app mostra a versão/API real informada pelo Android. Se a instalação falhar,
reabra **Instalar Dashwheel** para ler o código e a mensagem retornados pelo
instalador do sistema. Uma falha por conflito de assinatura pode exigir a
desinstalação de uma cópia anterior do Dashwheel; o auxiliar nunca a remove.

Para compilar no Windows com JDK 17, Gradle 8.10 e Android SDK 35:

```powershell
.\tools\build-dashwheel-installer.ps1
```

O APK gerado fica em `output/dashwheel-installer/instalar-dashwheel.apk`.
Instale esse APK na central pelo navegador, abra **Instalar Dashwheel**, autorize
a instalação de aplicativos por ele quando o Android pedir e toque no botão.
O download oficial tem aproximadamente 49 MB e exige conexão à internet.

Origem do APK baixado:
<https://github.com/deviloufr-ai/Dashwheel/releases/tag/v1.0.992>.
