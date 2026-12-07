# IronRack — Política de Privacidad

**Última actualización:** 2026-12-03 · **ID del paquete:** `io.appfactory.ironrack`

> **Idiomas:** [English](../../PRIVACY_POLICY.md) | **Español** | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Almacenamiento offline primero
Todos los entrenamientos, series, récords personales, ejercicios propios, rutinas propias, mesociclos y preferencias se guardan **100% localmente en tu dispositivo** mediante Android Room y DataStore. Las funciones principales de entrenamiento no requieren conexión a internet.

## 2. Cero anuncios y cero rastreadores
IronRack no contiene **ningún SDK publicitario**, **ninguna analítica conductual** ni **ninguna biblioteca de rastreo de terceros**. Tus datos de entrenamiento nunca se venden ni se comparten.

## 3. Modo offline de código abierto (Edición `foss`)
La compilación de código abierto `foss` (distribuida en F-Droid, IzzyOnDroid y GitHub Releases) declara **cero llamadas de red** y cero dependencias de Firebase o Play Services. Todos los registros y copias de seguridad permanecen exclusivamente en el almacenamiento local del dispositivo.

## 4. Sincronización en la nube opcional (Edición `play`)
El inicio de sesión es estrictamente opcional. Si eliges iniciar sesión con Google o correo/contraseña en la compilación de Google Play, tus copias de entrenamiento y preferencias se cifran en tránsito y se almacenan en un espacio de trabajo aislado de IronRack en Firestore (`iron-rack`) limitado estrictamente a tu ID de usuario. Puedes cerrar sesión con un toque o eliminar permanentemente tu cuenta en la nube y copias sincronizadas en cualquier momento desde **Ajustes**.

Además, si mejoras a IronRack Pro en Google Play y pulsas **Analizar bloque de entrenamiento**, la app envía un resumen compacto (número de sesiones, semana del mesociclo, unidad de peso y fatiga — nunca tu correo) a **Google Gemini (Firebase AI Logic)** para generar recomendaciones; sin conexión se usa el motor heurístico local.

## 5. Control local y portabilidad de datos
Tienes el control total de tus datos en todo momento:
- Exporta tu diario completo a JSON o CSV en cualquier momento desde **Ajustes** (o como copia cifrada AES-256-GCM en IronRack Pro).
- Limpia los archivos temporales de la caché de exportación con un toque sin afectar a los entrenamientos guardados.
- Elimina permanentemente tu cuenta en la nube y copias sincronizadas directamente dentro de la app o mediante el [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack).

## 6. Política oficial del editor y enlaces
- Política de privacidad del editor: [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- Eliminación web de cuenta y datos: [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. Aviso sobre fitness y entrenamiento
IronRack es un diario de entrenamiento, calculadora de discos y utilidad de sobrecarga progresiva — **no** un dispositivo médico ni un servicio de entrenamiento certificado. Las estimaciones de 1RM y sugerencias del Coach IA son únicamente informativas. Entrena siempre dentro de tus capacidades y verifica físicamente los discos cargados en la barra antes de levantar.
