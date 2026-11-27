# Camera 360 Pro — Android

Projeto Android nativo em Kotlin. O site antigo index.html foi mantido intacto.

## Implementado nesta etapa
- Tela Android nativa em orientação paisagem.
- Engine AUSBC integrada como base para câmeras UVC/OTG.
- Reprodução de streams RTSP/RTSPS via AndroidX Media3.
- Workflow do GitHub Actions para compilar APK de depuração.

## Limites conhecidos
O suporte Wi-Fi implementado nesta etapa exige o endereço RTSP/RTSPS da câmera. Não descobre protocolos proprietários automaticamente. Câmeras V380 e similares só funcionarão se disponibilizarem um stream compatível e caminho/credenciais corretos.

Captura de fotos e gravação local ainda não estão implementadas nesta etapa e não são apresentadas como funções prontas. A integração USB também precisa ser validada por compilação e teste em aparelho físico com câmera UVC.

## Requisitos
- Android 6+ e aparelho com USB Host/OTG para câmera USB UVC.
- Para Wi-Fi, telefone e câmera na mesma rede ou conectados ao hotspot da câmera.

## APK
Abra Actions no GitHub, execute Build Android APK e baixe o artefato camera-360-pro-debug-apk quando a execução terminar com sucesso.
